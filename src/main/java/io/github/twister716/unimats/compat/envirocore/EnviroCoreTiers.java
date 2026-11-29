package io.github.twister716.unimats.compat.envirocore;

import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.material.Materials;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;

import java.util.List;
import java.util.Map;

public final class EnviroCoreTiers {
    private static final TextColor COLOR = TextColor.fromRgb(0xC0C0C0);
    private static final Map<Material, Integer> TIERS = Map.of(
            Materials.LITHERITE, 1,
            Materials.ERODIUM, 2,
            Materials.KYRONITE, 3,
            Materials.PLADIUM, 4,
            Materials.IONITE, 5,
            Materials.AETHIUM, 6,
            Materials.NANORITE, 7,
            Materials.XEROTHIUM, 8
    );

    private EnviroCoreTiers() {
    }

    public static void append(Material material, List<Component> lines) {
        Integer tier = TIERS.get(material);
        if (tier != null) {
            lines.add(Component.translatable("label.envirocore.tier").append(": " + tier).withStyle(style -> style.withColor(COLOR)));
        }
    }
}
