package com.skylark193.lavainfused.dust;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.regex.Pattern;

import com.skylark193.lavainfused.LavaInfused;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jspecify.annotations.Nullable;

/**
 * Discovers raw ore materials from the item registry and resolves (or dynamically creates) a matching
 * dust item for each one. Initialization runs after every mod's ITEM registrations have completed by
 * listening for the BLOCK_ENTITY_TYPE register event (which is posted after ITEM, while ITEM is still
 * unfrozen). The resulting snapshot is immutable and published through a volatile field so reads from
 * any thread are safe.
 */
public final class DynamicDusts {
    private static final Pattern VALID_MATERIAL = Pattern.compile("[a-z0-9_.-]+");
    private static final String RAW_PREFIX = "raw_";
    private static final String RAW_SUFFIX = "_raw";
    private static final String DUST_SUFFIX = "_dust";
    private static final String DUST_PREFIX = "dust_";
    private static final String INGOT_SUFFIX = "_ingot";
    private static final String INGOT_PREFIX = "ingot_";

    private static final Map<String, Integer> KNOWN_TINTS = Map.ofEntries(
            Map.entry("iron", 0xC8C8C8),
            Map.entry("copper", 0xD87A4A),
            Map.entry("gold", 0xF0C040),
            Map.entry("tin", 0xB8C0C8),
            Map.entry("lead", 0x6B7280),
            Map.entry("silver", 0xD8DCE0),
            Map.entry("nickel", 0xB8B89A),
            Map.entry("zinc", 0xA8B4BC),
            Map.entry("aluminum", 0xCBD5DD),
            Map.entry("uranium", 0x6EA84F),
            Map.entry("cobalt", 0x3B6ED6),
            Map.entry("bronze", 0xB87333),
            Map.entry("brass", 0xD4A437),
            Map.entry("steel", 0x8C96A0),
            Map.entry("platinum", 0xD8E0E8),
            Map.entry("tungsten", 0x5C6470),
            Map.entry("titanium", 0x9AA6B2),
            Map.entry("chromium", 0xB8C4CC),
            Map.entry("manganese", 0xA088A8),
            Map.entry("sulfur", 0xD8C840),
            Map.entry("coal", 0x2A2A2A),
            Map.entry("quartz", 0xE8E2D8));

    private static final Object INIT_LOCK = new Object();
    private static volatile Snapshot snapshot = Snapshot.EMPTY;
    private static volatile boolean initialized;

    private DynamicDusts() {
    }

    /**
     * Immutable description of one raw-ore material, its raw ore item variants and its resolved dust item.
     * {@code rawOreItems} is ordered with the canonical raw ore first.
     */
    public record DustMaterial(String material, List<Item> rawOreItems, Item dustItem, boolean generated, int tintColor) {
        public DustMaterial {
            rawOreItems = List.copyOf(rawOreItems);
            tintColor &= 0xFFFFFF;
        }

        public @Nullable Identifier dustId() {
            return BuiltInRegistries.ITEM.getKey(this.dustItem);
        }

        public @Nullable Identifier rawOreId() {
            return BuiltInRegistries.ITEM.getKey(this.rawOreItems.get(0));
        }

        public List<Identifier> rawOreIds() {
            List<Identifier> ids = new ArrayList<>(this.rawOreItems.size());
            for (Item item : this.rawOreItems) {
                Identifier id = BuiltInRegistries.ITEM.getKey(item);
                if (id != null) {
                    ids.add(id);
                }
            }
            return List.copyOf(ids);
        }
    }

    private record Snapshot(
            Map<Item, DustMaterial> byRawOre,
            Map<Item, DustMaterial> byDust,
            Map<String, DustMaterial> byMaterial,
            List<DustMaterial> orderedMaterials,
            List<Item> generatedDustItems,
            Map<String, Identifier> fallbackIngots) {
        static final Snapshot EMPTY = new Snapshot(Map.of(), Map.of(), Map.of(), List.of(), List.of(), Map.of());
    }

    private record RawCandidate(Identifier id, Item item) {
    }

    private record DustCandidate(Identifier id, Item item, boolean suffix) {
    }

    private record IngotCandidate(Identifier id, boolean suffix) {
    }

    public static void onRegister(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.BLOCK_ENTITY_TYPE)) {
            return;
        }
        if (initialized) {
            return;
        }
        synchronized (INIT_LOCK) {
            if (initialized) {
                return;
            }
            initialize();
        }
    }

    private static void initialize() {
        Map<String, List<RawCandidate>> rawByMaterial = new HashMap<>();
        Map<String, List<DustCandidate>> dustByMaterial = new HashMap<>();
        Map<String, List<IngotCandidate>> ingotByMaterial = new HashMap<>();

        for (Map.Entry<ResourceKey<Item>, Item> entry : BuiltInRegistries.ITEM.entrySet()) {
            Identifier id = entry.getKey().identifier();
            Item item = entry.getValue();
            if (item instanceof BlockItem) {
                continue;
            }
            // Raw food items (e.g. modded raw_bacon/raw_beef) share the raw_* naming pattern but are not ores.
            // Item components are only bound later in startup, so newly registered plain items have no bound
            // component map yet during this register event.
            boolean isFood;
            try {
                isFood = item.components().has(DataComponents.FOOD);
            } catch (NullPointerException | IllegalStateException e) {
                isFood = false;
            }
            if (isFood) {
                continue;
            }
            String path = id.getPath();
            String namespace = id.getNamespace();

            String rawMaterial = null;
            if (path.startsWith(RAW_PREFIX)) {
                rawMaterial = path.substring(RAW_PREFIX.length());
            } else if (path.endsWith(RAW_SUFFIX)) {
                rawMaterial = path.substring(0, path.length() - RAW_SUFFIX.length());
            }
            if (isValidMaterial(rawMaterial)) {
                rawByMaterial.computeIfAbsent(rawMaterial, key -> new ArrayList<>()).add(new RawCandidate(id, item));
            }

            // Our own namespace is reserved for dynamically generated dusts; only foreign dusts are reused.
            if (!namespace.equals(LavaInfused.MODID)) {
                String dustMaterial = null;
                boolean dustSuffix = false;
                if (path.endsWith(DUST_SUFFIX)) {
                    dustMaterial = path.substring(0, path.length() - DUST_SUFFIX.length());
                    dustSuffix = true;
                } else if (path.startsWith(DUST_PREFIX)) {
                    dustMaterial = path.substring(DUST_PREFIX.length());
                }
                if (isValidMaterial(dustMaterial)) {
                    dustByMaterial.computeIfAbsent(dustMaterial, key -> new ArrayList<>())
                            .add(new DustCandidate(id, item, dustSuffix));
                }
            }

            String ingotMaterial = null;
            boolean ingotSuffix = false;
            if (path.endsWith(INGOT_SUFFIX)) {
                ingotMaterial = path.substring(0, path.length() - INGOT_SUFFIX.length());
                ingotSuffix = true;
            } else if (path.startsWith(INGOT_PREFIX)) {
                ingotMaterial = path.substring(INGOT_PREFIX.length());
            }
            if (isValidMaterial(ingotMaterial)) {
                ingotByMaterial.computeIfAbsent(ingotMaterial, key -> new ArrayList<>())
                        .add(new IngotCandidate(id, ingotSuffix));
            }
        }

        Map<Item, DustMaterial> byRawOre = new IdentityHashMap<>();
        Map<Item, DustMaterial> byDust = new IdentityHashMap<>();
        Map<String, DustMaterial> byMaterial = new TreeMap<>();
        List<DustMaterial> ordered = new ArrayList<>();
        List<Item> generatedItems = new ArrayList<>();
        Map<String, Identifier> fallbackIngots = new TreeMap<>();
        int generatedCount = 0;
        int reusedCount = 0;

        for (Map.Entry<String, List<RawCandidate>> materialEntry : new TreeMap<>(rawByMaterial).entrySet()) {
            String material = materialEntry.getKey();
            List<RawCandidate> rawCandidates = new ArrayList<>(materialEntry.getValue());
            rawCandidates.sort(Comparator
                    .comparingInt((RawCandidate candidate) -> candidate.id().getNamespace().equals(Identifier.DEFAULT_NAMESPACE) ? 0 : 1)
                    .thenComparing(candidate -> candidate.id().toString()));

            RawCandidate canonical = rawCandidates.get(0);
            String canonicalNamespace = canonical.id().getNamespace();
            List<Item> rawItems = new ArrayList<>(rawCandidates.size());
            for (RawCandidate candidate : rawCandidates) {
                rawItems.add(candidate.item());
            }

            int tint = tintColor(material);
            Item dustItem;
            boolean generated;
            List<DustCandidate> dustCandidates = dustByMaterial.get(material);
            if (dustCandidates != null && !dustCandidates.isEmpty()) {
                DustCandidate chosen = dustCandidates.stream()
                        .min(Comparator
                                .comparingInt((DustCandidate candidate) -> candidate.id().getNamespace().equals(canonicalNamespace) ? 0 : 1)
                                .thenComparingInt(candidate -> candidate.suffix() ? 0 : 1)
                                .thenComparing(candidate -> candidate.id().toString()))
                        .orElseThrow();
                dustItem = chosen.item();
                generated = false;
            } else {
                Identifier dustId = Identifier.fromNamespaceAndPath(LavaInfused.MODID, material + DUST_SUFFIX);
                // BuiltInRegistries.ITEM is a DefaultedRegistry: getValue() returns minecraft:air for
                // missing keys, so check containsKey() before looking up an existing item.
                if (BuiltInRegistries.ITEM.containsKey(dustId)) {
                    Item existing = BuiltInRegistries.ITEM.getValue(dustId);
                    dustItem = existing;
                    generated = existing instanceof AutoDustItem;
                } else {
                    AutoDustItem item = new AutoDustItem(
                            material,
                            tint,
                            new Item.Properties().setId(ResourceKey.create(Registries.ITEM, dustId)));
                    Registry.register(BuiltInRegistries.ITEM, dustId, item);
                    dustItem = item;
                    generated = true;
                }
            }

            DustMaterial dustMaterial = new DustMaterial(material, rawItems, dustItem, generated, tint);
            byMaterial.put(material, dustMaterial);
            ordered.add(dustMaterial);
            for (Item rawItem : rawItems) {
                byRawOre.put(rawItem, dustMaterial);
            }
            byDust.put(dustItem, dustMaterial);
            if (generated) {
                generatedItems.add(dustItem);
                generatedCount++;
            } else {
                reusedCount++;
            }

            List<IngotCandidate> ingotCandidates = ingotByMaterial.get(material);
            if (ingotCandidates != null && !ingotCandidates.isEmpty()) {
                IngotCandidate chosenIngot = ingotCandidates.stream()
                        .min(Comparator
                                .comparingInt((IngotCandidate candidate) -> candidate.id().getNamespace().equals(canonicalNamespace) ? 0 : 1)
                                .thenComparingInt(candidate -> candidate.suffix() ? 0 : 1)
                                .thenComparing(candidate -> candidate.id().toString()))
                        .orElseThrow();
                fallbackIngots.put(material, chosenIngot.id());
            }
        }

        Snapshot next = new Snapshot(
                Map.copyOf(byRawOre),
                Map.copyOf(byDust),
                Map.copyOf(byMaterial),
                List.copyOf(ordered),
                List.copyOf(generatedItems),
                Map.copyOf(fallbackIngots));
        snapshot = next;
        initialized = true;

        LavaInfused.LOGGER.info(
                "Dynamic dust system resolved {} raw-ore materials ({} generated dust items, {} reused existing dust items)",
                ordered.size(),
                generatedCount,
                reusedCount);
        if (LavaInfused.LOGGER.isDebugEnabled()) {
            for (DustMaterial material : ordered) {
                LavaInfused.LOGGER.debug(
                        "Dynamic dust material '{}': raw={}, dust={}, generated={}",
                        material.material(),
                        material.rawOreIds(),
                        material.dustId(),
                        material.generated());
            }
        }
    }

    private static boolean isValidMaterial(@Nullable String material) {
        return material != null && VALID_MATERIAL.matcher(material).matches();
    }

    public static int tintColor(String material) {
        Integer known = KNOWN_TINTS.get(material);
        if (known != null) {
            return known & 0xFFFFFF;
        }
        float hue = Math.floorMod(material.hashCode(), 360) / 360.0F;
        float saturation = 0.45F;
        float value = 0.82F;
        float h = hue * 6.0F;
        int sector = (int) Math.floor(h) % 6;
        float fraction = h - (float) Math.floor(h);
        float p = value * (1.0F - saturation);
        float q = value * (1.0F - saturation * fraction);
        float t = value * (1.0F - saturation * (1.0F - fraction));
        float r;
        float g;
        float b;
        switch (sector) {
            case 0 -> {
                r = value;
                g = t;
                b = p;
            }
            case 1 -> {
                r = q;
                g = value;
                b = p;
            }
            case 2 -> {
                r = p;
                g = value;
                b = t;
            }
            case 3 -> {
                r = p;
                g = q;
                b = value;
            }
            case 4 -> {
                r = t;
                g = p;
                b = value;
            }
            default -> {
                r = value;
                g = p;
                b = q;
            }
        }
        int red = Math.max(0, Math.min(255, Math.round(r * 255.0F)));
        int green = Math.max(0, Math.min(255, Math.round(g * 255.0F)));
        int blue = Math.max(0, Math.min(255, Math.round(b * 255.0F)));
        return (red << 16) | (green << 8) | blue;
    }

    public static boolean initialized() {
        return initialized;
    }

    public static boolean isRawOre(ItemStack stack) {
        return !stack.isEmpty() && isRawOre(stack.getItem());
    }

    public static boolean isRawOre(Item item) {
        return snapshot.byRawOre.containsKey(item);
    }

    public static @Nullable DustMaterial materialForRawOre(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        return materialForRawOre(stack.getItem());
    }

    public static @Nullable DustMaterial materialForRawOre(Item item) {
        return snapshot.byRawOre.get(item);
    }

    public static @Nullable DustMaterial materialForDust(Item item) {
        return snapshot.byDust.get(item);
    }

    public static @Nullable DustMaterial materialForDust(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        return materialForDust(stack.getItem());
    }

    public static @Nullable DustMaterial material(String material) {
        return snapshot.byMaterial.get(material);
    }

    public static Collection<DustMaterial> materials() {
        return snapshot.orderedMaterials;
    }

    public static List<Item> generatedDustItems() {
        return snapshot.generatedDustItems;
    }

    public static List<ItemStack> generatedDustStacks() {
        List<Item> items = snapshot.generatedDustItems;
        List<ItemStack> stacks = new ArrayList<>(items.size());
        for (Item item : items) {
            stacks.add(new ItemStack(item));
        }
        return List.copyOf(stacks);
    }

    public static ItemStack dustForRawOre(ItemStack rawOre, int count) {
        DustMaterial material = materialForRawOre(rawOre);
        if (material == null || count <= 0) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(material.dustItem(), count);
    }

    public static Optional<Identifier> fallbackIngotId(String material) {
        return Optional.ofNullable(snapshot.fallbackIngots.get(material));
    }
}
