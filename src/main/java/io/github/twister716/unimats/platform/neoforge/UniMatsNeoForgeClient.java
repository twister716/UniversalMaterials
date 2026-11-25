package io.github.twister716.unimats.platform.neoforge;

//? if neoforge {
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.client.MaterialTooltip;
import io.github.twister716.unimats.client.resource.GeneratedAssets;
import io.github.twister716.unimats.resource.GeneratedPack;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@Mod(value = UniMats.MOD_ID, dist = Dist.CLIENT)
public final class UniMatsNeoForgeClient {
    public UniMatsNeoForgeClient(IEventBus modEventBus) {
        modEventBus.addListener(UniMatsNeoForgeClient::onAddPackFinders);
        NeoForge.EVENT_BUS.addListener(UniMatsNeoForgeClient::onItemTooltip);
    }

    private static void onItemTooltip(ItemTooltipEvent event) {
        MaterialTooltip.getExistingMaterial(event.getItemStack().getItem())
                .ifPresent(material -> MaterialTooltip.insertBeforeAdvanced(material, event.getItemStack(), event.getToolTip()));
    }

    private static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }
        event.addRepositorySource(consumer -> {
            Pack pack = GeneratedPack.create(PackType.CLIENT_RESOURCES, GeneratedAssets::generate);
            if (pack != null) {
                consumer.accept(pack);
            }
        });
    }
}
//?}
