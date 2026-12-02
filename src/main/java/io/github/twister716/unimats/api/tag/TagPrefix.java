package io.github.twister716.unimats.api.tag;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.platform.Platform;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

public final class TagPrefix {
    private static final Map<ResourceLocation, TagPrefix> REGISTRY = new LinkedHashMap<>();

    public static final TagPrefix INGOT = builder("ingot", "ingots/%s", "%s_ingot").build();
    public static final TagPrefix GEM = builder("gem", "gems/%s", "%s_gem").build();
    public static final TagPrefix NUGGET = builder("nugget", "nuggets/%s", "%s_nugget").build();
    public static final TagPrefix DUST = builder("dust", "dusts/%s", "%s_dust").build();
    public static final TagPrefix SMALL_DUST = builder("small_dust", "small_dusts/%s", "small_%s_dust").build();
    public static final TagPrefix TINY_DUST = builder("tiny_dust", "tiny_dusts/%s", "tiny_%s_dust").build();
    public static final TagPrefix PLATE = builder("plate", "plates/%s", "%s_plate").build();
    public static final TagPrefix GEAR = builder("gear", "gears/%s", "%s_gear").build();
    public static final TagPrefix ROD = builder("rod", "rods/%s", "%s_rod").build();
    public static final TagPrefix WIRE = builder("wire", "wires/%s", "%s_wire").build();
    public static final TagPrefix BARE_WIRE = builder("bare_wire", "bare_wires/%s", "bare_%s_wire")
            .addedWith(PLATE)
            .needs(PLATE)
            .requiresMod("industrial_core")
            .creativeGroup(UniMats.id("industrial_core"))
            .externalTexture(new ExternalTexture("industrial_core", "item/bare_%s_wire", "copper", false))
            .build();
    public static final TagPrefix GRINDING_BALL = builder("grinding_ball", "grinding_balls/%s", "%s_grinding_ball")
            .needs(INGOT)
            .requiresMod("enderio")
            .creativeGroup(UniMats.id("enderio"))
            .parentTag(UniMats.id("enderio", "grinding_balls"))
            .build();
    public static final TagPrefix BLOCK = builder("block", "storage_blocks/%s", "%s_block")
            .block(() -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL))
            .build();
    public static final TagPrefix RAW = builder("raw", "raw_materials/%s", "raw_%s").oreRelated().build();
    public static final TagPrefix RAW_BLOCK = builder("raw_block", "storage_blocks/raw_%s", "raw_%s_block")
            .block(() -> BlockBehaviour.Properties.of().mapColor(MapColor.RAW_IRON).strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.STONE))
            .oreRelated()
            .build();
    public static final TagPrefix CLUMP = builder("clump", "clumps/%s", "%s_clump")
            .oreRelated()
            .requiresMod("mekanism", "oritech")
            .creativeGroup(UniMats.id("mekanism"))
            .creativeGroup(UniMats.id("oritech"))
            .parentTag(UniMats.id("mekanism", "clumps"))
            .externalTexture(new ExternalTexture("mekanism", "item/clump_%s", "iron", false))
            .externalTexture(new ExternalTexture("oritech", "item/%s_clump", "iron", false))
            .keepItemsOf("oritech")
            .build();
    public static final TagPrefix SMALL_CLUMP = oritech("small_clump", "small_clumps/%s", "small_%s_clump", "item/small_%s_clump");
    public static final TagPrefix REFINED_GEM = oritech("refined_gem", "refined_gems/%s", "refined_%s_gem", "item/%s_gem");
    public static final TagPrefix RESOURCE_NODE = builder("resource_node", "resource_nodes/%s", "%s_resource_node")
            .block(() -> BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK))
            .oreRelated()
            .oreGround(UniMats.id("minecraft", "textures/block/bedrock.png"))
            .requiresMod("oritech")
            .creativeGroup(UniMats.id("oritech"))
            .parentTag(UniMats.id("oritech", "resource_nodes"))
            .build();
    public static final TagPrefix SHARD = mekanism("shard", "shards/%s", "%s_shard");
    public static final TagPrefix CRYSTAL = mekanism("crystal", "crystals/%s", "%s_crystal");
    public static final TagPrefix DIRTY_DUST = mekanism("dirty_dust", "dirty_dusts/%s", "dirty_%s_dust");
    public static final TagPrefix ORE_PEBBLES = builder("ore_pebbles", "ore_pebbles/%s", "%s_ore_pebbles")
            .oreRelated()
            .requiresMod("ltxi")
            .creativeGroup(UniMats.id("ltxi"))
            .externalTexture(new ExternalTexture("ltxi", "item/ore_pebble/%s", "titanium", false))
            .build();
    public static final TagPrefix ENRICHED = builder("enriched", "enriched/%s", "enriched_%s")
            .needs(DUST)
            .requiresMod("mekanism")
            .creativeGroup(UniMats.id("mekanism"))
            .parentTag(UniMats.id("mekanism", "enriched"))
            .externalTexture(new ExternalTexture("mekanism", "item/enriched_%s", "tin", false))
            .build();
    public static final TagPrefix ORE = ore("ore", "%s_ore", "stone", "ores_in_ground/stone",
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.STONE));
    public static final TagPrefix DEEPSLATE_ORE = ore("deepslate_ore", "deepslate_%s_ore", "deepslate", "ores_in_ground/deepslate",
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE));
    public static final TagPrefix NETHERRACK_ORE = ore("netherrack_ore", "nether_%s_ore", "netherrack", "ores_in_ground/netherrack",
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.NETHER_ORE));
    public static final TagPrefix END_STONE_ORE = ore("end_stone_ore", "end_%s_ore", "end_stone", null,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(3.0F, 9.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.STONE));
    public static final TagPrefix SINGULARITY = builder("singularity", "singularities/%s", "%s_singularity")
            .requiresMod("avaritia")
            .build();

    private final ResourceLocation id;
    private final String tagPattern;
    private final String idPattern;
    @Nullable
    private final Supplier<BlockBehaviour.Properties> blockProperties;
    private final List<String> extraTags;
    @Nullable
    private final String oreVariant;
    private final boolean oreRelated;
    @Nullable
    private final ResourceLocation oreGround;
    private final List<String> requiredMods;
    private final List<ExternalTexture> externalTextures;
    private final List<String> keptMods;
    private final List<ResourceLocation> creativeGroups;
    private final List<ResourceLocation> parentTags;
    @Nullable
    private final TagPrefix addedWith;
    @Nullable
    private final TagPrefix needs;

    private TagPrefix(Builder builder) {
        this.id = builder.id;
        this.tagPattern = builder.tagPattern;
        this.idPattern = builder.idPattern;
        this.blockProperties = builder.blockProperties;
        this.extraTags = List.copyOf(builder.extraTags);
        this.oreVariant = builder.oreVariant;
        this.oreRelated = builder.oreRelated;
        this.oreGround = builder.oreGround;
        this.requiredMods = List.copyOf(builder.requiredMods);
        this.externalTextures = List.copyOf(builder.externalTextures);
        this.keptMods = List.copyOf(builder.keptMods);
        this.creativeGroups = List.copyOf(builder.creativeGroups);
        this.parentTags = List.copyOf(builder.parentTags);
        this.addedWith = builder.addedWith;
        this.needs = builder.needs;
    }

    /**
     * Starts building a tag prefix.
     * {@code tagPattern} is the common tag path, e.g. "ingots/%s" for c:ingots/iron.
     * {@code idPattern} builds the item id from the material name, e.g. "%s_ingot" for iron_ingot.
     */
    public static Builder builder(ResourceLocation id, String tagPattern, String idPattern) {
        return new Builder(id, tagPattern, idPattern);
    }

    private static Builder builder(String name, String tagPattern, String idPattern) {
        return builder(UniMats.id(name), tagPattern, idPattern);
    }

    private static TagPrefix ore(String name, String idPattern, String ground, @Nullable String groundTag,
                                 Supplier<BlockBehaviour.Properties> properties) {
        Builder builder = builder(name, "ores/%s", idPattern)
                .block(properties)
                .oreRelated()
                .oreVariant(ground)
                .extraTag("ore_rates/singular")
                .oreGround(UniMats.id("minecraft", "textures/block/" + ground + ".png"));
        if (groundTag != null) {
            builder.extraTag(groundTag);
        }
        return builder.build();
    }

    private static TagPrefix mekanism(String name, String tagPattern, String idPattern) {
        return builder(name, tagPattern, idPattern)
                .oreRelated()
                .requiresMod("mekanism")
                .creativeGroup(UniMats.id("mekanism"))
                .parentTag(UniMats.id("mekanism", tagPattern.substring(0, tagPattern.indexOf('/'))))
                .externalTexture(new ExternalTexture("mekanism", "item/" + name + "_%s", "iron", name.equals("dirty_dust")))
                .build();
    }

    private static TagPrefix oritech(String name, String tagPattern, String idPattern, String texturePattern) {
        return builder(name, tagPattern, idPattern)
                .oreRelated()
                .requiresMod("oritech")
                .creativeGroup(UniMats.id("oritech"))
                .externalTexture(new ExternalTexture("oritech", texturePattern, "iron", false))
                .build();
    }

    public static Optional<TagPrefix> get(ResourceLocation id) {
        return Optional.ofNullable(REGISTRY.get(id));
    }

    public static Collection<TagPrefix> all() {
        return Collections.unmodifiableCollection(REGISTRY.values());
    }

    public ResourceLocation getId() {
        return id;
    }

    public String getTagFolder() {
        int slash = tagPattern.indexOf('/');
        return slash < 0 ? tagPattern : tagPattern.substring(0, slash);
    }

    public String getTranslationKey() {
        return "tagprefix." + id.getNamespace() + "." + id.getPath();
    }

    public String getItemPath(Material material) {
        return String.format(idPattern, material.getName());
    }

    public boolean isBlock() {
        return blockProperties != null;
    }

    public BlockBehaviour.Properties createBlockProperties() {
        if (blockProperties == null) {
            throw new IllegalStateException("Tag prefix is not a block: " + id);
        }
        return blockProperties.get();
    }

    public List<String> getExtraTags() {
        return extraTags;
    }

    /**
     * The ground this ore is in, e.g. "stone" or "deepslate". Ores of every ground share one tag,
     * so unification only replaces ores of the same ground.
     */
    public Optional<String> getOreVariant() {
        return Optional.ofNullable(oreVariant);
    }

    public boolean isOreRelated() {
        return oreRelated;
    }

    public Optional<ResourceLocation> getOreGround() {
        return Optional.ofNullable(oreGround);
    }

    /**
     * The mods this prefix needs. It is registered when any one of them is loaded.
     */
    public List<String> getRequiredMods() {
        return requiredMods;
    }

    /**
     * @deprecated Use {@link #getRequiredMods()}, as a prefix can need one of several mods.
     */
    @Deprecated
    public Optional<String> getRequiredMod() {
        return requiredMods.stream().findFirst();
    }

    /**
     * Whether items of this prefix from the given mod stay as they are instead of being unified.
     */
    public boolean keepsItemsOf(String namespace) {
        return keptMods.contains(namespace);
    }

    public boolean isRequiredModLoaded() {
        return requiredMods.isEmpty() || requiredMods.stream().anyMatch(Platform.INSTANCE::isModLoaded);
    }

    /**
     * The texture source of the first loaded mod that provides one.
     */
    public Optional<ExternalTexture> getExternalTexture() {
        return externalTextures.stream().filter(texture -> Platform.INSTANCE.isModLoaded(texture.modId())).findFirst();
    }

    /**
     * The first creative tab group set for this prefix.
     */
    public Optional<ResourceLocation> getCreativeGroup() {
        return creativeGroups.stream().findFirst();
    }

    /**
     * Creative tab groups in order of preference; the first one whose mod is loaded is used.
     */
    public List<ResourceLocation> getCreativeGroups() {
        return creativeGroups;
    }

    public List<ResourceLocation> getParentTags() {
        return parentTags;
    }

    public Optional<TagPrefix> getAddedWith() {
        return Optional.ofNullable(addedWith);
    }

    public Optional<TagPrefix> getNeeds() {
        return Optional.ofNullable(needs);
    }

    public ResourceLocation tagId(Material material) {
        return tagId(material.getName());
    }

    public ResourceLocation tagId(String materialName) {
        return UniMats.id(CommonTags.NAMESPACE, String.format(tagPattern, materialName));
    }

    public TagKey<Item> itemTag(Material material) {
        return TagKey.create(Registries.ITEM, tagId(material));
    }

    @Override
    public String toString() {
        return id.toString();
    }

    public static final class Builder {
        private final ResourceLocation id;
        private final String tagPattern;
        private final String idPattern;
        @Nullable
        private Supplier<BlockBehaviour.Properties> blockProperties;
        private final List<String> extraTags = new ArrayList<>();
        @Nullable
        private String oreVariant;
        private boolean oreRelated;
        @Nullable
        private ResourceLocation oreGround;
        private final List<String> requiredMods = new ArrayList<>();
        private final List<ExternalTexture> externalTextures = new ArrayList<>();
        private final List<String> keptMods = new ArrayList<>();
        private final List<ResourceLocation> creativeGroups = new ArrayList<>();
        private final List<ResourceLocation> parentTags = new ArrayList<>();
        @Nullable
        private TagPrefix addedWith;
        @Nullable
        private TagPrefix needs;

        private Builder(ResourceLocation id, String tagPattern, String idPattern) {
            this.id = id;
            this.tagPattern = tagPattern;
            this.idPattern = idPattern;
        }

        /**
         * Makes this prefix a block with the given properties.
         */
        public Builder block(Supplier<BlockBehaviour.Properties> properties) {
            this.blockProperties = properties;
            return this;
        }

        /**
         * Adds another common tag path, e.g. "ore_rates/singular".
         */
        public Builder extraTag(String tagPath) {
            this.extraTags.add(tagPath);
            return this;
        }

        public Builder oreVariant(String ground) {
            this.oreVariant = ground;
            return this;
        }

        /**
         * Marks this prefix as part of ore processing. It is only used by materials with ores,
         * and registered whenever the material itself is registered.
         */
        public Builder oreRelated() {
            this.oreRelated = true;
            return this;
        }

        public Builder oreGround(ResourceLocation texture) {
            this.oreGround = texture;
            return this;
        }

        /**
         * Only registers this prefix when one of the given mods is loaded.
         */
        public Builder requiresMod(String... modIds) {
            Collections.addAll(this.requiredMods, modIds);
            return this;
        }

        /**
         * Adds a texture source. When several are given, the first one whose mod is loaded is used.
         */
        /**
         * Leaves items of this prefix from the given mods out of unification, e.g. a mod's own processing intermediates.
         */
        public Builder keepItemsOf(String... modIds) {
            Collections.addAll(this.keptMods, modIds);
            return this;
        }

        public Builder externalTexture(ExternalTexture texture) {
            this.externalTextures.add(texture);
            return this;
        }

        /**
         * Shows items of this prefix in the given material group of the creative tab,
         * instead of the material's own group. Call again to add fallback groups.
         */
        public Builder creativeGroup(ResourceLocation group) {
            this.creativeGroups.add(group);
            return this;
        }

        /**
         * Adds each material tag of this prefix (e.g. c:clumps/tin) to another tag (e.g. mekanism:clumps).
         */
        public Builder parentTag(ResourceLocation tag) {
            this.parentTags.add(tag);
            return this;
        }

        /**
         * Adds this prefix to every material that has the given prefix.
         */
        public Builder addedWith(TagPrefix prefix) {
            this.addedWith = prefix;
            return this;
        }

        /**
         * Only creates this prefix for a material whose given prefix exists, either as its own item or another mod's.
         */
        public Builder needs(TagPrefix prefix) {
            this.needs = prefix;
            return this;
        }

        public TagPrefix build() {
            if (REGISTRY.containsKey(id)) {
                throw new IllegalArgumentException("Tag prefix already exists: " + id);
            }
            TagPrefix prefix = new TagPrefix(this);
            REGISTRY.put(id, prefix);
            return prefix;
        }
    }
}
