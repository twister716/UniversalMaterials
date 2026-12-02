package io.github.twister716.unimats.platform.neoforge;

//? if neoforge {
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.content.UniMatsContent;
import io.github.twister716.unimats.client.MaterialTooltip;
import io.github.twister716.unimats.client.resource.GeneratedAssets;
import io.github.twister716.unimats.client.resource.RestyledTextures;
import io.github.twister716.unimats.resource.GeneratedPack;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@Mod(value = UniMats.MOD_ID, dist = Dist.CLIENT)
public final class UniMatsNeoForgeClient {
    private static final ResourceLocation SHIFT = UniMats.id("shift");

    public UniMatsNeoForgeClient(IEventBus modEventBus) {
        modEventBus.addListener(UniMatsNeoForgeClient::onAddPackFinders);
        modEventBus.addListener(UniMatsNeoForgeClient::onClientSetup);
        NeoForge.EVENT_BUS.addListener(UniMatsNeoForgeClient::onItemTooltip);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> UniMatsContent.forEachRegistered((material, prefix) -> {
            if (prefix == TagPrefix.SINGULARITY) {
                UniMatsContent.getItem(material, prefix).ifPresent(item -> ItemProperties.register(item, SHIFT,
                        (stack, level, entity, seed) -> Screen.hasShiftDown() ? 1.0F : 0.0F));
            }
        }));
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
            Pack overrides = GeneratedPack.create(PackType.CLIENT_RESOURCES, RestyledTextures::generate, "_restyled", Pack.Position.TOP);
            if (overrides != null) {
                consumer.accept(overrides);
            }
        });
    }
}
//?}
