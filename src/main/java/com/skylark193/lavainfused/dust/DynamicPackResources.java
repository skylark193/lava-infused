package com.skylark193.lavainfused.dust;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jspecify.annotations.Nullable;

/**
 * Read-only pack resources backed by an in-memory map of {@code namespace:path} to UTF-8 file bytes.
 * One instance serves a single {@link PackType}.
 */
public class DynamicPackResources extends AbstractPackResources {
    private final PackType packType;
    private final Map<Identifier, byte[]> files;
    private final Set<String> namespaces;

    public DynamicPackResources(PackLocationInfo location, PackType packType, Map<Identifier, byte[]> files) {
        super(location);
        this.packType = packType;
        this.files = files;
        Set<String> servedNamespaces = new HashSet<>();
        for (Identifier id : files.keySet()) {
            servedNamespaces.add(id.getNamespace());
        }
        this.namespaces = Set.copyOf(servedNamespaces);
    }

    @Override
    public @Nullable IoSupplier<InputStream> getRootResource(String... path) {
        return null;
    }

    @Override
    public @Nullable IoSupplier<InputStream> getResource(PackType type, Identifier location) {
        if (type != this.packType) {
            return null;
        }
        byte[] data = this.files.get(location);
        return data == null ? null : () -> new ByteArrayInputStream(data);
    }

    @Override
    public void listResources(PackType type, String namespace, String directory, ResourceOutput output) {
        if (type != this.packType) {
            return;
        }
        String prefix = directory.isEmpty() ? "" : directory + "/";
        for (Map.Entry<Identifier, byte[]> entry : this.files.entrySet()) {
            Identifier id = entry.getKey();
            if (!id.getNamespace().equals(namespace) || !id.getPath().startsWith(prefix)) {
                continue;
            }
            byte[] data = entry.getValue();
            output.accept(id, () -> new ByteArrayInputStream(data));
        }
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return type == this.packType ? this.namespaces : Set.of();
    }

    @Override
    public void close() {
    }
}
