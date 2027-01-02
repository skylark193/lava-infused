package com.skylark193.lavainfused.dust;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.skylark193.lavainfused.LavaInfused;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.minecraft.world.flag.FeatureFlagSet;

/**
 * Serves runtime-generated resources for the dynamic dust system through a built-in pack:
 * <ul>
 * <li>SERVER_DATA: {@code c:tags/item/dusts/<material>.json} and {@code c:tags/item/dusts.json}</li>
 * <li>CLIENT_RESOURCES: {@code lavainfused:items/<material>_dust.json} item definitions for generated dusts</li>
 * </ul>
 * File contents are built once and cached; repeated pack-repository construction is cheap.
 */
public final class DynamicDustPack {
    private static volatile Map<PackType, Map<Identifier, byte[]>> cachedFiles;

    private DynamicDustPack() {
    }

    public static void onAddPackFinders(AddPackFindersEvent event) {
        PackType packType = event.getPackType();
        if (packType != PackType.CLIENT_RESOURCES && packType != PackType.SERVER_DATA) {
            return;
        }
        Map<Identifier, byte[]> files = filesFor(packType);
        if (files.isEmpty()) {
            return;
        }

        PackLocationInfo location = new PackLocationInfo(
                LavaInfused.MODID + ":dynamic_" + packType.getDirectory(),
                Component.translatable("pack.lavainfused.dynamic"),
                PackSource.BUILT_IN,
                Optional.empty());
        Pack.ResourcesSupplier supplier = new Pack.ResourcesSupplier() {
            @Override
            public PackResources openPrimary(PackLocationInfo packLocation) {
                return new DynamicPackResources(packLocation, packType, files);
            }

            @Override
            public PackResources openFull(PackLocationInfo packLocation, Pack.Metadata metadata) {
                return new DynamicPackResources(packLocation, packType, files);
            }
        };
        Pack.Metadata metadata = new Pack.Metadata(
                Component.translatable("pack.lavainfused.dynamic.description"),
                PackCompatibility.COMPATIBLE,
                FeatureFlagSet.of(),
                List.of(),
                false);
        Pack pack = new Pack(location, supplier, metadata, new PackSelectionConfig(true, Pack.Position.TOP, false));
        event.addRepositorySource(consumer -> consumer.accept(pack));
        LavaInfused.LOGGER.debug("Registered dynamic dust resource pack for {} with {} generated files", packType, files.size());
    }

    private static Map<Identifier, byte[]> filesFor(PackType type) {
        Map<PackType, Map<Identifier, byte[]>> cached = cachedFiles;
        if (cached == null) {
            if (!DynamicDusts.initialized()) {
                return Map.of();
            }
            synchronized (DynamicDustPack.class) {
                cached = cachedFiles;
                if (cached == null) {
                    cached = buildAll();
                    cachedFiles = cached;
                }
            }
        }
        return cached.getOrDefault(type, Map.of());
    }

    private static Map<PackType, Map<Identifier, byte[]>> buildAll() {
        Map<Identifier, byte[]> dataFiles = new LinkedHashMap<>();
        Map<Identifier, byte[]> assetFiles = new LinkedHashMap<>();
        JsonArray dustTagRefs = new JsonArray();

        for (DynamicDusts.DustMaterial material : DynamicDusts.materials()) {
            Identifier dustId = material.dustId();
            if (dustId == null) {
                continue;
            }

            JsonObject singleDustTag = new JsonObject();
            JsonArray values = new JsonArray();
            values.add(dustId.toString());
            singleDustTag.add("values", values);
            dataFiles.put(
                    Identifier.fromNamespaceAndPath("c", "tags/item/dusts/" + material.material() + ".json"),
                    utf8(singleDustTag));
            dustTagRefs.add("#c:dusts/" + material.material());

            if (material.generated() && material.dustItem() instanceof AutoDustItem) {
                JsonObject tint = new JsonObject();
                tint.addProperty("type", "minecraft:constant");
                tint.addProperty("value", material.tintColor());
                JsonArray tints = new JsonArray();
                tints.add(tint);

                JsonObject model = new JsonObject();
                model.addProperty("type", "minecraft:model");
                model.addProperty("model", LavaInfused.MODID + ":item/generic_dust");
                model.add("tints", tints);

                JsonObject definition = new JsonObject();
                definition.add("model", model);
                assetFiles.put(
                        Identifier.fromNamespaceAndPath(dustId.getNamespace(), "items/" + dustId.getPath() + ".json"),
                        utf8(definition));
            }
        }

        if (!dustTagRefs.isEmpty()) {
            JsonObject parentDustTag = new JsonObject();
            parentDustTag.add("values", dustTagRefs);
            dataFiles.put(Identifier.fromNamespaceAndPath("c", "tags/item/dusts.json"), utf8(parentDustTag));
        }

        Map<PackType, Map<Identifier, byte[]>> result = new EnumMap<>(PackType.class);
        if (!dataFiles.isEmpty()) {
            result.put(PackType.SERVER_DATA, Map.copyOf(dataFiles));
        }
        if (!assetFiles.isEmpty()) {
            result.put(PackType.CLIENT_RESOURCES, Map.copyOf(assetFiles));
        }
        return Collections.unmodifiableMap(result);
    }

    private static byte[] utf8(JsonObject json) {
        return json.toString().getBytes(StandardCharsets.UTF_8);
    }
}
