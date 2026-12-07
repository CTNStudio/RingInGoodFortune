package io.github.ctnstudio.ringingoodfortune.common.item.firecracker;

import io.github.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import io.github.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SparklerItem extends Item {
    public static final int BURN_DURATION = 300;

    public SparklerItem(Item.Properties properties) {
        super(properties);
    }

    public static boolean isLit(ItemStack stack) {
        return stack.getItem() instanceof SparklerItem && stack.has(ModDataComponents.FUSE.get());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.has(ModDataComponents.FUSE.get())) {
            return InteractionResultHolder.pass(stack);
        }

        InteractionHand ignitionHand = FuseIgnitionUtil.findIgnitionHand(player, hand);
        if (ignitionHand == null) {
            return InteractionResultHolder.pass(stack);
        }

        if (level instanceof ServerLevel server) {
            ItemStack igniter = player.getItemInHand(ignitionHand);
            if (!FuseIgnitionUtil.igniteInHand(server, player, hand, stack, BURN_DURATION)) {
                return InteractionResultHolder.fail(player.getItemInHand(hand));
            }

            FuseIgnitionUtil.consumeIgniter(player, ignitionHand, igniter);
            if (player instanceof ServerPlayer serverPlayer) {
                ModCriteriaTriggers.SPARKLER_NIGHT.get().trigger(serverPlayer);
            }
        }

        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
