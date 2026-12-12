package io.github.ctnstudio.ringingoodfortune.common.item.firecracker;

import io.github.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class SparklerItem extends Item {
	public static final int BURN_DURATION = 300;

	public SparklerItem(Item.Properties properties) {
		super(properties);
	}

	public static boolean isLit(ItemStack stack) {
		return stack.getItem() instanceof SparklerItem && stack.has(ModDataComponents.FUSE.get());
	}

	@Override
	public @NotNull InteractionResult use(
			@NotNull Level level,
			Player player,
			@NotNull InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.has(ModDataComponents.FUSE.get())) {
			return InteractionResult.PASS;
		}

		InteractionHand ignitionHand = FuseIgnitionUtil.findIgnitionHand(player, hand);
		if (ignitionHand == null) {
			return InteractionResult.PASS;
		}

		if (level instanceof ServerLevel server) {
			ItemStack igniter = player.getItemInHand(ignitionHand);
			if (FuseIgnitionUtil.igniteInHand(server, player, hand, stack, BURN_DURATION)) {
				return InteractionResult.FAIL;
			}

			FuseIgnitionUtil.consumeIgniter(player, ignitionHand, igniter);
			if (player instanceof ServerPlayer serverPlayer) {
				ModCriteriaTriggers.SPARKLER_NIGHT.get().trigger(serverPlayer);
			}
		}

		return InteractionResult.SUCCESS;
	}
}
