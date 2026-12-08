package io.github.ctnstudio.ringingoodfortune.common.entity.firework;

import io.github.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock.Kind;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import io.github.ctnstudio.ringingoodfortune.util.entity.PropInteractionUtil;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class SimpleFireworkEntity extends PhysicsPropEntity implements GeoEntity {
    public static final AABB FIRECRACKER_STRING_BOUNDS = modelBounds(-4.5, -4.5, 4.5, 16.0, 4.5);
    public static final AABB EXPLOSIVE_BAMBOO_BOUNDS = modelBounds(-3.35, -3.35, 3.35, 12.0, 3.35);

    private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache(this);

    public SimpleFireworkEntity(EntityType<? extends SimpleFireworkEntity> type, Level level) {
        super(type, level);
    }

    public static SimpleFireworkEntity create(Level level, ItemStack stack) {
        EntityType<SimpleFireworkEntity> type = stack.is(ModItems.FIRECRACKER_STRING.get())
                ? ModEntityTypes.FIRECRACKER_STRING.get() : ModEntityTypes.EXPLOSIVE_BAMBOO.get();
        return new SimpleFireworkEntity(type, level);
    }

    public Kind kind() {
        return getType() == ModEntityTypes.FIRECRACKER_STRING.get() ? Kind.FIRECRACKER_STRING : Kind.EXPLOSIVE_BAMBOO;
    }

    public AABB localContactBounds() {
        return kind() == Kind.FIRECRACKER_STRING ? FIRECRACKER_STRING_BOUNDS : EXPLOSIVE_BAMBOO_BOUNDS;
    }

    public double modelHeight() {
        return localContactBounds().getYsize();
    }

    public Vec3 localTop() {
        return new Vec3(0.0, modelHeight(), 0.0);
    }

    public ItemStack recoveryStack() {
        return new ItemStack(kind() == Kind.FIRECRACKER_STRING
                ? ModItems.FIRECRACKER_STRING.get() : ModItems.EXPLOSIVE_BAMBOO.get());
    }

    @Override
    public boolean skipAttackInteraction(Entity attacker) {
        if (!(attacker instanceof Player player)) {
            return super.skipAttackInteraction(attacker);
        }
        if (!isAirborne()) {
            var block = kind() == Kind.FIRECRACKER_STRING ? ModBlocks.FIRECRACKER_STRING : ModBlocks.EXPLOSIVE_BAMBOO;
            PropInteractionUtil.breakByPlayer(this, player, recoveryStack(), block.get().defaultBlockState(),
                    SoundEvents.BAMBOO_BREAK, 0.7F, 1.0F);
        }
        return true;
    }

    @Override
    public ItemStack getPickedResult(HitResult target) {
        return recoveryStack();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (isRemoved() || player.isSpectator()) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (FuseIgnitionUtil.isIgniter(stack)) {
            if (level() instanceof ServerLevel server) {
                Vec3 origin = EntityContactBoxes.localToWorldPosition(this, new Vec3(0.0, 0.5, 0.0), 1.0F);
                discard();
                FuseIgnitionUtil.consumeIgniter(player, hand, stack);
                SimpleFireworkBlock.trigger(kind(), server, origin, player.getUUID());
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (PropInteractionUtil.hasPendingOffhandIgnition(player, hand)) {
            return InteractionResult.PASS;
        }
        return PropInteractionUtil.recover(this, player, hand, recoveryStack(), SoundEvents.BAMBOO_BREAK, 0.7F, 1.0F);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animatableCache;
    }

    private static AABB modelBounds(double minX, double minZ, double maxX, double maxY, double maxZ) {
        return new AABB(minX / 16.0, 0.0, minZ / 16.0, maxX / 16.0, maxY / 16.0, maxZ / 16.0);
    }
}
