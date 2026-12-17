package io.github.twister716.unimats.compat.mekanism;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.function.BiConsumer;

public final class MekanismChemicals {
    private MekanismChemicals() {
    }

    public static void register(BiConsumer<ResourceLocation, Chemical> registry) {
        int count = 0;
        for (Material material : MekanismCompat.getProcessedMaterials()) {
            registry.accept(MekanismCompat.dirtySlurry(material),
                    new Slurry(ChemicalBuilder.dirtySlurry().tint(material.getColor()), material, "dirty"));
            registry.accept(MekanismCompat.cleanSlurry(material),
                    new Slurry(ChemicalBuilder.cleanSlurry().tint(material.getColor()), material, "clean"));
            count += 2;
        }
        for (Material material : MekanismCompat.getInfusedMaterials()) {
            material.getInfusion().ifPresent(infusion -> registry.accept(MekanismCompat.infuseType(material),
                    new Chemical(ChemicalBuilder.infuseType().tint(infusion.color()))));
            count++;
        }
        UniMats.LOGGER.debug("Mekanism: registered {} chemicals", count);
    }

    private static final class Slurry extends Chemical {
        private final Material material;
        private final String type;

        private Slurry(ChemicalBuilder builder, Material material, String type) {
            super(builder);
            this.material = material;
            this.type = type;
        }

        @Override
        public Component getTextComponent() {
            return Component.translatable("slurry." + UniMats.MOD_ID + "." + type, Component.translatable(material.getTranslationKey()));
        }
    }
}
