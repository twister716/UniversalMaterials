package io.github.twister716.unimats.compat.jei;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.config.UniMatsConfig;
import io.github.twister716.unimats.content.SectionMarkers;
import io.github.twister716.unimats.unification.UnificationMap;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;
import java.util.List;

@JeiPlugin
public final class UniMatsJeiPlugin implements IModPlugin {
    private static final ResourceLocation ID = UniMats.id("jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(SectionMarkers.getItem(), new ISubtypeInterpreter<>() {
            @Override
            public Object getSubtypeData(ItemStack stack, UidContext context) {
                return SectionMarkers.getSubtypeKey(stack);
            }

            @Override
            public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
                return SectionMarkers.getSubtypeKey(stack);
            }
        });
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        if (!UniMatsConfig.get().getUnification().hideInRecipeViewers()) {
            return;
        }

        UnificationMap map = UnificationMap.create(UniMatsJeiPlugin::getTagContents);
        List<ItemStack> hidden = map.getUnifiedItems().stream().map(ItemStack::new).toList();
        if (!hidden.isEmpty()) {
            runtime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, hidden);
            UniMats.LOGGER.debug("JEI: hid {} unified items", hidden.size());
        }
    }

    private static Collection<Item> getTagContents(ResourceLocation id) {
        return BuiltInRegistries.ITEM.getTag(TagKey.create(Registries.ITEM, id))
                .map(set -> set.stream().map(Holder::value).toList())
                .orElse(List.of());
    }
}
