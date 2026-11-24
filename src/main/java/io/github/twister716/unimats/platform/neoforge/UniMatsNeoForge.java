package io.github.twister716.unimats.platform.neoforge;

//? if neoforge {
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.content.UniMatsContent;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(UniMats.MOD_ID)
public final class UniMatsNeoForge {
    public UniMatsNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        UniMats.init();
        modEventBus.addListener(UniMatsNeoForge::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> UniMatsContent.registerBlocks(helper::register));
        event.register(Registries.ITEM, helper -> UniMatsContent.registerItems(helper::register));
        event.register(Registries.CREATIVE_MODE_TAB, helper -> UniMatsContent.registerCreativeTabs(helper::register));
    }
}
//?}
