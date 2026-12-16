package top.ctnstudio.yearecho.common.item.firecracker;

import top.ctnstudio.yearecho.common.gameplay.festival.FestivalProgress;
import top.ctnstudio.yearecho.common.gameplay.firecracker.fuse.FuseState;
import top.ctnstudio.yearecho.registry.ModCriteriaTriggers;
import top.ctnstudio.yearecho.registry.ModDataComponents;
import top.ctnstudio.yearecho.util.firecracker.FuseIgnitionUtil;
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

	public static int remaining(ItemStack stack, long now) {
		FuseState active = stack.get(ModDataComponents.FUSE.get());
		if (active != null) return active.remaining(now);
		Integer saved = stack.get(ModDataComponents.SPARKLER_REMAINING.get());
		return saved == null ? BURN_DURATION : Math.min(BURN_DURATION, Math.max(1, saved));
	}

	public static void extinguish(ItemStack stack, long now) {
		if (isLit(stack)) {
			int ticks = remaining(stack, now);
			if (ticks == 0) return;
			stack.set(ModDataComponents.SPARKLER_REMAINING.get(), ticks);
		}
		stack.remove(ModDataComponents.FUSE.get());
	}

	public static FuseState resume(ItemStack stack, ServerLevel level, Player player) {
		long now = FuseState.now(level);
		int ticks = remaining(stack, now);
		stack.remove(ModDataComponents.SPARKLER_REMAINING.get());
		return FuseState.igniteAt(now, player.getUUID(), BURN_DURATION).withRemaining(now, ticks);
	}

	public static boolean light(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(stack.getItem() instanceof SparklerItem) || isLit(stack)) return false;
		if (level instanceof ServerLevel server) {
			boolean relit = stack.has(ModDataComponents.SPARKLER_REMAINING.get());
			if (FuseIgnitionUtil.igniteInHand(server, player, hand, stack, BURN_DURATION)) return false;
			if (player instanceof ServerPlayer serverPlayer) {
				ModCriteriaTriggers.SPARKLER_NIGHT.get().trigger(serverPlayer);
				FestivalProgress.checkGreenNewYear(serverPlayer);
				if (relit) FestivalProgress.trigger(serverPlayer, "sparkler_relight");
			}
		}
		return true;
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

		if (!light(level, player, hand)) {
			return InteractionResult.FAIL;
		}
		if (level instanceof ServerLevel) {
			FuseIgnitionUtil.consumeIgniter(player, ignitionHand, player.getItemInHand(ignitionHand));
		}

		return InteractionResult.SUCCESS;
	}
}
