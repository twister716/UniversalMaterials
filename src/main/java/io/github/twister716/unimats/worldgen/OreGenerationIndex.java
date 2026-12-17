package io.github.twister716.unimats.worldgen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.CommonTags;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.content.UniMatsContent;
import io.github.twister716.unimats.platform.ModSource;
import io.github.twister716.unimats.platform.Platform;
import io.github.twister716.unimats.unification.OreVariants;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class OreGenerationIndex {
    private static final Map<String, TagPrefix> VARIANT_PREFIXES = Map.of(
            OreVariants.STONE, TagPrefix.ORE,
            OreVariants.DEEPSLATE, TagPrefix.DEEPSLATE_ORE,
            OreVariants.NETHERRACK, TagPrefix.NETHERRACK_ORE,
            OreVariants.END_STONE, TagPrefix.END_STONE_ORE
    );

    private static final List<String> TAG_DIRECTORIES = List.of(CommonTags.BLOCK_TAG_DIR, CommonTags.ITEM_TAG_DIR);

    @Nullable
    private static OreGenerationIndex instance;

    private final Map<ResourceLocation, ResourceLocation> replacements = new HashMap<>();
    private final Map<ResourceLocation, Material> materials = new HashMap<>();
    private final Set<Material> generatedByMods = new LinkedHashSet<>();

    private OreGenerationIndex() {
    }

    public static synchronized OreGenerationIndex get() {
        if (instance == null) {
            instance = build();
        }
        return instance;
    }

    public Optional<ResourceLocation> getReplacement(ResourceLocation block) {
        return Optional.ofNullable(replacements.get(block));
    }

    public boolean isOtherModOre(ResourceLocation block) {
        return materials.containsKey(block);
    }

    public boolean isGeneratedByMods(Material material) {
        return generatedByMods.contains(material);
    }

    private static OreGenerationIndex build() {
        OreGenerationIndex index = new OreGenerationIndex();
        List<ModSource> sources = Platform.INSTANCE.getModSources().stream()
                .filter(source -> !source.modId().equals(UniMats.MOD_ID))
                .toList();
        Map<ResourceLocation, Set<String>> tags = new HashMap<>();
        Map<ResourceLocation, Set<ResourceLocation>> resolved = new HashMap<>();

        OreVariants variants = OreVariants.create(tag -> resolve(sources, tags, resolved, tag));
        Set<String> registered = new HashSet<>();
        UniMatsContent.forEachRegistered((material, prefix) -> registered.add(UniMatsContent.id(material, prefix).toString()));

        for (Material material : Material.all()) {
            if (!material.hasOre()) {
                continue;
            }
            for (ResourceLocation block : resolve(sources, tags, resolved, TagPrefix.ORE.tagId(material))) {
                if (block.getNamespace().equals(UniMats.MOD_ID)) {
                    continue;
                }
                index.materials.put(block, material);
                TagPrefix prefix = VARIANT_PREFIXES.get(variants.detect(block));
                if (prefix == null) {
                    continue;
                }
                ResourceLocation target = UniMatsContent.id(material, prefix);
                if (registered.contains(target.toString())) {
                    index.replacements.put(block, target);
                }
            }
        }

        for (ModSource source : sources) {
            forEachFeature(source.root(), index::collectGenerated);
        }
        if (!index.generatedByMods.isEmpty()) {
            UniMats.LOGGER.info("Ore generation provided by other mods: {}",
                    index.generatedByMods.stream().map(Material::getName).collect(Collectors.joining(", ")));
        }
        return index;
    }

    private void collectGenerated(JsonElement element) {
        if (element instanceof JsonObject object) {
            JsonElement name = object.get("Name");
            if (name != null && name.isJsonPrimitive()) {
                ResourceLocation id = ResourceLocation.tryParse(name.getAsString());
                if (id != null && materials.containsKey(id)) {
                    generatedByMods.add(materials.get(id));
                }
            }
            object.entrySet().forEach(entry -> collectGenerated(entry.getValue()));
        } else if (element instanceof JsonArray array) {
            array.forEach(this::collectGenerated);
        }
    }

    private static void forEachFeature(Path root, Consumer<JsonElement> action) {
        Path data = root.resolve("data");
        if (!Files.isDirectory(data)) {
            return;
        }
        try (Stream<Path> namespaces = Files.list(data)) {
            for (Path namespace : namespaces.toList()) {
                Path features = namespace.resolve("worldgen/configured_feature");
                if (!Files.isDirectory(features)) {
                    continue;
                }
                try (Stream<Path> files = Files.walk(features)) {
                    files.filter(path -> path.toString().endsWith(".json")).forEach(path -> read(path).ifPresent(action));
                }
            }
        } catch (IOException e) {
            UniMats.LOGGER.error("Failed to scan ore features in {}", root, e);
        }
    }

    private static Set<ResourceLocation> resolve(List<ModSource> sources, Map<ResourceLocation, Set<String>> tags,
                                                 Map<ResourceLocation, Set<ResourceLocation>> resolved, ResourceLocation tag) {
        Set<ResourceLocation> cached = resolved.get(tag);
        if (cached != null) {
            return cached;
        }
        resolved.put(tag, Set.of());
        Set<ResourceLocation> result = new HashSet<>();
        for (String entry : entries(sources, tags, tag)) {
            boolean isTag = entry.startsWith("#");
            ResourceLocation location = ResourceLocation.tryParse(isTag ? entry.substring(1) : entry);
            if (location == null) {
                continue;
            }
            if (isTag) {
                result.addAll(resolve(sources, tags, resolved, location));
            } else {
                result.add(location);
            }
        }
        resolved.put(tag, result);
        return result;
    }

    private static Set<String> entries(List<ModSource> sources, Map<ResourceLocation, Set<String>> tags, ResourceLocation tag) {
        Set<String> cached = tags.get(tag);
        if (cached != null) {
            return cached;
        }
        Set<String> values = new LinkedHashSet<>();
        for (ModSource source : sources) {
            for (String directory : TAG_DIRECTORIES) {
                String path = "data/" + tag.getNamespace() + "/" + directory + "/" + tag.getPath() + ".json";
                read(source.root().resolve(path)).ifPresent(json -> {
                    if (json instanceof JsonObject object && object.get("values") instanceof JsonArray array) {
                        for (JsonElement value : array) {
                            String id = value instanceof JsonObject entry && entry.has("id") ? entry.get("id").getAsString()
                                    : value.isJsonPrimitive() ? value.getAsString() : null;
                            if (id != null) {
                                values.add(id);
                            }
                        }
                    }
                });
            }
        }
        tags.put(tag, values);
        return values;
    }

    private static Optional<JsonElement> read(Path path) {
        if (!Files.isRegularFile(path)) {
            return Optional.empty();
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return Optional.of(JsonParser.parseReader(reader));
        } catch (Exception e) {
            UniMats.LOGGER.debug("Failed to read {}", path, e);
            return Optional.empty();
        }
    }
}
