package io.github.twister716.unimats.detection;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.CommonTags;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.platform.ModSource;
import io.github.twister716.unimats.platform.Platform;

import java.nio.file.Files;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Finds which materials other mods provide by looking for their common tag files, e.g. data/c/tags/item/ingots/tin.json.
 * Only tag files inside mod jars are read, so tags added only by datapacks or KubeJS are not seen.
 */
public final class MaterialDetector {
    private static final Map<Material, Map<TagPrefix, Set<ModSource>>> DETECTED = new LinkedHashMap<>();
    private static final Set<String> IGNORED_MODS = Set.of(UniMats.MOD_ID, "minecraft", "neoforge", "forge");

    private MaterialDetector() {
    }

    public static void detect() {
        DETECTED.clear();
        List<ModSource> sources = Platform.INSTANCE.getModSources().stream()
                .filter(source -> !IGNORED_MODS.contains(source.modId()))
                .toList();

        for (Material material : Material.all()) {
            for (TagPrefix prefix : material.getPrefixes()) {
                String path = tagFilePath(material, prefix);
                Set<String> itemMods = new HashSet<>();
                if (prefix.getRequiredMods().isEmpty()) {
                    material.getExistingItem(prefix).ifPresent(item -> itemMods.add(item.getNamespace()));
                    material.getAliases(prefix).forEach(item -> itemMods.add(item.getNamespace()));
                }
                for (ModSource source : sources) {
                    if (itemMods.contains(source.modId()) || Files.exists(source.root().resolve(path))) {
                        DETECTED.computeIfAbsent(material, key -> new LinkedHashMap<>())
                                .computeIfAbsent(prefix, key -> new LinkedHashSet<>())
                                .add(source);
                    }
                }
            }
        }

        logResults();
    }

    public static boolean isDetected(Material material) {
        return DETECTED.containsKey(material);
    }

    public static boolean isDetected(Material material, TagPrefix prefix) {
        return DETECTED.getOrDefault(material, Map.of()).containsKey(prefix);
    }

    public static Set<ModSource> getSources(Material material) {
        Set<ModSource> sources = new LinkedHashSet<>();
        DETECTED.getOrDefault(material, Map.of()).values().forEach(sources::addAll);
        return Collections.unmodifiableSet(sources);
    }

    private static String tagFilePath(Material material, TagPrefix prefix) {
        return "data/" + CommonTags.NAMESPACE + "/" + CommonTags.ITEM_TAG_DIR + "/"
                + prefix.tagId(material).getPath() + ".json";
    }

    private static void logResults() {
        DETECTED.forEach((material, prefixes) -> prefixes.forEach((prefix, sources) ->
                UniMats.LOGGER.debug("Detected {} {} from {}", material.getName(), prefix.getId().getPath(),
                        sources.stream().map(ModSource::modId).collect(Collectors.joining(", ")))));
        UniMats.LOGGER.info("Universal Materials {}: detected {} of {} materials",
                Platform.INSTANCE.getModVersion(UniMats.MOD_ID).orElse("unknown"), DETECTED.size(), Material.all().size());
        UniMats.LOGGER.debug("Detected materials: {}",
                DETECTED.keySet().stream().map(Material::getName).collect(Collectors.joining(", ")));
    }
}
