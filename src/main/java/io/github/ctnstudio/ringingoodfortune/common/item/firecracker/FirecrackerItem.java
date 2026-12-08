package io.github.ctnstudio.ringingoodfortune.common.item.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.placement.PropPlacement;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerScheduler;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerTrajectoryUtil;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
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

public class FirecrackerItem extends FirecrackerPropItem {
    public static final int FULL_CHARGE_TICKS = 20;
    private static final int USE_TICKS = 72000;

    public FirecrackerItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    public static boolean isMatchCracker(ItemStack stack) {
        return stack.is(ModItems.MATCH_CRACKER.get());
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action,
                                            Player player, SlotAccess access) {
        if (action != ClickAction.SECONDARY || stack.isEmpty() || stack.has(ModDataComponents.FUSE.get())
                || !FuseIgnitionUtil.isIgniter(other)) {
            return false;
        }
        return igniteStackInGui(stack, other, slot, player);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
        ItemStack target = slot.getItem();
        if (action != ClickAction.SECONDARY || stack.isEmpty() || stack.has(ModDataComponents.FUSE.get())
                || !FuseIgnitionUtil.isIgniter(target)) {
            return false;
        }
        return igniteStackInGui(stack, target, slot, player);
    }

    private static boolean igniteStackInGui(ItemStack firecrackerStack, ItemStack igniterStack,
                                            Slot slot, Player player) {
        int duration = isMatchCracker(firecrackerStack)
                ? FuseState.MATCH_CRACKER_DURATION : FuseState.STANDARD_DURATION;
        if (!(player.level() instanceof ServerLevel server)) {
            if (player.getAbilities().instabuild) {
                firecrackerStack.set(ModDataComponents.FUSE.get(),
                        FuseState.igniteAt(player.level().getGameTime(), player.getUUID(), duration));
                slot.setChanged();
                player.playSound(SoundEvents.FLINTANDSTEEL_USE, 0.85F,
                        isMatchCracker(firecrackerStack) ? 1.35F : 1.2F);
            }
            return true;
        }
        firecrackerStack.set(ModDataComponents.FUSE.get(), FuseState.ignite(server, player.getUUID(), duration));
        consumeGuiIgniter(player, igniterStack);
        slot.setChanged();
        notifyGuiContainer(server, slot.container, player);
        player.containerMenu.broadcastChanges();
        server.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 0.85F,
                isMatchCracker(firecrackerStack) ? 1.35F : 1.2F);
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
        } else if (igniter.isDamageableItem()) {
            int nextDamage = igniter.getDamageValue() + 1;
            if (nextDamage >= igniter.getMaxDamage()) {
                igniter.shrink(1);
            } else {
                igniter.setDamageValue(nextDamage);
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (FirecrackerWaterproof.isFloating(stack)) {
            InteractionResult placement = placeOnWater(level, player, hand);
            if (placement != InteractionResult.PASS) {
                return new InteractionResultHolder<>(placement, player.getItemInHand(hand));
            }
        }

        if (stack.has(ModDataComponents.FUSE.get())) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }

        if (isMatchCracker(stack)) {
            if (level instanceof ServerLevel server) {
                if (!FuseIgnitionUtil.igniteInHand(server, player, hand, stack, FuseState.MATCH_CRACKER_DURATION)) {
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
            if (!FuseIgnitionUtil.igniteInHand(server, player, hand, stack, FuseState.STANDARD_DURATION)) {
                return InteractionResultHolder.fail(player.getItemInHand(hand));
            }

            FuseIgnitionUtil.consumeIgniter(player, ignitionHand, igniter);
        }

        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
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

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return USE_TICKS;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    public static float throwSpeed(int chargeTicks) {
        return FirecrackerTrajectoryUtil.throwSpeed(chargeTicks);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int timeLeft) {
        if (!(level instanceof ServerLevel server) || !(user instanceof Player player)) {
            return;
        }

        InteractionHand hand = player.getUsedItemHand();
        if (player.getItemInHand(hand) != stack || stack.isEmpty()) {
            return;
        }

        ThrownFirecracker thrown = new ThrownFirecracker(ModEntityTypes.THROWN_FIRECRACKER.get(), server);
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
