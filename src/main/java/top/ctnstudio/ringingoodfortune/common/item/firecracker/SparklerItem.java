package top.ctnstudio.ringingoodfortune.common.item.firecracker;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import top.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import top.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;

public class SparklerItem extends Item {
	public static final int BURN_DURATION = 300;

	public SparklerItem(Item.Properties properties) {
		super(properties);
	}

	public static boolean isLit(ItemStack stack) {
		return stack.getItem() instanceof SparklerItem && stack.has(ModDataComponents.FUSE.get());
	}

	@Override
	public @NotNull InteractionResultHolder<ItemStack> use(
			@NotNull Level level,
			Player player,
			@NotNull InteractionHand hand) {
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
			if (FuseIgnitionUtil.igniteInHand(server, player, hand, stack, BURN_DURATION)) {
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
