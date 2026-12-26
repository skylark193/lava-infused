package com.skylark193.lavainfused.dust;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

import org.jspecify.annotations.Nullable;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.skylark193.lavainfused.LavaInfused;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.world.flag.FeatureFlagSet;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/**
 * Built-in virtual resource/data packs supplying assets and tags for
 * dynamically generated dust items.
 *
 * <p>The client pack emits tinted item definitions and English names; the
 * server pack emits {@code c:dusts} and {@code c:dusts/<material>} tags. Pack
 * contents are derived from {@link DustCatalog} when the pack is opened so the
 * catalog is always populated before resources are read.</p>
 */
public final class DynamicDustPack {
    private static final String PACK_TITLE_KEY = "pack.lavainfused.dynamic_dusts";
    private static final String PACK_DESCRIPTION_KEY = "pack.lavainfused.dynamic_dusts.description";

    private DynamicDustPack() {}

    /** Mod-bus listener adding the virtual packs for the requested pack type. */
    public static void onAddPackFinders(AddPackFindersEvent event) {
        PackType type = event.getPackType();
        if (type != PackType.CLIENT_RESOURCES && type != PackType.SERVER_DATA) {
            return;
        }
        Pack pack = createPack(type);
        event.addRepositorySource(consumer -> consumer.accept(pack));
    }

    private static Pack createPack(PackType type) {
        String suffix = type == PackType.CLIENT_RESOURCES ? "dynamic_dusts" : "dynamic_dusts_data";
        PackLocationInfo location = new PackLocationInfo(
                LavaInfused.MODID + ":" + suffix,
                Component.translatable(PACK_TITLE_KEY),
                PackSource.BUILT_IN,
                Optional.empty());
        Pack.Metadata metadata = new Pack.Metadata(
                Component.translatable(PACK_DESCRIPTION_KEY),
                PackCompatibility.COMPATIBLE,
                FeatureFlagSet.of(),
                List.of(),
                true);
        PackSelectionConfig selection =
                new PackSelectionConfig(true, Pack.Position.TOP, false);
        return new Pack(location, new DynamicDustResourcesSupplier(type), metadata, selection);
    }

    private record DynamicDustResourcesSupplier(PackType packType)
            implements Pack.ResourcesSupplier {
        @Override
        public PackResources openPrimary(PackLocationInfo location) {
            return new DynamicDustResources(location, packType);
        }

        @Override
        public PackResources openFull(PackLocationInfo location, Pack.Metadata metadata) {
            return new DynamicDustResources(location, packType);
        }
    }

    private static final class DynamicDustResources extends AbstractPackResources {
        private final PackType packType;
        private final String namespace;
        private final Map<String, byte[]> files;

        private DynamicDustResources(PackLocationInfo location, PackType packType) {
            super(location);
            this.packType = packType;
            this.namespace = packType == PackType.CLIENT_RESOURCES
                    ? LavaInfused.MODID
                    : "c";
            this.files = packType == PackType.CLIENT_RESOURCES
                    ? buildClientFiles()
                    : buildServerFiles();
        }

        private static Map<String, byte[]> buildClientFiles() {
            List<DustCatalog.DustEntry> generated = DustCatalog.generatedEntries();
            Map<String, byte[]> files = new TreeMap<>();
            if (generated.isEmpty()) {
                return files;
            }

            JsonObject language = new JsonObject();
            for (DustCatalog.DustEntry entry : generated) {
                JsonObject model = new JsonObject();
                model.addProperty("type", "minecraft:model");
                model.addProperty("model", LavaInfused.MODID + ":item/generic_dust");

                JsonObject tint = new JsonObject();
                tint.addProperty("type", "minecraft:constant");
                tint.addProperty("value", DustMaterials.tintColor(entry.material()));
                JsonArray tints = new JsonArray();
                tints.add(tint);
                model.add("tints", tints);

                JsonObject definition = new JsonObject();
                definition.add("model", model);
                files.put(
                        "items/" + entry.dustId().getPath() + ".json",
                        definition.toString().getBytes(StandardCharsets.UTF_8));

                String translationKey = "item." + entry.dustId().getNamespace()
                        + "." + entry.dustId().getPath();
                language.addProperty(
                        translationKey, DustMaterials.dustDisplayName(entry.material()));
            }

            files.put(
                    "lang/en_us.json",
                    language.toString().getBytes(StandardCharsets.UTF_8));
            return files;
        }

        private static Map<String, byte[]> buildServerFiles() {
            List<DustCatalog.DustEntry> generated = DustCatalog.generatedEntries();
            Map<String, byte[]> files = new TreeMap<>();
            if (generated.isEmpty()) {
                return files;
            }

            JsonArray allValues = new JsonArray();
            for (DustCatalog.DustEntry entry : generated) {
                String dustId = entry.dustId().toString();
                allValues.add(dustId);

                JsonArray materialValues = new JsonArray();
                materialValues.add(dustId);
                JsonObject materialTag = new JsonObject();
                materialTag.add("values", materialValues);
                files.put(
                        "tags/item/dusts/" + entry.material() + ".json",
                        materialTag.toString().getBytes(StandardCharsets.UTF_8));
            }

            JsonObject dustsTag = new JsonObject();
            dustsTag.add("values", allValues);
            files.put(
                    "tags/item/dusts.json",
                    dustsTag.toString().getBytes(StandardCharsets.UTF_8));
            return files;
        }

        @Override
        public @Nullable IoSupplier<InputStream> getRootResource(String... path) {
            return null;
        }

        @Override
        public @Nullable IoSupplier<InputStream> getResource(PackType type, Identifier location) {
            if (type != this.packType || !this.namespace.equals(location.getNamespace())) {
                return null;
            }
            byte[] bytes = this.files.get(location.getPath());
            if (bytes == null) {
                return null;
            }
            return () -> new ByteArrayInputStream(bytes);
        }

        @Override
        public void listResources(
                PackType type, String namespace, String directory, ResourceOutput output) {
            if (type != this.packType || !this.namespace.equals(namespace)) {
                return;
            }
            String prefix = directory.isEmpty() ? "" : directory + "/";
            for (Map.Entry<String, byte[]> entry : this.files.entrySet()) {
                String path = entry.getKey();
                if (!prefix.isEmpty() && !path.startsWith(prefix)) {
                    continue;
                }
                byte[] bytes = entry.getValue();
                output.accept(
                        Identifier.fromNamespaceAndPath(namespace, path),
                        () -> new ByteArrayInputStream(bytes));
            }
        }

        @Override
        public Set<String> getNamespaces(PackType type) {
            if (type != this.packType || this.files.isEmpty()) {
                return Set.of();
            }
            return Set.of(this.namespace);
        }

        @Override
        public void close() {
            // Nothing to release; all resources are in-memory byte arrays.
        }
    }
}
