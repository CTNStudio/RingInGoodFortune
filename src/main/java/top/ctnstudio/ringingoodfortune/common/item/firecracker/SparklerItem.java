package top.ctnstudio.ringingoodfortune.common.item.firecracker;

import top.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.registry.RGFCriteriaTriggers;
import top.ctnstudio.ringingoodfortune.registry.RGFDataComponents;
import top.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;

public class SparklerItem extends Item {
	public static final int BURN_DURATION = 300;

	public SparklerItem(Item.Properties properties) {
		super(properties);
	}

	public static boolean isLit(ItemStack stack) {
		return stack.getItem() instanceof SparklerItem && stack.has(RGFDataComponents.FUSE.get());
	}

	public static int remaining(ItemStack stack, long now) {
		FuseState active = stack.get(RGFDataComponents.FUSE.get());
		if (active != null) return active.remaining(now);
		Integer saved = stack.get(RGFDataComponents.SPARKLER_REMAINING.get());
		return saved == null ? BURN_DURATION : Math.min(BURN_DURATION, Math.max(1, saved));
	}

	public static void extinguish(ItemStack stack, long now) {
		if (isLit(stack)) {
			int ticks = remaining(stack, now);
			if (ticks == 0) return;
			stack.set(RGFDataComponents.SPARKLER_REMAINING.get(), ticks);
		}
		stack.remove(RGFDataComponents.FUSE.get());
	}

	public static FuseState resume(ItemStack stack, ServerLevel level, Player player) {
		long now = FuseState.now(level);
		int ticks = remaining(stack, now);
		stack.remove(RGFDataComponents.SPARKLER_REMAINING.get());
		return FuseState.igniteAt(now, player.getUUID(), BURN_DURATION).withRemaining(now, ticks);
	}

	public static boolean light(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(stack.getItem() instanceof SparklerItem) || isLit(stack)) return false;
		if (level instanceof ServerLevel server) {
			if (FuseIgnitionUtil.igniteInHand(server, player, hand, stack, BURN_DURATION)) return false;
			if (player instanceof ServerPlayer serverPlayer) {
				RGFCriteriaTriggers.SPARKLER_NIGHT.get().trigger(serverPlayer);
			}
		}
		return true;
	}

	@Override
	public @NotNull InteractionResultHolder<ItemStack> use(
			@NotNull Level level,
			Player player,
			@NotNull InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.has(RGFDataComponents.FUSE.get())) {
			return InteractionResultHolder.pass(stack);
		}

		InteractionHand ignitionHand = FuseIgnitionUtil.findIgnitionHand(player, hand);
		if (ignitionHand == null) {
			return InteractionResultHolder.pass(stack);
		}

		if (!light(level, player, hand)) {
			return InteractionResultHolder.fail(player.getItemInHand(hand));
		}
		if (level instanceof ServerLevel) {
			FuseIgnitionUtil.consumeIgniter(player, ignitionHand, player.getItemInHand(ignitionHand));
		}

		return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
	}
}
