package io.github.twister716.unimats.api.material;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.platform.Platform;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class Material {
    private static final Map<ResourceLocation, Material> REGISTRY = new LinkedHashMap<>();

    private final ResourceLocation id;
    private final int color;
    private final IconSet iconSet;
    private final MaterialGroup group;
    private final List<String> mods;
    private final Set<TagPrefix> prefixes;
    private final Set<MaterialFlag> flags;
    private final Map<TagPrefix, ResourceLocation> externalModels;
    private final Map<TagPrefix, ResourceLocation> existingItems;
    private final Set<TagPrefix> restyledPrefixes;
    private final Set<TagPrefix> machineMadePrefixes;
    private final Map<TagPrefix, List<ResourceLocation>> aliases;
    private final Map<TagPrefix, List<ResourceLocation>> extraTags;
    private final Map<TagPrefix, List<ResourceLocation>> keptItems;
    private final Map<TagPrefix, TagPrefix> textureShapes;
    private final List<ResourceLocation> byproducts;
    @Nullable
    private final String oreStyle;
    @Nullable
    private final OreOverlay oreOverlay;
    @Nullable
    private final Integer rawColor;
    private final OreGeneration oreGeneration;
    private final HarvestLevel harvestLevel;
    private final List<ResourceLocation> displayItems;
    @Nullable
    private final ResourceLocation paletteTexture;
    private final boolean paletteGlow;
    @Nullable
    private final TextureStyle textureStyle;
    @Nullable
    private final DyeColor lensColor;
    @Nullable
    private final ResourceLocation nameStyleItem;
    @Nullable
    private final GrindingBall grindingBall;
    private final int singularityCost;
    private final boolean singularity;
    @Nullable
    private final Infusion infusion;

    private Material(Builder builder) {
        this.id = builder.id;
        this.color = builder.color;
        this.iconSet = builder.iconSet;
        this.group = builder.group;
        this.mods = List.copyOf(builder.mods);
        Set<TagPrefix> prefixes = new LinkedHashSet<>(builder.prefixes);
        for (TagPrefix prefix : TagPrefix.all()) {
            prefix.getAddedWith().filter(prefixes::contains).ifPresent(base -> prefixes.add(prefix));
        }
        prefixes.add(TagPrefix.SINGULARITY);
        this.prefixes = Collections.unmodifiableSet(prefixes);
        this.flags = Collections.unmodifiableSet(new LinkedHashSet<>(builder.flags));
        this.externalModels = Collections.unmodifiableMap(new LinkedHashMap<>(builder.externalModels));
        this.existingItems = Collections.unmodifiableMap(new LinkedHashMap<>(builder.existingItems));
        this.restyledPrefixes = Collections.unmodifiableSet(new LinkedHashSet<>(builder.restyledPrefixes));
        this.machineMadePrefixes = Collections.unmodifiableSet(new LinkedHashSet<>(builder.machineMadePrefixes));
        this.aliases = copyLists(builder.aliases);
        this.extraTags = copyLists(builder.extraTags);
        this.keptItems = copyLists(builder.keptItems);
        this.textureShapes = Collections.unmodifiableMap(new LinkedHashMap<>(builder.textureShapes));
        this.byproducts = List.copyOf(builder.byproducts);
        this.oreStyle = builder.oreStyle;
        this.oreOverlay = builder.oreOverlay;
        this.rawColor = builder.rawColor;
        this.oreGeneration = builder.oreGeneration;
        this.harvestLevel = builder.harvestLevel;
        this.displayItems = List.copyOf(builder.displayItems);
        this.paletteTexture = builder.paletteTexture;
        this.paletteGlow = builder.paletteGlow;
        this.textureStyle = builder.textureStyle;
        this.lensColor = builder.lensColor;
        this.nameStyleItem = builder.nameStyleItem;
        this.grindingBall = builder.grindingBall;
        this.singularityCost = builder.singularityCost;
        this.singularity = builder.singularity;
        this.infusion = builder.infusion;
    }

    private static <K> Map<K, List<ResourceLocation>> copyLists(Map<K, List<ResourceLocation>> lists) {
        Map<K, List<ResourceLocation>> copy = new LinkedHashMap<>();
        lists.forEach((key, list) -> copy.put(key, List.copyOf(list)));
        return Collections.unmodifiableMap(copy);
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

    /**
     * Shared materials go to the group of their only loaded mod, or to Integration when several are loaded.
     */
    public MaterialGroup getGroup() {
        if (mods.isEmpty()) {
            return group;
        }
        List<String> loaded = mods.stream().filter(Platform.INSTANCE::isModLoaded).toList();
        if (loaded.size() == 1) {
            return MaterialGroup.ofMod(loaded.get(0));
        }
        return loaded.isEmpty() ? group : MaterialGroups.INTEGRATION;
    }

    public List<String> getMods() {
        return mods;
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

    public Optional<ResourceLocation> getExistingItem(TagPrefix prefix) {
        return Optional.ofNullable(existingItems.get(prefix));
    }

    public List<ResourceLocation> getAliases(TagPrefix prefix) {
        return aliases.getOrDefault(prefix, List.of());
    }

    public List<ResourceLocation> getExtraTags(TagPrefix prefix) {
        return extraTags.getOrDefault(prefix, List.of());
    }

    public TagPrefix getTextureShape(TagPrefix prefix) {
        return textureShapes.getOrDefault(prefix, prefix);
    }

    public boolean keepsItem(TagPrefix prefix, ResourceLocation item) {
        return keptItems.getOrDefault(prefix, List.of()).contains(item);
    }

    public boolean hasOre() {
        return oreStyle != null;
    }

    /**
     * The color used for ores and raw materials. Defaults to the material color.
     */
    public int getRawColor() {
        return rawColor != null ? rawColor : color;
    }

    public List<ResourceLocation> getDisplayItems() {
        return displayItems;
    }

    /**
     * Prefixes whose existing items from other mods are redrawn in Universal Materials' shapes.
     */
    public Set<TagPrefix> getRestyledPrefixes() {
        return restyledPrefixes;
    }

    /**
     * Whether the given item is one of this material's existing items that other mods' machines may make.
     */
    public boolean isMachineMade(ResourceLocation item) {
        return machineMadePrefixes.stream().anyMatch(prefix -> item.equals(existingItems.get(prefix)));
    }

    public Optional<ResourceLocation> getPaletteTexture() {
        return Optional.ofNullable(paletteTexture);
    }

    public boolean hasPaletteGlow() {
        return paletteGlow;
    }

    public Optional<TextureStyle> getTextureStyle() {
        return Optional.ofNullable(textureStyle);
    }

    public Optional<ResourceLocation> getNameStyleItem() {
        return Optional.ofNullable(nameStyleItem);
    }

    public Optional<DyeColor> getLensColor() {
        return Optional.ofNullable(lensColor);
    }

    /**
     * How many items the Neutron Compressor needs for this material's singularity.
     */
    public int getSingularityCost() {
        return singularityCost;
    }

    /**
     * Whether this material can have an Avaritia singularity at all; the config can still turn it off.
     */
    public boolean canHaveSingularity() {
        return singularity;
    }

    public Optional<GrindingBall> getGrindingBall() {
        return Optional.ofNullable(grindingBall);
    }

    public Optional<Infusion> getInfusion() {
        return Optional.ofNullable(infusion);
    }

    public HarvestLevel getHarvestLevel() {
        return harvestLevel;
    }

    public OreGeneration getOreGeneration() {
        return oreGeneration;
    }

    public Optional<String> getOreStyle() {
        return Optional.ofNullable(oreStyle);
    }

    public Optional<OreOverlay> getOreOverlay() {
        return Optional.ofNullable(oreOverlay);
    }

    public List<Material> getByproducts() {
        return byproducts.stream().map(Material::get).flatMap(Optional::stream).toList();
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
        private final List<String> mods = new ArrayList<>();
        private final Set<TagPrefix> prefixes = new LinkedHashSet<>();
        private final Set<MaterialFlag> flags = new LinkedHashSet<>();
        private final Map<TagPrefix, ResourceLocation> externalModels = new LinkedHashMap<>();
        private final Map<TagPrefix, ResourceLocation> existingItems = new LinkedHashMap<>();
        private final Set<TagPrefix> restyledPrefixes = new LinkedHashSet<>();
        private final Set<TagPrefix> machineMadePrefixes = new LinkedHashSet<>();
        private final Map<TagPrefix, List<ResourceLocation>> aliases = new LinkedHashMap<>();
        private final Map<TagPrefix, List<ResourceLocation>> extraTags = new LinkedHashMap<>();
        private final Map<TagPrefix, List<ResourceLocation>> keptItems = new LinkedHashMap<>();
        private final Map<TagPrefix, TagPrefix> textureShapes = new LinkedHashMap<>();
        private final List<ResourceLocation> byproducts = new ArrayList<>();
        @Nullable
        private String oreStyle;
        @Nullable
        private OreOverlay oreOverlay;
        @Nullable
        private Integer rawColor;
        private OreGeneration oreGeneration = OreGeneration.DEFAULT;
        private HarvestLevel harvestLevel = HarvestLevel.IRON;
        private final List<ResourceLocation> displayItems = new ArrayList<>();
        @Nullable
        private ResourceLocation paletteTexture;
        private boolean paletteGlow;
        @Nullable
        private TextureStyle textureStyle;
        @Nullable
        private DyeColor lensColor;
        @Nullable
        private ResourceLocation nameStyleItem;
        @Nullable
        private GrindingBall grindingBall;
        private int singularityCost = 1000;
        private boolean singularity = true;
        @Nullable
        private Infusion infusion;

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

        /**
         * Marks this material as used by several mods. It is shown in the group of the only loaded one,
         * or in the Integration group when more than one is loaded.
         */
        public Builder mods(String... modIds) {
            this.mods.addAll(List.of(modIds));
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

        public Builder externalModel(TagPrefix prefix, String model) {
            return externalModel(prefix, UniMats.parse(model));
        }

        /**
         * Treats another mod's item as this form of the material, e.g. an untagged ingot.
         * It gets the form's tag and is unified into this material's item.
         */
        public Builder alias(TagPrefix prefix, String item) {
            this.prefixes.add(prefix);
            this.aliases.computeIfAbsent(prefix, key -> new ArrayList<>()).add(UniMats.parse(item));
            return this;
        }

        /**
         * Draws this form with the base texture of another form, e.g. a block that looks like a raw ore block.
         * The texture is tinted with the material color in the raw ore style, not with the palette texture.
         */
        public Builder textureShape(TagPrefix prefix, TagPrefix shape) {
            this.textureShapes.put(prefix, shape);
            return this;
        }

        /**
         * Leaves an item in this form's tag as it is instead of unifying it,
         * e.g. AE2's charged certus quartz, which shares the certus quartz gem tag.
         */
        public Builder keepItem(TagPrefix prefix, String item) {
            this.keptItems.computeIfAbsent(prefix, key -> new ArrayList<>()).add(UniMats.parse(item));
            return this;
        }

        /**
         * Also puts this form into another item tag, e.g. "c:silicon" for silicon gems.
         * The tag gets this form's whole tag, so every unified copy is accepted there.
         */
        public Builder extraTag(TagPrefix prefix, String tag) {
            this.prefixes.add(prefix);
            this.extraTags.computeIfAbsent(prefix, key -> new ArrayList<>()).add(UniMats.parse(tag));
            return this;
        }

        /**
         * Uses an item that already exists, e.g. "minecraft:iron_ingot", for this prefix.
         * Universal Materials will not register its own item for it and unifies into the given item instead.
         */
        public Builder existingItem(TagPrefix prefix, String item) {
            this.prefixes.add(prefix);
            this.existingItems.put(prefix, UniMats.parse(item));
            return this;
        }

        /**
         * Redraws the textures of this material's existing items for the given prefixes in Universal Materials' shapes,
         * keeping their original colors. The original textures are only read at runtime and never bundled.
         */
        public Builder restyleExisting(TagPrefix... prefixes) {
            Collections.addAll(this.restyledPrefixes, prefixes);
            return this;
        }

        /**
         * Lets other mods' machines make this material's existing items of the given prefixes,
         * e.g. plates that their own mod only makes by hand. Machine recipes skip other mods' items otherwise.
         */
        public Builder machineMade(TagPrefix... prefixes) {
            Collections.addAll(this.machineMadePrefixes, prefixes);
            return this;
        }

        /**
         * Sets the byproducts of ore processing. Names without a namespace refer to Universal Materials materials.
         */
        public Builder byproducts(String... materials) {
            for (String material : materials) {
                this.byproducts.add(UniMats.parse(material));
            }
            return this;
        }

        /**
         * Gives this material ores, raw materials and raw blocks, using the default ore overlay.
         */
        public Builder ore() {
            return ore("ore_2");
        }

        /**
         * Adds ores that reuse another mod's ore pattern on every ground.
         *
         * @param texture the other mod's ore block texture
         * @param ground  the vanilla block the pattern was drawn on, e.g. "netherrack"
         */
        public Builder oreFrom(String texture, String ground) {
            this.oreOverlay = new OreOverlay(UniMats.parse(texture), UniMats.id("minecraft", "textures/block/" + ground + ".png"));
            return ore();
        }

        /**
         * Adds only ore blocks on every ground, using another mod's transparent ore overlay, without the ore processing forms.
         * The ores drop the raw material if there is one, and the gem otherwise.
         *
         * @param overlay the other mod's ore overlay texture, e.g. "thaumaturge:block/ore_amber_overlay"
         */
        public Builder oreBlocksFrom(String overlay) {
            this.oreOverlay = new OreOverlay(UniMats.parse(overlay), null);
            this.oreStyle = "ore_2";
            Collections.addAll(this.prefixes, TagPrefix.ORE, TagPrefix.DEEPSLATE_ORE, TagPrefix.NETHERRACK_ORE, TagPrefix.END_STONE_ORE);
            return this;
        }

        /**
         * Gives this material ores, raw materials and raw blocks, using the given ore overlay
         * from textures/base/ore/.
         */
        public Builder ore(String style) {
            this.oreStyle = style;
            Collections.addAll(this.prefixes, TagPrefix.RAW, TagPrefix.RAW_BLOCK, TagPrefix.ORE,
                    TagPrefix.DEEPSLATE_ORE, TagPrefix.NETHERRACK_ORE, TagPrefix.END_STONE_ORE,
                    TagPrefix.CLUMP, TagPrefix.SHARD, TagPrefix.CRYSTAL, TagPrefix.DIRTY_DUST, TagPrefix.ORE_PEBBLES,
                    TagPrefix.SMALL_CLUMP, TagPrefix.REFINED_GEM, TagPrefix.RESOURCE_NODE);
            return this;
        }

        /**
         * Sets a separate color for ores and raw materials, like raw iron differs from iron ingots.
         */
        public Builder rawColor(int rawColor) {
            this.rawColor = rawColor;
            return this;
        }

        /**
         * Shows another item next to this material in the creative tab, without tagging or unifying it.
         */
        public Builder displayItem(String item) {
            this.displayItems.add(UniMats.parse(item));
            return this;
        }

        /**
         * Colors generated textures with the colors of another mod's texture, e.g. "envirocore:item/powder/litherite".
         * Animated textures stay animated. The texture is only read at runtime and never bundled.
         */
        public Builder paletteTexture(String texture) {
            this.paletteTexture = UniMats.parse(texture);
            return this;
        }

        /**
         * Keeps the bright outline of the palette texture as a glow around generated shapes.
         */
        public Builder paletteGlow() {
            this.paletteGlow = true;
            return this;
        }

        /**
         * Draws generated textures in a special style with the palette texture's colors.
         */
        public Builder textureStyle(TextureStyle style) {
            this.textureStyle = style;
            return this;
        }

        /**
         * Gives generated items the same name color and style as another mod's item, e.g. a tiered crystal.
         * When that item's name has no color of its own, the color of its rarity is used.
         */
        public Builder nameStyleFrom(String item) {
            this.nameStyleItem = UniMats.parse(item);
            return this;
        }

        /**
         * Sets the lens color that focuses ore-producing machines on this material, e.g. the Environmental Tech void miner.
         */
        public Builder lensColor(DyeColor color) {
            this.lensColor = color;
            return this;
        }

        /**
         * Sets how many items the Neutron Compressor needs for this material's singularity. Defaults to 1000.
         */
        public Builder singularityCost(int cost) {
            this.singularityCost = cost;
            return this;
        }

        /**
         * Gives this material no Avaritia singularity.
         */
        public Builder noSingularity() {
            this.singularity = false;
            return this;
        }

        /**
         * Adds an Ender IO grinding ball with the given values.
         */
        public Builder grindingBall(float outputMultiplier, float bonusMultiplier, int durability, float powerUse) {
            this.prefixes.add(TagPrefix.GRINDING_BALL);
            this.grindingBall = new GrindingBall(outputMultiplier, bonusMultiplier, durability, powerUse);
            return this;
        }

        /**
         * Adds a Mekanism infuse type and enriched item made from this material.
         */
        public Builder infusion(String enrichedTemplate, int color) {
            this.prefixes.add(TagPrefix.ENRICHED);
            this.infusion = new Infusion(enrichedTemplate, color);
            return this;
        }

        /**
         * Sets the tool tier needed to mine this material's blocks. Defaults to iron.
         */
        public Builder harvestLevel(HarvestLevel harvestLevel) {
            this.harvestLevel = harvestLevel;
            return this;
        }

        public Builder oreGeneration(int veinSize, int veinsPerChunk, int minY, int maxY) {
            this.oreGeneration = new OreGeneration(veinSize, veinsPerChunk, minY, maxY);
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
