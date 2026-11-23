package io.github.twister716.unimats.platform.neoforge;

//? if neoforge {
import io.github.twister716.unimats.UniMats;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(UniMats.MOD_ID)
public final class UniMatsNeoForge {
    public UniMatsNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        UniMats.init();
    }
}
//?}
