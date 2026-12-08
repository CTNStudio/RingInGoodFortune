package io.github.ctnstudio.ringingoodfortune.common.entity.physics;

import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public final class PhysicsItemEntity extends PhysicsPropEntity {
    private static final String ITEM_TAG = "Item";
    private static final String PICKUP_DELAY_TAG = "PickupDelay";
    private static final String AGE_TAG = "Age";
    private static final int MAX_LIFETIME_TICKS = 6000;
    private static final double PICKUP_INFLATE = 0.35;

    private static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK = SynchedEntityData.defineId(
            PhysicsItemEntity.class, EntityDataSerializers.ITEM_STACK);

    private int pickupDelay;
    private int age;

    public PhysicsItemEntity(EntityType<? extends PhysicsItemEntity> type, Level level) {
        super(type, level);
    }

    public static PhysicsItemEntity create(Level level, ItemStack stack, int pickupDelay) {
        PhysicsItemEntity entity = new PhysicsItemEntity(ModEntityTypes.PHYSICS_ITEM.get(), level);
        entity.setItem(stack);
        entity.setPickupDelay(pickupDelay);
        return entity;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ITEM_STACK, ItemStack.EMPTY);
    }

    public ItemStack getItem() {
        return entityData.get(DATA_ITEM_STACK);
    }

    public void setItem(ItemStack stack) {
        entityData.set(DATA_ITEM_STACK, stack == null ? ItemStack.EMPTY : stack.copy());
    }

    public void setPickupDelay(int ticks) {
        this.pickupDelay = Math.max(0, ticks);
    }

    @Override
    protected Component getTypeName() {
        ItemStack stack = getItem();
        return stack.isEmpty() ? super.getTypeName() : stack.getHoverName();
    }

    @Override
    protected double getPhysicsGravity() {
        return 0.045;
    }

    @Override
    protected double getBounceRestitution() {
        return 0.24;
    }

    @Override
    protected double getGroundFriction() {
        return 0.68;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public ItemStack getPickedResult(HitResult target) {
        ItemStack stack = getItem();
        return stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
    }

    @Override
    public void tick() {
        super.tick();
        if (isRemoved() || !(level() instanceof ServerLevel server)) {
            return;
        }
        ItemStack stack = getItem();
        if (stack.isEmpty()) {
            discard();
            return;
        }
        age++;
        if (age >= MAX_LIFETIME_TICKS) {
            discard();
            return;
        }
        if (pickupDelay > 0) {
            pickupDelay--;
            return;
        }
        List<Player> players = server.getEntitiesOfClass(Player.class,
                getBoundingBox().inflate(PICKUP_INFLATE),
                player -> player.isAlive() && !player.isSpectator());
        for (Player player : players) {
            if (tryGiveToPlayer(server, player)) {
                return;
            }
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (isRemoved() || player.isSpectator()) {
            return InteractionResult.PASS;
        }
        if (level() instanceof ServerLevel server) {
            return tryGiveToPlayer(server, player) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS;
    }

    private boolean tryGiveToPlayer(ServerLevel server, Player player) {
        ItemStack stack = getItem().copy();
        if (stack.isEmpty()) {
            discard();
            return true;
        }
        int before = stack.getCount();
        player.getInventory().add(stack);
        if (stack.getCount() == before) {
            return false;
        }
        server.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.25F,
                ((random.nextFloat() - random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
        if (stack.isEmpty()) {
            discard();
        } else {
            setItem(stack);
        }
        return true;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        ItemStack stack = getItem();
        if (!stack.isEmpty()) {
            tag.put(ITEM_TAG, stack.save(registryAccess()));
        }
        tag.putInt(PICKUP_DELAY_TAG, pickupDelay);
        tag.putInt(AGE_TAG, age);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(ITEM_TAG)) {
            setItem(ItemStack.parseOptional(registryAccess(), tag.getCompound(ITEM_TAG)));
        }
        pickupDelay = Math.max(0, tag.getInt(PICKUP_DELAY_TAG));
        age = Math.max(0, tag.getInt(AGE_TAG));
    }
}
