package io.github.twister716.unimats.platform;

import net.minecraft.world.item.CreativeModeTab;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public interface Platform {
    Platform INSTANCE =
            //? if neoforge {
            new io.github.twister716.unimats.platform.neoforge.NeoForgePlatform();
            //?}

    Path getConfigDir();

    boolean isModLoaded(String modId);

    List<ModSource> getModSources();

    Optional<String> getModDisplayName(String modId);

    Optional<String> getModVersion(String modId);

    CreativeModeTab.Builder creativeTabBuilder();
}
