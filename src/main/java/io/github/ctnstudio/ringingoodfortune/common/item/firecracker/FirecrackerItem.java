package io.github.ctnstudio.ringingoodfortune.common.item.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class FirecrackerItem extends BlockItem {
    public static final int FULL_CHARGE_TICKS = 20;
    private static final int USE_TICKS = 72000;
    private static final float MIN_THROW_SPEED = 0.4F;
    private static final float MAX_THROW_SPEED = 1.5F;

    public FirecrackerItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    public static boolean isIgniter(ItemStack stack) {
        return stack.is(Items.TORCH) || stack.is(Items.SOUL_TORCH)
                || stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE);
    }

    public static void consumeIgniter(Player player, InteractionHand hand, ItemStack stack) {
        if (player.getAbilities().instabuild) {
            return;
        }

        if (stack.is(Items.FLINT_AND_STEEL)) {
            EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            stack.hurtAndBreak(1, player, slot);
        } else if (stack.is(Items.FIRE_CHARGE)) {
            stack.shrink(1);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        if (player != null && !player.isSecondaryUseActive()
                && (stack.has(ModDataComponents.FUSE.get()) || isIgniter(player.getItemInHand(otherHand(context.getHand()))))) {
            return InteractionResult.PASS;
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

        InteractionHand ignitionHand = otherHand(hand);
        ItemStack igniter = player.getItemInHand(ignitionHand);
        if (!isIgniter(igniter)) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }

        if (level instanceof ServerLevel server) {
            if (!igniteInHand(server, player, hand, stack)) {
                return InteractionResultHolder.fail(player.getItemInHand(hand));
            }

            consumeIgniter(player, ignitionHand, igniter);
        }

        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    private static InteractionHand otherHand(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    private static boolean igniteInHand(ServerLevel server, Player player, InteractionHand hand, ItemStack stack) {
        ItemStack lit = stack.copyWithCount(1);
        lit.set(ModDataComponents.FUSE.get(), FuseState.ignite(server, player.getUUID()));
        if (stack.getCount() > 1 && !canReturnRemainder(player.getInventory(), stack)) {
            ItemEntity drop = new ItemEntity(server, player.getX(), player.getY(), player.getZ(), lit);
            drop.setDefaultPickUpDelay();
            if (!server.addFreshEntity(drop)) {
                return false;
            }

            stack.shrink(1);
            return true;
        }

        stack.shrink(1);
        player.setItemInHand(hand, lit);
        returnUnlitRemainder(player.getInventory(), stack);
        return true;
    }

    private static boolean canReturnRemainder(Inventory inventory, ItemStack stack) {
        if (inventory.getFreeSlot() >= 0) {
            return true;
        }

        int needed = stack.getCount() - 1;
        for (ItemStack target : inventory.items) {
            if (target != stack && ItemStack.isSameItemSameComponents(target, stack)) {
                needed -= Math.max(0, target.getMaxStackSize() - target.getCount());
            }
        }

        return needed <= 0;
    }

    private static void returnUnlitRemainder(Inventory inventory, ItemStack remainder) {
        for (ItemStack target : inventory.items) {
            if (remainder.isEmpty()) {
                return;
            }

            if (ItemStack.isSameItemSameComponents(target, remainder)) {
                int moved = Math.min(remainder.getCount(), Math.max(0, target.getMaxStackSize() - target.getCount()));
                target.grow(moved);
                remainder.shrink(moved);
            }
        }

        int freeSlot = inventory.getFreeSlot();
        if (!remainder.isEmpty() && freeSlot >= 0) {
            inventory.setItem(freeSlot, remainder.copy());
            remainder.setCount(0);
        }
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
        float charge = Mth.clamp(chargeTicks / (float) FULL_CHARGE_TICKS, 0.0F, 1.0F);
        return Mth.lerp(charge, MIN_THROW_SPEED, MAX_THROW_SPEED);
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
                throwSpeed(USE_TICKS - timeLeft), 0.0F);

        if (server.addFreshEntity(thrown)) {
            stack.shrink(1);
            thrown.checkFuse(server);
        }
    }
}
