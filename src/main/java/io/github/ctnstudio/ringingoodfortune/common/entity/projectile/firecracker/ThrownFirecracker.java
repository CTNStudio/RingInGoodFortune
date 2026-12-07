package io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker;

import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerScheduler;
import java.util.UUID;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ThrownFirecracker extends ThrowableItemProjectile {
    private static final String LANDED_TAG = "Landed";
    private static final int UNLIT_FLIGHT_LIMIT = 200;
    private static final double SUPPORT_PROBE = 0.0625;
    private static final EntityDataAccessor<Boolean> LANDED = SynchedEntityData.defineId(
            ThrownFirecracker.class, EntityDataSerializers.BOOLEAN);
    private boolean queued;

    public ThrownFirecracker(EntityType<? extends ThrownFirecracker> type, Level level) {
        super(type, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.FIRECRACKER.get();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LANDED, false);
    }

    public boolean isLanded() {
        return entityData.get(LANDED);
    }

    @Override
    public void tick() {
        if (isLanded() && level() instanceof ServerLevel && !hasSupport()) {
            entityData.set(LANDED, false);
            setDeltaMovement(0.0, -SUPPORT_PROBE, 0.0);
            hasImpulse = true;
        }

        if (isLanded()) {
            baseTick();
        } else {
            super.tick();
        }

        if (isRemoved() || !(level() instanceof ServerLevel server)) {
            return;
        }

        if (!getItem().has(ModDataComponents.FUSE.get()) && (isLanded() || tickCount >= UNLIT_FLIGHT_LIMIT)) {
            returnUnlitItem(server);
            return;
        }

        checkFuse(server);
    }

    private void returnUnlitItem(ServerLevel server) {
        ItemEntity drop = new ItemEntity(server, getX(), getY(), getZ(), getItem().copyWithCount(1));
        drop.setDefaultPickUpDelay();
        if (server.addFreshEntity(drop)) {
            discard();
        }
    }

    public void checkFuse(ServerLevel server) {
        FuseState fuse = getItem().get(ModDataComponents.FUSE.get());
        if (fuse != null && !queued && fuse.isDue(FuseState.now(server))) {
            queued = true;
            UUID id = fuse.id();
            FirecrackerScheduler.queue(server, () -> settle(server, id));
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!(level() instanceof ServerLevel) || !(hit instanceof BlockHitResult blockHit)) {
            return;
        }

        Direction face = blockHit.getDirection();
        Vec3 contact = hit.getLocation();
        setPos(contact);
        if (face == Direction.UP && hasSupport()) {
            entityData.set(LANDED, true);
            setDeltaMovement(Vec3.ZERO);
        } else {
            setPos(contact.add(face.getStepX() * SUPPORT_PROBE, face.getStepY() * SUPPORT_PROBE,
                    face.getStepZ() * SUPPORT_PROBE));
            setDeltaMovement(0.0, Math.min(getDeltaMovement().y, -SUPPORT_PROBE), 0.0);
        }

        hasImpulse = true;
    }

    private boolean hasSupport() {
        AABB probe = new AABB(getX() - SUPPORT_PROBE, getY() - SUPPORT_PROBE, getZ() - SUPPORT_PROBE,
                getX() + SUPPORT_PROBE, getY(), getZ() + SUPPORT_PROBE);
        return level().getBlockCollisions(this, probe).iterator().hasNext();
    }

    private void settle(ServerLevel server, UUID id) {
        queued = false;
        FuseState fuse = getItem().get(ModDataComponents.FUSE.get());
        if (isRemoved() || level() != server || fuse == null || !id.equals(fuse.id())
                || !fuse.isDue(FuseState.now(server))) {
            return;
        }

        Vec3 position = position();
        discard();
        FirecrackerExplosion.burst(server, position, this, fuse.owner());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean(LANDED_TAG, isLanded());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(LANDED, tag.getBoolean(LANDED_TAG));
    }
}
