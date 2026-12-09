package io.github.ctnstudio.ringingoodfortune.common.entity.firework;

import io.github.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock.Kind;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload.Style;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import io.github.ctnstudio.ringingoodfortune.util.entity.PropInteractionUtil;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class SimpleFireworkEntity extends PhysicsPropEntity implements GeoEntity {
    public static final int STRING_CRACKER_COUNT = 8;
    private static final int STRING_POP_INTERVAL_TICKS = 3;
    private static final double[] STRING_CRACKER_Y = {
            2.0 / 16.0, 4.0 / 16.0, 6.0 / 16.0, 8.0 / 16.0,
            10.0 / 16.0, 12.0 / 16.0, 13.0 / 16.0, 14.0 / 16.0
    };
    private static final String BURNING_TAG = "Burning";
    private static final String POPPED_COUNT_TAG = "PoppedCount";
    private static final String NEXT_POP_DELAY_TAG = "NextPopDelay";
    private static final String OWNER_TAG = "Owner";
    private static final long UNSET_CHAIN_TRIGGER_TICK = Long.MIN_VALUE;
    private static final String CHAIN_TRIGGER_TICK_TAG = "ChainTriggerTick";

    public static final AABB FIRECRACKER_STRING_BOUNDS = modelBounds(-1.0, -1.0, 1.0, 16.0, 1.0);
    public static final AABB EXPLOSIVE_BAMBOO_BOUNDS = modelBounds(-3.35, -3.35, 3.35, 12.0, 3.35);

    private static final EntityDataAccessor<Boolean> BURNING = SynchedEntityData.defineId(
            SimpleFireworkEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> POPPED_COUNT = SynchedEntityData.defineId(
            SimpleFireworkEntity.class, EntityDataSerializers.INT);

    private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache(this);
    private int nextPopDelay;
    private long chainTriggerTick = UNSET_CHAIN_TRIGGER_TICK;
    @Nullable
    private UUID burnOwner;

    public SimpleFireworkEntity(EntityType<? extends SimpleFireworkEntity> type, Level level) {
        super(type, level);
    }

    public static SimpleFireworkEntity create(Level level, ItemStack stack) {
        EntityType<SimpleFireworkEntity> type = stack.is(ModItems.FIRECRACKER_STRING.get())
                ? ModEntityTypes.FIRECRACKER_STRING.get() : ModEntityTypes.EXPLOSIVE_BAMBOO.get();
        return new SimpleFireworkEntity(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BURNING, false);
        builder.define(POPPED_COUNT, 0);
    }

    public boolean isBurning() {
        return entityData.get(BURNING);
    }

    public int getPoppedCount() {
        return entityData.get(POPPED_COUNT);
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

    public void ignite(ServerLevel server, @Nullable UUID owner) {
        if (isRemoved()) {
            return;
        }
        if (kind() == Kind.EXPLOSIVE_BAMBOO) {
            detonateNow(server, owner);
            return;
        }
        if (isBurning()) {
            return;
        }
        this.burnOwner = owner;
        entityData.set(BURNING, true);
        entityData.set(POPPED_COUNT, 0);
        this.nextPopDelay = 0;
    }

    public void igniteForChain(ServerLevel server, @Nullable UUID owner) {
        boolean string = kind() == Kind.FIRECRACKER_STRING;
        if (isRemoved() || (string && isBurning())) {
            return;
        }
        if (owner != null) {
            burnOwner = owner;
        }
        entityData.set(BURNING, true);
        if (string) {
            entityData.set(POPPED_COUNT, 0);
            nextPopDelay = 0;
        }
        long targetTick = FuseState.now(server) + 1L;
        if (chainTriggerTick == UNSET_CHAIN_TRIGGER_TICK || targetTick < chainTriggerTick) {
            chainTriggerTick = targetTick;
        }
    }

    public void detonateNow(ServerLevel server, @Nullable UUID owner) {
        if (isRemoved()) {
            return;
        }
        if (kind() == Kind.EXPLOSIVE_BAMBOO) {
            Vec3 origin = EntityContactBoxes.localToWorldPosition(this, new Vec3(0.0, 0.375, 0.0), 1.0F);
            discard();
            SimpleFireworkBlock.trigger(Kind.EXPLOSIVE_BAMBOO, server, origin, owner);
            return;
        }
        ignite(server, owner);
    }

    @Override
    public void tick() {
        super.tick();
        if (isRemoved() || !(level() instanceof ServerLevel server)) {
            return;
        }
        if (FuseIgnitionUtil.isInLavaHazard(server, this)) {
            detonateNow(server, burnOwner);
            return;
        }
        if (chainTriggerTick != UNSET_CHAIN_TRIGGER_TICK) {
            if (FuseState.now(server) < chainTriggerTick) {
                return;
            }
            chainTriggerTick = UNSET_CHAIN_TRIGGER_TICK;
            if (kind() == Kind.EXPLOSIVE_BAMBOO) {
                detonateNow(server, burnOwner);
                return;
            }
        }
        if (!isBurning() && FuseIgnitionUtil.isTouchingFireHazard(server, this)) {
            ignite(server, burnOwner);
            server.playSound(null, getX(), getY(), getZ(), SoundEvents.FLINTANDSTEEL_USE,
                    SoundSource.BLOCKS, 0.85F, 1.25F);
        }
        if (!isBurning() || kind() != Kind.FIRECRACKER_STRING) {
            return;
        }
        if (nextPopDelay > 0) {
            nextPopDelay--;
            return;
        }
        int popped = getPoppedCount();
        if (popped >= STRING_CRACKER_COUNT) {
            discard();
            return;
        }
        double localY = STRING_CRACKER_Y[popped];
        double jitterX = (server.random.nextDouble() - 0.5) * 0.24;
        double jitterZ = (server.random.nextDouble() - 0.5) * 0.24;
        Vec3 popPos = EntityContactBoxes.localToWorldPosition(this, new Vec3(jitterX, localY, jitterZ), 1.0F);
        boolean finale = popped == STRING_CRACKER_COUNT - 1;
        entityData.set(POPPED_COUNT, popped + 1);
        FirecrackerExplosion.burst(server, popPos, this, burnOwner, finale ? Style.STRING_FINALE : Style.STRING_POP);
        if (finale) {
            discard();
        } else {
            nextPopDelay = STRING_POP_INTERVAL_TICKS;
        }
    }

    @Override
    public boolean skipAttackInteraction(Entity attacker) {
        if (!(attacker instanceof Player player)) {
            return super.skipAttackInteraction(attacker);
        }
        if (!isAirborne() && !isBurning()) {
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
        if (isRemoved() || player.isSpectator() || isBurning()) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (FuseIgnitionUtil.isIgniter(stack)) {
            if (level() instanceof ServerLevel server) {
                FuseIgnitionUtil.consumeIgniter(player, hand, stack);
                ignite(server, player.getUUID());
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (PropInteractionUtil.hasPendingOffhandIgnition(player, hand)) {
            return InteractionResult.PASS;
        }
        return PropInteractionUtil.recover(this, player, hand, recoveryStack(), SoundEvents.BAMBOO_BREAK, 0.7F, 1.0F);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(BURNING, tag.getBoolean(BURNING_TAG));
        entityData.set(POPPED_COUNT, tag.getInt(POPPED_COUNT_TAG));
        nextPopDelay = tag.getInt(NEXT_POP_DELAY_TAG);
        burnOwner = tag.hasUUID(OWNER_TAG) ? tag.getUUID(OWNER_TAG) : null;
        chainTriggerTick = tag.contains(CHAIN_TRIGGER_TICK_TAG, Tag.TAG_LONG)
                ? tag.getLong(CHAIN_TRIGGER_TICK_TAG) : UNSET_CHAIN_TRIGGER_TICK;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean(BURNING_TAG, isBurning());
        tag.putInt(POPPED_COUNT_TAG, getPoppedCount());
        tag.putInt(NEXT_POP_DELAY_TAG, nextPopDelay);
        if (chainTriggerTick != UNSET_CHAIN_TRIGGER_TICK) {
            tag.putLong(CHAIN_TRIGGER_TICK_TAG, chainTriggerTick);
        }
        if (burnOwner != null) {
            tag.putUUID(OWNER_TAG, burnOwner);
        }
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
