package com.skylark193.lavainfused.dust;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.jspecify.annotations.Nullable;

import com.skylark193.lavainfused.LavaInfused;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

/**
 * Runtime catalog of raw-ore to dust mappings discovered from the item
 * registry.
 *
 * <p>Existing mod dusts are reused whenever found; otherwise a generic
 * {@code lavainfused:<material>_dust} item is registered during the item
 * {@code RegisterEvent}. The catalog also records every detected dust with a
 * matching ingot so the recipe injector can ensure a dust-to-ingot smelting
 * recipe exists.</p>
 */
public final class DustCatalog {
    /** A dust item paired with its material and smelting ingot. */
    public record DustEntry(
            String material,
            Item dustItem,
            Identifier dustId,
            boolean generated,
            @Nullable Item ingotItem,
            @Nullable Identifier ingotId) {
        /** Whether this dust has a smelting target ingot. */
        public boolean hasIngot() {
            return ingotItem != null && ingotId != null;
        }
    }

    private record Candidate(Item item, Identifier id) {}

    private record Snapshot(
            Map<Item, DustEntry> rawOreToDust,
            Map<String, DustEntry> byMaterial,
            List<DustEntry> entries,
            Set<Item> generatedItems) {
        private static final Snapshot EMPTY =
                new Snapshot(Map.of(), Map.of(), List.of(), Set.of());
    }

    private static volatile Snapshot snapshot = Snapshot.EMPTY;

    private DustCatalog() {}

    /**
     * Scans the item registry, registers any missing generated dust items, and
     * replaces the catalog snapshot. Must run late in the item
     * {@code RegisterEvent} so other mods' items are already present.
     */
    public static void buildAndRegister(Registry<Item> registry) {
        Map<String, List<Candidate>> rawOres = new TreeMap<>();
        Map<String, List<Candidate>> dusts = new TreeMap<>();
        Map<String, List<Candidate>> ingots = new TreeMap<>();

        for (Map.Entry<ResourceKey<Item>, Item> entry : registry.entrySet()) {
            Item item = entry.getValue();
            if (item instanceof BlockItem) {
                continue;
            }
            Identifier id = entry.getKey().identifier();
            String path = id.getPath();
            Candidate candidate = new Candidate(item, id);
            DustMaterials.rawMaterial(path)
                    .ifPresent(material -> rawOres.computeIfAbsent(material, key -> new ArrayList<>()).add(candidate));
            DustMaterials.dustMaterial(path)
                    .ifPresent(material -> dusts.computeIfAbsent(material, key -> new ArrayList<>()).add(candidate));
            DustMaterials.ingotMaterial(path)
                    .ifPresent(material -> ingots.computeIfAbsent(material, key -> new ArrayList<>()).add(candidate));
        }

        Map<Item, DustEntry> rawOreToDust = new HashMap<>();
        Map<String, DustEntry> byMaterial = new HashMap<>();
        Map<Identifier, DustEntry> byDustId = new TreeMap<>(Comparator.comparing(Identifier::toString));
        Set<Item> generatedItems = new HashSet<>();

        // Record every existing dust that can smelt into a matching ingot so
        // the recipe injector can fill in missing dust-to-ingot recipes.
        for (Map.Entry<String, List<Candidate>> entry : dusts.entrySet()) {
            String material = entry.getKey();
            List<Candidate> ingotCandidates = ingots.get(material);
            if (ingotCandidates == null || ingotCandidates.isEmpty()) {
                continue;
            }
            for (Candidate dust : entry.getValue()) {
                Candidate ingot = chooseIngot(
                        material, ingotCandidates, Set.of(dust.id().getNamespace()));
                byDustId.putIfAbsent(
                        dust.id(),
                        new DustEntry(
                                material,
                                dust.item(),
                                dust.id(),
                                false,
                                ingot.item(),
                                ingot.id()));
            }
        }

        // Map every raw ore to an existing dust or a freshly generated one.
        for (Map.Entry<String, List<Candidate>> entry : rawOres.entrySet()) {
            String material = entry.getKey();
            List<Candidate> raws = entry.getValue();
            List<Candidate> ingotCandidates = ingots.get(material);
            if (ingotCandidates == null || ingotCandidates.isEmpty()) {
                // Without an ingot there is no dust-to-ingot smelting target.
                continue;
            }
            Set<String> rawNamespaces = new HashSet<>();
            for (Candidate raw : raws) {
                rawNamespaces.add(raw.id().getNamespace());
            }

            List<Candidate> dustCandidates = dusts.get(material);
            DustEntry chosen;
            if (dustCandidates != null && !dustCandidates.isEmpty()) {
                Candidate dust = chooseDust(material, dustCandidates, rawNamespaces);
                chosen = byDustId.get(dust.id());
                if (chosen == null) {
                    continue;
                }
            } else {
                Identifier generatedId = Identifier.fromNamespaceAndPath(
                        LavaInfused.MODID, DustMaterials.generatedDustPath(material));
                if (registry.containsKey(generatedId)) {
                    continue;
                }
                Item generatedItem = new Item(new Item.Properties()
                        .setId(ResourceKey.create(Registries.ITEM, generatedId)));
                Registry.register(registry, generatedId, generatedItem);
                Candidate ingot = chooseIngot(material, ingotCandidates, rawNamespaces);
                chosen = new DustEntry(
                        material, generatedItem, generatedId, true, ingot.item(), ingot.id());
                byDustId.put(generatedId, chosen);
                generatedItems.add(generatedItem);
                LavaInfused.LOGGER.info(
                        "Generated dust item {} for raw ore material '{}'", generatedId, material);
            }

            byMaterial.put(material, chosen);
            for (Candidate raw : raws) {
                rawOreToDust.put(raw.item(), chosen);
            }
        }

        // Expose a preferred dust per material even when no raw ore exists.
        for (Map.Entry<String, List<Candidate>> entry : dusts.entrySet()) {
            String material = entry.getKey();
            if (byMaterial.containsKey(material)) {
                continue;
            }
            Candidate dust = chooseDust(material, entry.getValue(), Set.of());
            DustEntry chosen = byDustId.get(dust.id());
            if (chosen != null) {
                byMaterial.put(material, chosen);
            }
        }

        List<DustEntry> entries = new ArrayList<>(byDustId.values());
        entries.sort(Comparator.comparing(DustEntry::material)
                .thenComparing(entry -> entry.dustId().toString()));

        snapshot = new Snapshot(
                Map.copyOf(rawOreToDust),
                Map.copyOf(byMaterial),
                List.copyOf(entries),
                Set.copyOf(generatedItems));
    }

    /** Returns the dust entry for a raw ore item, or {@code null} if it is not crushable. */
    public static @Nullable DustEntry entryForRawOre(Item item) {
        return snapshot.rawOreToDust().get(item);
    }

    /** Returns the preferred dust entry for a material, or {@code null} if unknown. */
    public static @Nullable DustEntry entryForMaterial(String material) {
        return snapshot.byMaterial().get(material);
    }

    /** Returns every detected dust with a matching ingot, sorted by material and id. */
    public static List<DustEntry> allEntries() {
        return snapshot.entries();
    }

    /** Returns only the dust items generated by this mod, sorted by material and id. */
    public static List<DustEntry> generatedEntries() {
        Snapshot current = snapshot;
        if (current.generatedItems().isEmpty()) {
            return List.of();
        }
        return current.entries().stream().filter(DustEntry::generated).toList();
    }

    /** Whether the item was generated dynamically by this mod. */
    public static boolean isGeneratedDust(Item item) {
        return snapshot.generatedItems().contains(item);
    }

    private static Candidate chooseDust(
            String material, List<Candidate> candidates, Set<String> preferredNamespaces) {
        return candidates.stream()
                .min(Comparator
                        .comparing((Candidate candidate) ->
                                !preferredNamespaces.contains(candidate.id().getNamespace()))
                        .thenComparing(candidate ->
                                !DustMaterials.isCanonicalDustPath(candidate.id().getPath(), material))
                        .thenComparing(candidate -> candidate.id().getNamespace())
                        .thenComparing(candidate -> candidate.id().getPath()))
                .orElseThrow();
    }

    private static Candidate chooseIngot(
            String material, List<Candidate> candidates, Set<String> preferredNamespaces) {
        return candidates.stream()
                .min(Comparator
                        .comparing((Candidate candidate) ->
                                !preferredNamespaces.contains(candidate.id().getNamespace()))
                        .thenComparing(candidate ->
                                !DustMaterials.isCanonicalIngotPath(candidate.id().getPath(), material))
                        .thenComparing(candidate -> candidate.id().getNamespace())
                        .thenComparing(candidate -> candidate.id().getPath()))
                .orElseThrow();
    }
}
