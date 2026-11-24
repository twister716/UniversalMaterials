package io.github.twister716.unimats.api.material;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.tag.TagPrefix;
import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class Material {
    private static final Map<ResourceLocation, Material> REGISTRY = new LinkedHashMap<>();

    private final ResourceLocation id;
    private final int color;
    private final IconSet iconSet;
    private final MaterialGroup group;
    private final Set<TagPrefix> prefixes;
    private final Set<MaterialFlag> flags;
    private final Map<TagPrefix, ResourceLocation> externalModels;

    private Material(Builder builder) {
        this.id = builder.id;
        this.color = builder.color;
        this.iconSet = builder.iconSet;
        this.group = builder.group;
        this.prefixes = Collections.unmodifiableSet(new LinkedHashSet<>(builder.prefixes));
        this.flags = Collections.unmodifiableSet(new LinkedHashSet<>(builder.flags));
        this.externalModels = Collections.unmodifiableMap(new LinkedHashMap<>(builder.externalModels));
    }

    /**
     * Starts building a material in the given namespace. Call {@link Builder#build()} to register it.
     */
    public static Builder builder(ResourceLocation id) {
        return new Builder(id);
    }

    public static Builder builder(String name) {
        return builder(UniMats.id(name));
    }

    public static Optional<Material> get(ResourceLocation id) {
        return Optional.ofNullable(REGISTRY.get(id));
    }

    public static Collection<Material> all() {
        return Collections.unmodifiableCollection(REGISTRY.values());
    }

    public ResourceLocation getId() {
        return id;
    }

    public String getName() {
        return id.getPath();
    }

    public int getColor() {
        return color;
    }

    public IconSet getIconSet() {
        return iconSet;
    }

    public MaterialGroup getGroup() {
        return group;
    }

    public Set<TagPrefix> getPrefixes() {
        return prefixes;
    }

    public boolean hasPrefix(TagPrefix prefix) {
        return prefixes.contains(prefix);
    }

    public Set<MaterialFlag> getFlags() {
        return flags;
    }

    public boolean hasFlag(MaterialFlag flag) {
        return flags.contains(flag);
    }

    public Optional<ResourceLocation> getExternalModel(TagPrefix prefix) {
        return Optional.ofNullable(externalModels.get(prefix));
    }

    public String getTranslationKey() {
        return "material." + id.getNamespace() + "." + id.getPath();
    }

    @Override
    public String toString() {
        return id.toString();
    }

    public static final class Builder {
        private final ResourceLocation id;
        private int color = 0xFFFFFF;
        private IconSet iconSet = IconSet.DULL;
        private MaterialGroup group = MaterialGroups.GENERAL;
        private final Set<TagPrefix> prefixes = new LinkedHashSet<>();
        private final Set<MaterialFlag> flags = new LinkedHashSet<>();
        private final Map<TagPrefix, ResourceLocation> externalModels = new LinkedHashMap<>();

        private Builder(ResourceLocation id) {
            this.id = id;
        }

        public Builder color(int color) {
            this.color = color;
            return this;
        }

        public Builder iconSet(IconSet iconSet) {
            this.iconSet = iconSet;
            return this;
        }

        public Builder group(MaterialGroup group) {
            this.group = group;
            return this;
        }

        public Builder prefixes(TagPrefix... prefixes) {
            Collections.addAll(this.prefixes, prefixes);
            return this;
        }

        public Builder flags(MaterialFlag... flags) {
            Collections.addAll(this.flags, flags);
            return this;
        }

        /**
         * Uses another mod's model for this prefix instead of a generated one, e.g. "enderio:item/dark_steel_ingot".
         * The model is only referenced at runtime and never bundled.
         */
        public Builder externalModel(TagPrefix prefix, ResourceLocation model) {
            this.externalModels.put(prefix, model);
            return this;
        }

        public Material build() {
            if (REGISTRY.containsKey(id)) {
                throw new IllegalArgumentException("Material already exists: " + id);
            }
            Material material = new Material(this);
            REGISTRY.put(id, material);
            return material;
        }
    }
}
