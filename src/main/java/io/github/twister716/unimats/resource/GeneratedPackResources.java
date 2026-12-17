package io.github.twister716.unimats.resource;

import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public final class GeneratedPackResources implements PackResources {
    private static final String PACK_ICON = "pack.png";

    private final PackLocationInfo location;
    private final PackType type;
    private final Supplier<Map<ResourceLocation, byte[]>> generator;
    private final Component description;
    @Nullable
    private final Supplier<byte[]> icon;
    @Nullable
    private Map<ResourceLocation, byte[]> files;

    public GeneratedPackResources(PackLocationInfo location, PackType type, Supplier<Map<ResourceLocation, byte[]>> generator,
                                  Component description, @Nullable Supplier<byte[]> icon) {
        this.location = location;
        this.type = type;
        this.generator = generator;
        this.description = description;
        this.icon = icon;
    }

    private synchronized Map<ResourceLocation, byte[]> files() {
        if (files == null) {
            files = generator.get();
        }
        return files;
    }

    @Nullable
    @Override
    public IoSupplier<InputStream> getRootResource(String... elements) {
        if (icon == null || elements.length != 1 || !elements[0].equals(PACK_ICON)) {
            return null;
        }
        byte[] data = icon.get();
        return data.length == 0 ? null : () -> new ByteArrayInputStream(data);
    }

    @Nullable
    @Override
    public IoSupplier<InputStream> getResource(PackType packType, ResourceLocation location) {
        if (packType != type) {
            return null;
        }
        byte[] data = files().get(location);
        return data == null ? null : () -> new ByteArrayInputStream(data);
    }

    @Override
    public void listResources(PackType packType, String namespace, String path, ResourceOutput output) {
        if (packType != type) {
            return;
        }
        String prefix = path.endsWith("/") ? path : path + "/";
        files().forEach((file, data) -> {
            if (file.getNamespace().equals(namespace) && file.getPath().startsWith(prefix)) {
                output.accept(file, () -> new ByteArrayInputStream(data));
            }
        });
    }

    @Override
    public Set<String> getNamespaces(PackType packType) {
        if (packType != type) {
            return Set.of();
        }
        return files().keySet().stream().map(ResourceLocation::getNamespace).collect(Collectors.toSet());
    }

    @SuppressWarnings("unchecked")
    @Nullable
    @Override
    public <T> T getMetadataSection(MetadataSectionSerializer<T> deserializer) {
        if (deserializer == PackMetadataSection.TYPE) {
            int format = SharedConstants.getCurrentVersion().getPackVersion(type);
            return (T) new PackMetadataSection(description, format, Optional.empty());
        }
        return null;
    }

    @Override
    public PackLocationInfo location() {
        return location;
    }

    @Override
    public void close() {
    }
}
