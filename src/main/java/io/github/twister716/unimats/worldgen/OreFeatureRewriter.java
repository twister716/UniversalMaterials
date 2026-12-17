package io.github.twister716.unimats.worldgen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.config.UniMatsWorldgenConfig;
import net.minecraft.resources.ResourceLocation;

public final class OreFeatureRewriter {
    private static int replaced;
    private static int removed;
    private static int nodes;

    private OreFeatureRewriter() {
    }

    public static JsonElement rewrite(ResourceLocation feature, JsonElement json) {
        if (feature.getNamespace().equals(UniMats.MOD_ID)) {
            return json;
        }
        int before = replaced + removed + nodes;
        if (UniMatsWorldgenConfig.get().getMode() != UniMatsWorldgenConfig.OreGenerationMode.KEEP && ResourceNodes.rewriteConfigured(json)) {
            nodes++;
        }
        switch (UniMatsWorldgenConfig.get().getMode()) {
            case INHERIT -> replace(json);
            case UNIMATS -> remove(json);
            case KEEP -> {
            }
        }
        if (replaced + removed + nodes != before) {
            UniMats.LOGGER.debug("Rewrote ore feature {}", feature);
        }
        return json;
    }

    public static JsonElement rewritePlaced(ResourceLocation feature, JsonElement json) {
        ResourceNodes.rewritePlaced(feature, json);
        return json;
    }

    public static void logResults() {
        if (replaced > 0 || removed > 0 || nodes > 0) {
            UniMats.LOGGER.debug("Replaced {} and removed {} ore targets in other mods' features, rewrote {} resource node features",
                    replaced, removed, nodes);
        }
        replaced = 0;
        removed = 0;
        nodes = 0;
    }

    private static void replace(JsonElement element) {
        if (element instanceof JsonObject object) {
            if (object.get("Name") instanceof JsonPrimitive name && name.isString()) {
                ResourceLocation id = ResourceLocation.tryParse(name.getAsString());
                if (id != null) {
                    OreGenerationIndex.get().getReplacement(id).ifPresent(target -> {
                        object.addProperty("Name", target.toString());
                        replaced++;
                    });
                }
            }
            object.entrySet().forEach(entry -> replace(entry.getValue()));
        } else if (element instanceof JsonArray array) {
            array.forEach(OreFeatureRewriter::replace);
        }
    }

    private static void remove(JsonElement element) {
        if (element instanceof JsonObject object) {
            object.entrySet().forEach(entry -> remove(entry.getValue()));
        } else if (element instanceof JsonArray array) {
            for (int i = array.size() - 1; i >= 0; i--) {
                if (isOtherModTarget(array.get(i))) {
                    array.remove(i);
                    removed++;
                } else {
                    remove(array.get(i));
                }
            }
        }
    }

    private static boolean isOtherModTarget(JsonElement element) {
        if (!(element instanceof JsonObject object) || !(object.get("state") instanceof JsonObject state)) {
            return false;
        }
        if (!(state.get("Name") instanceof JsonPrimitive name) || !name.isString()) {
            return false;
        }
        ResourceLocation id = ResourceLocation.tryParse(name.getAsString());
        return id != null && OreGenerationIndex.get().isOtherModOre(id);
    }
}
