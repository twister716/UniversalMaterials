package io.github.twister716.unimats.unification;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.tag.CommonTags;
import io.github.twister716.unimats.config.UniMatsConfig;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class OreVariants {
    public static final String STONE = "stone";
    public static final String DEEPSLATE = "deepslate";
    public static final String NETHERRACK = "netherrack";
    public static final String END_STONE = "end_stone";

    private static final List<String> GROUND_TAGGED = List.of(DEEPSLATE, NETHERRACK, STONE);
    private static final Set<String> GROUNDS = Set.of(STONE, DEEPSLATE, NETHERRACK, END_STONE);
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

    private final Map<String, Set<ResourceLocation>> grounds = new HashMap<>();

    private OreVariants(Function<ResourceLocation, Set<ResourceLocation>> tagContents) {
        for (String ground : GROUND_TAGGED) {
            grounds.put(ground, tagContents.apply(groundTag(ground)));
        }
    }

    public static OreVariants create(Function<ResourceLocation, Set<ResourceLocation>> tagContents) {
        return new OreVariants(tagContents);
    }

    public static ResourceLocation groundTag(String ground) {
        return UniMats.id(CommonTags.NAMESPACE, "ores_in_ground/" + ground);
    }

    public String detect(ResourceLocation ore) {
        String override = UniMatsConfig.get().getUnification().getOreVariantOverrides().get(ore.toString());
        if (override != null) {
            if (GROUNDS.contains(override)) {
                return override;
            }
            if (WARNED.add(ore.toString())) {
                UniMats.LOGGER.warn("Ignoring oreVariantOverrides entry \"{}\": \"{}\", expected one of {}", ore, override, GROUNDS);
            }
        }
        for (String ground : GROUND_TAGGED) {
            if (grounds.get(ground).contains(ore)) {
                return ground;
            }
        }
        return byName(ore.getPath());
    }

    public boolean matches(ResourceLocation ore, String variant) {
        return detect(ore).equals(variant);
    }

    private static String byName(String path) {
        if (path.contains("deepslate")) {
            return DEEPSLATE;
        }
        if (path.contains("nether")) {
            return NETHERRACK;
        }
        if (path.contains("end_stone") || path.contains("endstone") || path.startsWith("end_") || path.contains("_end_")) {
            return END_STONE;
        }
        return STONE;
    }
}
