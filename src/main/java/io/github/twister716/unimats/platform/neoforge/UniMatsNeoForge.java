package io.github.twister716.unimats.platform.neoforge;

//? if neoforge {
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.compat.avaritia.AvaritiaSingularities;
import io.github.twister716.unimats.compat.mekanism.MekanismCompat;
import io.github.twister716.unimats.content.UniMatsContent;
import io.github.twister716.unimats.resource.GeneratedData;
import io.github.twister716.unimats.resource.GeneratedPack;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(UniMats.MOD_ID)
public final class UniMatsNeoForge {
    public UniMatsNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        UniMats.init();
        modEventBus.addListener(UniMatsNeoForge::onRegister);
        modEventBus.addListener(UniMatsNeoForge::onAddPackFinders);
        modEventBus.addListener(UniMatsNeoForge::onBuildCreativeTab);
    }

    private static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().location().equals(AvaritiaSingularities.SINGULARITY_TAB)) {
            UniMatsContent.getSingularityItems().forEach(event::accept);
        }
    }

    private static void onRegister(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> UniMatsContent.registerBlocks(helper::register));
        event.register(Registries.ITEM, helper -> UniMatsContent.registerItems(helper::register));
        event.register(Registries.CREATIVE_MODE_TAB, helper -> UniMatsContent.registerCreativeTabs(helper::register));
        if (MekanismCompat.isLoaded()) {
            MekanismRegistration.register(event);
        }
    }

    private static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) {
            return;
        }
        event.addRepositorySource(consumer -> {
            Pack pack = GeneratedPack.create(PackType.SERVER_DATA, GeneratedData::generate);
            if (pack != null) {
                consumer.accept(pack);
            }

        });
    }
}
//?}
