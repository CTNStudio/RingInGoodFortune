package top.ctnstudio.ringingoodfortune.common.item.firecracker;

import top.ctnstudio.ringingoodfortune.common.decoration.IncenseItem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import top.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import top.ctnstudio.ringingoodfortune.common.gameplay.placement.PropPlacement;
import top.ctnstudio.ringingoodfortune.registry.RGFDataComponents;
import top.ctnstudio.ringingoodfortune.registry.RGFEntityTypes;
import top.ctnstudio.ringingoodfortune.registry.RGFItems;
import top.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerScheduler;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerTrajectoryUtil;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import top.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;

@SuppressWarnings("deprecation")
public class FirecrackerItem extends FirecrackerPropItem {
	public static final int FULL_CHARGE_TICKS = 20;
	private static final int USE_TICKS = 72000;

	public FirecrackerItem(Block block, Item.Properties properties) {
		super(block, properties);
	}

	public static boolean isMatchCracker(ItemStack stack) {
		return stack.is(RGFItems.MATCH_CRACKER.get());
	}

	public static boolean igniteStack(ItemStack stack, Player player) {
		if (!(stack.getItem() instanceof FirecrackerItem) || stack.has(RGFDataComponents.FUSE.get())) return false;
		int duration = isMatchCracker(stack) ? FuseState.MATCH_CRACKER_DURATION : FuseState.STANDARD_DURATION;
		float pitch = isMatchCracker(stack) ? 1.35F : 1.2F;
		if (player.level() instanceof ServerLevel server) {
			stack.set(RGFDataComponents.FUSE.get(), FuseState.ignite(server, player.getUUID(), duration));
			server.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FLINTANDSTEEL_USE,
					SoundSource.PLAYERS, 0.85F, pitch);
		} else if (player.getAbilities().instabuild) {
			stack.set(RGFDataComponents.FUSE.get(), FuseState.igniteAt(player.level().getGameTime(), player.getUUID(), duration));
			player.playSound(SoundEvents.FLINTANDSTEEL_USE, 0.85F, pitch);
		}
		return true;
	}

	private static boolean igniteStackInGui(ItemStack stack, ItemStack source, Slot slot, Player player) {
		if (!FuseIgnitionUtil.canIgnite(stack, source) || !igniteStack(stack, player)) return false;
		if (player.level() instanceof ServerLevel server) {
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

	private static InteractionResult placeOnWater(Level level, Player player, InteractionHand hand) {
		BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
		if (hit.getType() != HitResult.Type.BLOCK) {
			return InteractionResult.PASS;
		}
		var fluid = level.getFluidState(hit.getBlockPos());
		return fluid.isSource() && fluid.is(FluidTags.WATER)
				? PropPlacement.place(player, hand, hit)
				: InteractionResult.PASS;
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
		if (FirecrackerWaterproof.isFloating(stack)) {
			InteractionResult placement = placeOnWater(level, player, hand);
			if (placement != InteractionResult.PASS) {
				return new InteractionResultHolder<>(placement, player.getItemInHand(hand));
			}
		}

		if (stack.has(RGFDataComponents.FUSE.get())) {
			player.startUsingItem(hand);
			return InteractionResultHolder.consume(stack);
		}

		InteractionHand opposite = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		if (IncenseItem.isLit(player.getItemInHand(opposite)) && igniteStack(stack, player)) {
			player.containerMenu.broadcastChanges();
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
		}

		if (isMatchCracker(stack)) {
			if (level instanceof ServerLevel server) {
				if (FuseIgnitionUtil.igniteInHand(server, player, hand, stack, FuseState.MATCH_CRACKER_DURATION)) {
					return InteractionResultHolder.fail(player.getItemInHand(hand));
				}
				server.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 0.9F, 1.35F);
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

		ThrownFirecracker thrown = new ThrownFirecracker(RGFEntityTypes.THROWN_FIRECRACKER.get(), server);
		thrown.setOwner(player);
		thrown.setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
		thrown.setItem(stack.copyWithCount(1));
		thrown.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F,
				FirecrackerTrajectoryUtil.throwSpeed(USE_TICKS - timeLeft), 0.0F);

		if (server.addFreshEntity(thrown)) {
			stack.shrink(1);
			thrown.checkFuse(server);
		}
	}
}
