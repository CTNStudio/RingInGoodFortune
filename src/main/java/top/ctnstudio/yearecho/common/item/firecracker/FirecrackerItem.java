package top.ctnstudio.yearecho.common.item.firecracker;

import top.ctnstudio.yearecho.server.firecracker.PyroProgress;
import top.ctnstudio.yearecho.util.firecracker.FirecrackerAdhesion;
import net.minecraft.network.chat.Component;
import top.ctnstudio.yearecho.registry.YearEchoSounds;
import top.ctnstudio.yearecho.common.decoration.IncenseItem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.yearecho.common.entity.projectile.firecracker.ThrownFirecracker;
import top.ctnstudio.yearecho.common.gameplay.firecracker.fuse.FuseState;
import top.ctnstudio.yearecho.registry.YearEchoDataComponents;
import top.ctnstudio.yearecho.registry.YearEchoEntityTypes;
import top.ctnstudio.yearecho.registry.YearEchoItems;
import top.ctnstudio.yearecho.server.firecracker.FirecrackerScheduler;
import top.ctnstudio.yearecho.util.firecracker.FirecrackerTrajectoryUtil;
import top.ctnstudio.yearecho.util.firecracker.FuseIgnitionUtil;

@SuppressWarnings("deprecation")
public class FirecrackerItem extends FirecrackerPropItem {
	public static final int FULL_CHARGE_TICKS = 20;
	private static final int USE_TICKS = 72000;

	public FirecrackerItem(Block block, Item.Properties properties) {
		super(block, properties);
	}

	@Override
	public @NotNull Component getName(@NotNull ItemStack stack) {
		return FirecrackerAdhesion.isSticky(stack) ? Component.translatable(FirecrackerAdhesion.NAME) : super.getName(stack);
	}

	public static boolean isMatchCracker(ItemStack stack) {
		return stack.is(YearEchoItems.FIRECRACKER_MATCH.get());
	}

	public static boolean igniteStack(ItemStack stack, Player player) {
		if (!(stack.getItem() instanceof FirecrackerItem) || stack.has(YearEchoDataComponents.FUSE.get())) return false;
		int duration = isMatchCracker(stack) ? FuseState.MATCH_CRACKER_DURATION : FuseState.STANDARD_DURATION;
		if (player.level() instanceof ServerLevel server) {
			stack.set(YearEchoDataComponents.FUSE.get(), FuseState.ignite(server, player.getUUID(), duration));
			YearEchoSounds.ignite(server, player);
			PyroProgress.lit(server, player.getUUID());
		} else if (player.getAbilities().instabuild) {
			stack.set(YearEchoDataComponents.FUSE.get(), FuseState.igniteAt(player.level().getGameTime(), player.getUUID(), duration));
			player.playSound(YearEchoSounds.IGNITE.get(), 0.85F, 1.0F);
		}
		return true;
	}

	private static boolean igniteStackInGui(ItemStack stack, ItemStack source, Slot slot, Player player) {
		if (!FuseIgnitionUtil.canIgnite(stack, source) || !igniteStack(stack, player)) return false;
		if (player.level() instanceof ServerLevel server) {
			if (slot.getItem() == stack && (slot.container instanceof BlockEntity || slot.container instanceof CompoundContainer)) {
				PyroProgress.containerRoute(server, stack);
			}
			if (IncenseItem.isLit(source)) IncenseItem.litCracker(player);
		consumeGuiIgniter(player, source);
			notifyGuiContainer(server, slot.container, player);
			player.containerMenu.broadcastChanges();
		}
		slot.setChanged();
		return true;
	}

	private static void notifyGuiContainer(ServerLevel server, Container container, Player player) {
		if (container instanceof BlockEntity blockEntity) {
			FirecrackerScheduler.containerChanged(server, blockEntity.getBlockPos(), blockEntity);
			return;
		}
		if (container instanceof CompoundContainer compound) {
			BlockPos origin = player.blockPosition();
			for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-6, -6, -6), origin.offset(6, 6, 6))) {
				if (!server.hasChunkAt(pos)) {
					continue;
				}
				BlockEntity blockEntity = server.getBlockEntity(pos);
				if (blockEntity instanceof Container candidate && compound.contains(candidate)) {
					FirecrackerScheduler.containerChanged(server, blockEntity.getBlockPos(), blockEntity);
				}
			}
		}
	}

	private static void consumeGuiIgniter(Player player, ItemStack igniter) {
		if (player.getAbilities().instabuild) {
			return;
		}
		if (igniter.is(Items.FIRE_CHARGE)) {
			igniter.shrink(1);
		} else if (!IncenseItem.isLit(igniter) && igniter.isDamageableItem()) {
			int nextDamage = igniter.getDamageValue() + 1;
			if (nextDamage >= igniter.getMaxDamage()) {
				igniter.shrink(1);
			} else {
				igniter.setDamageValue(nextDamage);
			}
		}
	}

	public static float throwSpeed(int chargeTicks) {
		return FirecrackerTrajectoryUtil.throwSpeed(chargeTicks);
	}

	@Override
	public boolean overrideOtherStackedOnMe(
			@NotNull ItemStack stack,
			@NotNull ItemStack other,
			@NotNull Slot slot,
			@NotNull ClickAction action,
			@NotNull Player player,
			@NotNull SlotAccess access) {
		if (action != ClickAction.SECONDARY || stack.isEmpty()) {
			return false;
		}
		return igniteStackInGui(stack, other, slot, player);
	}

	@Override
	public boolean overrideStackedOnOther(
			@NotNull ItemStack stack,
			Slot slot,
			@NotNull ClickAction action,
			@NotNull Player player) {
		ItemStack target = slot.getItem();
		if (action != ClickAction.SECONDARY || stack.isEmpty()) {
			return false;
		}
		return igniteStackInGui(stack, target, slot, player);
	}

	@Override
	public @NotNull InteractionResultHolder<ItemStack> use(
			@NotNull Level level,
			Player player,
			@NotNull InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.has(YearEchoDataComponents.FUSE.get())) {
			player.startUsingItem(hand);
			return InteractionResultHolder.consume(stack);
		}

		InteractionHand opposite = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		if (IncenseItem.isLit(player.getItemInHand(opposite)) && igniteStack(stack, player)) {
			IncenseItem.litCracker(player);
			player.containerMenu.broadcastChanges();
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
		}

		if (isMatchCracker(stack)) {
			if (level instanceof ServerLevel server) {
				if (FuseIgnitionUtil.igniteInHand(server, player, hand, stack, FuseState.MATCH_CRACKER_DURATION)) {
					return InteractionResultHolder.fail(player.getItemInHand(hand));
				}
			}
			return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
		}

		InteractionHand ignitionHand = FuseIgnitionUtil.findIgnitionHand(player, hand);
		if (ignitionHand == null) {
			player.startUsingItem(hand);
			return InteractionResultHolder.consume(stack);
		}

		if (level instanceof ServerLevel server) {
			ItemStack igniter = player.getItemInHand(ignitionHand);
			if (FuseIgnitionUtil.igniteInHand(server, player, hand, stack, FuseState.STANDARD_DURATION)) {
				return InteractionResultHolder.fail(player.getItemInHand(hand));
			}

			FuseIgnitionUtil.consumeIgniter(player, ignitionHand, igniter);
		}

		return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
	}

	@Override
	public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity user) {
		return USE_TICKS;
	}

	@Override
	public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
		return UseAnim.SPEAR;
	}

	@Override
	public void releaseUsing(
			@NotNull ItemStack stack,
			@NotNull Level level,
			@NotNull LivingEntity user,
			int timeLeft) {
		if (!(level instanceof ServerLevel server) || !(user instanceof Player player)) {
			return;
		}

		InteractionHand hand = player.getUsedItemHand();
		if (player.getItemInHand(hand) != stack || stack.isEmpty()) {
			return;
		}

		ThrownFirecracker thrown = new ThrownFirecracker(YearEchoEntityTypes.FIRECRACKER_NORMAL.get(), server);
		thrown.setOwner(player);
		thrown.setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
		thrown.setItem(stack.copyWithCount(1));
		thrown.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F,
				FirecrackerTrajectoryUtil.throwSpeed(USE_TICKS - timeLeft), 0.0F);

		if (server.addFreshEntity(thrown)) {
			PyroProgress.lateThrow(server, stack, thrown, player.getUUID());
			FuseIgnitionUtil.consumeLaunched(player, stack);
			thrown.checkFuse(server);
		}
	}
}
