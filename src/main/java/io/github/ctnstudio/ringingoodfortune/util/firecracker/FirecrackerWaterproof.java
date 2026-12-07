package io.github.ctnstudio.ringingoodfortune.util.firecracker;

import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public final class FirecrackerWaterproof {
    public static final BooleanProperty COATED = BooleanProperty.create("honeycomb_waterproof");
    public static final String COATED_TOOLTIP = "tooltip.ring_in_good_fortune.firecracker.honeycomb_waterproof";
    public static final String FLOATING_TOOLTIP = "tooltip.ring_in_good_fortune.firecracker.floating";
    public static final String COATING_HINT = "tooltip.ring_in_good_fortune.firecracker.coating_hint";

    private FirecrackerWaterproof() {}

    public static boolean isFloating(ItemStack stack) {
        return stack.is(ModItems.WATER_FIRECRACKER.get());
    }

    public static boolean isWaterproof(ItemStack stack) {
        return hasCoating(stack);
    }

    public static boolean canCoat(ItemStack stack) {
        return stack.is(ModItems.FIRECRACKER.get()) || isFloating(stack) || stack.is(ModItems.MATCH_CRACKER.get())
                || stack.is(ModItems.SPARKLER.get())
                || stack.is(ModItems.FESTIVAL_FIREWORK.get()) || stack.is(ModItems.BIG_FIREWORK.get())
                || stack.is(ModItems.TWO_STAGE_FIRECRACKER.get());
    }

    public static boolean hasCoating(ItemStack stack) {
        return Boolean.TRUE.equals(stack.get(ModDataComponents.HONEYCOMB_WATERPROOF.get()));
    }

    public static ItemStack applyCoating(ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack coated = stack.copyWithCount(1);
        coated.set(ModDataComponents.HONEYCOMB_WATERPROOF.get(), true);
        return coated;
    }
}
