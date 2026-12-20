package io.github.twister716.unimats.compat.mekanism;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.content.UniMatsContent;
import io.github.twister716.unimats.platform.ModSource;
import io.github.twister716.unimats.platform.Platform;
import net.minecraft.resources.ResourceLocation;

import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class MekanismCompat {
    public static final String MOD_ID = "mekanism";
    private static final Map<Material, Boolean> NATIVE = new ConcurrentHashMap<>();

    private MekanismCompat() {
    }

    public static boolean isLoaded() {
        return Platform.INSTANCE.isModLoaded(MOD_ID);
    }

    public static boolean isNative(Material material) {
        return NATIVE.computeIfAbsent(material, MekanismCompat::hasProcessing);
    }

    private static boolean hasProcessing(Material material) {
        return Platform.INSTANCE.getModSources().stream()
                .filter(source -> source.modId().equals(MOD_ID))
                .map(ModSource::root)
                .findFirst()
                .map(root -> Files.isDirectory(root.resolve("data/mekanism/recipe/processing/" + material.getName())))
                .orElse(false);
    }

    /**
     * Materials that get their own slurries and processing recipes from Universal Materials.
     */
    public static List<Material> getProcessedMaterials() {
        return Material.all().stream()
                .filter(Material::hasOre)
                .filter(material -> material.hasPrefix(TagPrefix.CLUMP))
                .filter(material -> UniMatsContent.shouldRegister(material, TagPrefix.CLUMP))
                .filter(material -> !isNative(material))
                .toList();
    }

    public static List<Material> getInfusedMaterials() {
        return Material.all().stream()
                .filter(material -> material.getInfusion().isPresent())
                .filter(material -> UniMatsContent.shouldRegister(material, TagPrefix.ENRICHED))
                .toList();
    }

    public static ResourceLocation infuseType(Material material) {
        return UniMats.id(material.getName());
    }

    public static ResourceLocation dirtySlurry(Material material) {
        return UniMats.id("dirty_" + material.getName());
    }

    public static ResourceLocation cleanSlurry(Material material) {
        return UniMats.id("clean_" + material.getName());
    }
}
