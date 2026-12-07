package io.github.ctnstudio.ringingoodfortune.common.item.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerTrajectoryUtil;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class FirecrackerItem extends BlockItem {
    public static final int FULL_CHARGE_TICKS = 20;
    private static final int USE_TICKS = 72000;

    public FirecrackerItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    public static boolean isMatchCracker(ItemStack stack) {
        return stack.is(ModItems.MATCH_CRACKER.get());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        if (player != null && player.isSecondaryUseActive()) {
            if (context.getLevel() instanceof ServerLevel server) {
                Vec3 spawnPos = IronBasinItem.computeEntitySpawnPos(
                        context.getClickedPos(), context.getClickedFace(), false, false);
                ThrownFirecracker placed = new ThrownFirecracker(ModEntityTypes.THROWN_FIRECRACKER.get(), server);
                placed.setOwner(player);
                placed.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
                placed.setItem(stack.copyWithCount(1));
                if (server.addFreshEntity(placed)) {
                    boolean lit = stack.has(ModDataComponents.FUSE.get());
                    if (lit || !player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    server.playSound(null, spawnPos.x, spawnPos.y, spawnPos.z,
                            SoundEvents.BAMBOO_PLACE, SoundSource.BLOCKS, 0.8F, 1.1F);
                    placed.checkFuse(server);
                }
            }
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }

        if (player != null
                && (stack.has(ModDataComponents.FUSE.get()) || FuseIgnitionUtil.findIgnitionHand(player, context.getHand()) != null)) {
            return InteractionResult.PASS;
        }

        if (player != null && FirecrackerWaterproof.isFloating(stack)) {
            InteractionResult waterPlacement = placeOnWater(context.getLevel(), player, stack);
            if (waterPlacement != InteractionResult.PASS) {
                return waterPlacement;
            }
        }

        if (!(context.getLevel() instanceof ServerLevel server) || player == null || !player.getAbilities().instabuild) {
            return super.useOn(context);
        }

        FuseState fuse = stack.get(ModDataComponents.FUSE.get());
        if (fuse == null) {
            return super.useOn(context);
        }

        BlockPos position = new BlockPlaceContext(context).getClickedPos();
        var previousBlockEntity = server.getBlockEntity(position);
        InteractionResult result = super.useOn(context);
        if (result.consumesAction() && server.getBlockEntity(position) instanceof FirecrackerBlockEntity placed
                && placed != previousBlockEntity) {
            FuseState placedFuse = placed.itemFuse(server);
            if (placedFuse != null && fuse.id().equals(placedFuse.id())) {
                stack.shrink(1);
            }
        }

        return result;
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (!(context.getLevel() instanceof ServerLevel) || player == null || !player.getAbilities().instabuild
                || !player.isSecondaryUseActive() || !stack.has(ModDataComponents.FUSE.get())) {
            return InteractionResult.PASS;
        }

        return stack.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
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
            if (FirecrackerWaterproof.isFloating(stack)) {
                InteractionResult waterPlacement = placeOnWater(level, player, stack);
                if (waterPlacement != InteractionResult.PASS) {
                    return new InteractionResultHolder<>(waterPlacement, stack);
                }
            }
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

    private static InteractionResult placeOnWater(Level level, Player player, ItemStack stack) {
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        BlockPos position = hit.getBlockPos();
        var fluid = level.getFluidState(position);
        if (hit.getType() == HitResult.Type.MISS || !fluid.isSource() || !fluid.is(FluidTags.WATER)) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            if (!server.hasChunkAt(position) || !server.mayInteract(player, position)
                    || !player.mayUseItemAt(position, hit.getDirection(), stack)) {
                return InteractionResult.FAIL;
            }
            Vec3 hitLocation = hit.getLocation();
            Vec3 spawn = new Vec3(hitLocation.x, position.getY() + fluid.getHeight(level, position), hitLocation.z);
            ThrownFirecracker placed = new ThrownFirecracker(ModEntityTypes.THROWN_FIRECRACKER.get(), server);
            placed.setOwner(player);
            placed.setPos(spawn.x, spawn.y, spawn.z);
            placed.setItem(stack.copyWithCount(1));
            if (!server.noCollision(placed) || !server.addFreshEntity(placed)) {
                return InteractionResult.FAIL;
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            server.playSound(null, spawn.x, spawn.y, spawn.z, SoundEvents.BAMBOO_PLACE, SoundSource.BLOCKS, 0.8F, 1.1F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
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
