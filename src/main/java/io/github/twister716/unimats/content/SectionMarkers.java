package io.github.twister716.unimats.content;

import io.github.twister716.unimats.api.material.MaterialGroup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.Optional;

public final class SectionMarkers {
    private static final String TYPE_KEY = "unimats_section";
    private static final String GROUP_KEY = "group";
    private static final String INDEX_KEY = "index";

    private static Item marker;

    private SectionMarkers() {
    }

    public static Item createItem() {
        marker = new Item(new Item.Properties());
        return marker;
    }

    public static Item getItem() {
        return marker;
    }

    public static String getSubtypeKey(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().toString();
    }

    public static ItemStack create(Type type, MaterialGroup group, int index) {
        CompoundTag tag = new CompoundTag();
        tag.putString(TYPE_KEY, type.name());
        tag.putString(GROUP_KEY, group.getId().toString());
        tag.putInt(INDEX_KEY, index);

        ItemStack stack = new ItemStack(marker);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    public static boolean isMarker(ItemStack stack) {
        return marker != null && stack.is(marker);
    }

    public static Type getType(ItemStack stack) {
        if (!isMarker(stack)) {
            return Type.NONE;
        }
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        try {
            return Type.valueOf(tag.getString(TYPE_KEY));
        } catch (IllegalArgumentException e) {
            return Type.NONE;
        }
    }

    public static Optional<MaterialGroup> getGroup(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        ResourceLocation id = ResourceLocation.tryParse(tag.getString(GROUP_KEY));
        return id == null ? Optional.empty() : MaterialGroup.get(id);
    }

    public enum Type {
        NONE,
        HEADER,
        HEADER_FILL,
        PADDING
    }
}
