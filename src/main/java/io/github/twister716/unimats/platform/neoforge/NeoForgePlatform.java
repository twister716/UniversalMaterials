package io.github.twister716.unimats.platform.neoforge;

//? if neoforge {
import io.github.twister716.unimats.platform.ModSource;
import io.github.twister716.unimats.platform.Platform;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforgespi.language.IModInfo;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class NeoForgePlatform implements Platform {
    private final Map<String, Boolean> loadedMods = new ConcurrentHashMap<>();

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return loadedMods.computeIfAbsent(modId, id -> FMLLoader.getLoadingModList().getModFileById(id) != null);
    }

    @Override
    public Optional<String> getModVersion(String modId) {
        return Optional.ofNullable(FMLLoader.getLoadingModList().getModFileById(modId))
                .flatMap(file -> file.getMods().stream().filter(mod -> mod.getModId().equals(modId)).findFirst())
                .map(mod -> mod.getVersion().toString());
    }

    @Override
    public List<ModSource> getModSources() {
        List<ModSource> sources = new ArrayList<>();
        for (IModInfo mod : ModList.get().getMods()) {
            Path root = mod.getOwningFile().getFile().getSecureJar().getRootPath();
            sources.add(new ModSource(mod.getModId(), mod.getDisplayName(), root));
        }
        return sources;
    }

    @Override
    public Optional<String> getModDisplayName(String modId) {
        return ModList.get().getModContainerById(modId).map(container -> container.getModInfo().getDisplayName());
    }

    @Override
    public CreativeModeTab.Builder creativeTabBuilder() {
        return CreativeModeTab.builder();
    }
}
//?}
