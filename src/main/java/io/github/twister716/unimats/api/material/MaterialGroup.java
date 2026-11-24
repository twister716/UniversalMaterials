package io.github.twister716.unimats.api.material;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.platform.Platform;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class MaterialGroup {
    private static final Map<ResourceLocation, MaterialGroup> REGISTRY = new LinkedHashMap<>();

    private final ResourceLocation id;
    @Nullable
    private final String modId;
    @Nullable
    private ResourceLocation banner;

    private MaterialGroup(ResourceLocation id, @Nullable String modId) {
        this.id = id;
        this.modId = modId;
    }

    /**
     * Creates a group whose header is translated from "group.&lt;namespace&gt;.&lt;path&gt;".
     */
    public static MaterialGroup create(ResourceLocation id) {
        return register(new MaterialGroup(id, null));
    }

    /**
     * Returns the group for materials specific to a mod. Its header shows the mod's display name.
     */
    public static MaterialGroup ofMod(String modId) {
        ResourceLocation id = UniMats.id(modId);
        MaterialGroup existing = REGISTRY.get(id);
        return existing != null ? existing : register(new MaterialGroup(id, modId));
    }

    private static MaterialGroup register(MaterialGroup group) {
        if (REGISTRY.containsKey(group.id)) {
            throw new IllegalArgumentException("Material group already exists: " + group.id);
        }
        REGISTRY.put(group.id, group);
        return group;
    }

    public static Optional<MaterialGroup> get(ResourceLocation id) {
        return Optional.ofNullable(REGISTRY.get(id));
    }

    public static Collection<MaterialGroup> all() {
        return Collections.unmodifiableCollection(REGISTRY.values());
    }

    public ResourceLocation getId() {
        return id;
    }

    /**
     * Draws the creative tab header with this texture (162x18) instead of the default bar.
     */
    public MaterialGroup withBanner(ResourceLocation texture) {
        this.banner = texture;
        return this;
    }

    public Optional<ResourceLocation> getBanner() {
        return Optional.ofNullable(banner);
    }

    public Component getDisplayName() {
        if (modId != null) {
            return Component.literal(Platform.INSTANCE.getModDisplayName(modId).orElse(modId));
        }
        return Component.translatable("group." + id.getNamespace() + "." + id.getPath());
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
