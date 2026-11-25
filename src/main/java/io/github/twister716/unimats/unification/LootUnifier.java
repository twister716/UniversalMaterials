package io.github.twister716.unimats.unification;

import io.github.twister716.unimats.config.UniMatsConfig;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class LootUnifier {
    private LootUnifier() {
    }

    public static void unify(List<ItemStack> stacks) {
        if (!UniMatsConfig.get().getUnification().loot()) {
            return;
        }
        UnificationMap map = UnificationMap.get();
        if (map.size() == 0) {
            return;
        }
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);
            int index = i;
            map.getTarget(stack.getItem()).ifPresent(target -> stacks.set(index, stack.transmuteCopy(target, stack.getCount())));
        }
    }
}
