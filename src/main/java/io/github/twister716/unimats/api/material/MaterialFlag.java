package io.github.twister716.unimats.api.material;

import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class MaterialFlag {
    private static final Map<ResourceLocation, MaterialFlag> REGISTRY = new LinkedHashMap<>();

    private final ResourceLocation id;

    private MaterialFlag(ResourceLocation id) {
        this.id = id;
    }

    /**
     * Creates and registers a new flag. Must be called before materials are registered.
     */
    public static MaterialFlag create(ResourceLocation id) {
        if (REGISTRY.containsKey(id)) {
            throw new IllegalArgumentException("Material flag already exists: " + id);
        }
        MaterialFlag flag = new MaterialFlag(id);
        REGISTRY.put(id, flag);
        return flag;
    }

    public static Optional<MaterialFlag> get(ResourceLocation id) {
        return Optional.ofNullable(REGISTRY.get(id));
    }

    public static Collection<MaterialFlag> all() {
        return Collections.unmodifiableCollection(REGISTRY.values());
    }

    public ResourceLocation getId() {
        return id;
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
