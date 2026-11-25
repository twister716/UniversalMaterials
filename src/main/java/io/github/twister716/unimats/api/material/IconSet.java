package io.github.twister716.unimats.api.material;

import io.github.twister716.unimats.UniMats;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class IconSet {
    private static final Map<ResourceLocation, IconSet> REGISTRY = new LinkedHashMap<>();

    public static final IconSet DULL = create(UniMats.id("dull"), null);
    public static final IconSet METALLIC = create(UniMats.id("metallic"), DULL);
    public static final IconSet SHINY = create(UniMats.id("shiny"), METALLIC);

    private final ResourceLocation id;
    @Nullable
    private final IconSet parent;

    private IconSet(ResourceLocation id, @Nullable IconSet parent) {
        this.id = id;
        this.parent = parent;
    }

    /**
     * Creates and registers a new icon set. Missing textures fall back to the parent set.
     */
    public static IconSet create(ResourceLocation id, @Nullable IconSet parent) {
        if (REGISTRY.containsKey(id)) {
            throw new IllegalArgumentException("Icon set already exists: " + id);
        }
        IconSet iconSet = new IconSet(id, parent);
        REGISTRY.put(id, iconSet);
        return iconSet;
    }

    public static Optional<IconSet> get(ResourceLocation id) {
        return Optional.ofNullable(REGISTRY.get(id));
    }

    public static Collection<IconSet> all() {
        return Collections.unmodifiableCollection(REGISTRY.values());
    }

    public ResourceLocation getId() {
        return id;
    }

    @Nullable
    public IconSet getParent() {
        return parent;
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
