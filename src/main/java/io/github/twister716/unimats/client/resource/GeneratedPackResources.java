package io.github.twister716.unimats.client.resource;

import io.github.twister716.unimats.UniMats;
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

public final class GeneratedPackResources implements PackResources {
    private static final String ASSETS_PREFIX = "assets/" + UniMats.MOD_ID + "/";

    private final PackLocationInfo location;
    @Nullable
    private Map<String, byte[]> files;

    public GeneratedPackResources(PackLocationInfo location) {
        this.location = location;
    }

    private synchronized Map<String, byte[]> files() {
        if (files == null) {
            files = GeneratedResources.generate();
        }
        return files;
    }

    @Nullable
    @Override
    public IoSupplier<InputStream> getRootResource(String... elements) {
        return null;
    }

    @Nullable
    @Override
    public IoSupplier<InputStream> getResource(PackType type, ResourceLocation location) {
        if (type != PackType.CLIENT_RESOURCES || !location.getNamespace().equals(UniMats.MOD_ID)) {
            return null;
        }
        byte[] data = files().get(location.getPath());
        return data == null ? null : () -> new ByteArrayInputStream(data);
    }

    @Override
    public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
        if (type != PackType.CLIENT_RESOURCES || !namespace.equals(UniMats.MOD_ID)) {
            return;
        }
        String prefix = path.endsWith("/") ? path : path + "/";
        files().forEach((file, data) -> {
            if (file.startsWith(prefix)) {
                output.accept(UniMats.id(file), () -> new ByteArrayInputStream(data));
            }
        });
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return type == PackType.CLIENT_RESOURCES ? Set.of(UniMats.MOD_ID) : Set.of();
    }

    @SuppressWarnings("unchecked")
    @Nullable
    @Override
    public <T> T getMetadataSection(MetadataSectionSerializer<T> deserializer) {
        if (deserializer == PackMetadataSection.TYPE) {
            int format = SharedConstants.getCurrentVersion().getPackVersion(PackType.CLIENT_RESOURCES);
            return (T) new PackMetadataSection(Component.literal("Universal Materials generated resources"), format, Optional.empty());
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
