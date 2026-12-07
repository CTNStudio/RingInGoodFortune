package io.github.ctnstudio.ringingoodfortune.common.entity.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FireworkCarrierEntity;
import io.github.ctnstudio.ringingoodfortune.events.BasinHeadLandingEvents;
import io.github.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class FlyingBasinEntity extends PhysicsPropEntity {
    public static final String BUCKET_NAME_KEY = "entity.ring_in_good_fortune.flying_basin.bucket";
    private static final double BLAST_VERTICAL_SPEED = 0.55;
    private static final float FALL_HEAD_CHANCE = 0.45F;
    private static final double IMPACT_SPEED_SQR_THRESHOLD = 0.08;
    private static final long IMPACT_HIT_COOLDOWN_TICKS = 10L;
    private static final long LAUNCHER_GRACE_TICKS = 6L;
    private static final String IS_BUCKET_TAG = "IsBucket";
    private static final String INVERTED_TAG = "Inverted";
    private static final String LAST_LAUNCHER_TAG = "LastLauncher";
    private static final String TRIED_HEAD_TARGETS_TAG = "TriedHeadTargets";

    private static final EntityDataAccessor<Boolean> IS_BUCKET = SynchedEntityData.defineId(
            FlyingBasinEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> INVERTED = SynchedEntityData.defineId(
            FlyingBasinEntity.class, EntityDataSerializers.BOOLEAN);

    @Nullable
    private UUID lastLauncher;
    private long lastLaunchTick = -10L;
    private long releaseTick = Long.MIN_VALUE;
    private boolean releasingForBlast;
    private final Set<UUID> triedHeadTargets = new HashSet<>();
    private final Map<UUID, Long> recentImpactHits = new HashMap<>();

    public FlyingBasinEntity(EntityType<? extends FlyingBasinEntity> type, Level level) {
        super(type, level);
    }

    public boolean isBucket() {
        return entityData.get(IS_BUCKET);
    }

    @Override
    protected Component getTypeName() {
        return isBucket() ? Component.translatable(BUCKET_NAME_KEY) : super.getTypeName();
    }

    public void setBucket(boolean bucket) {
        entityData.set(IS_BUCKET, bucket);
    }

    public boolean isInverted() {
        return entityData.get(INVERTED);
    }

    public void setInverted(boolean inverted) {
        entityData.set(INVERTED, inverted);
    }

    public boolean isFireworkCarried() {
        return getVehicle() instanceof FireworkCarrierEntity;
    }

    public boolean wasReleasedThisTick() {
        return level() instanceof ServerLevel server && releaseTick == server.getGameTime();
    }

    @Override
    protected boolean usesBasinLandingPose() {
        return true;
    }

    @Override
    protected boolean skipsFreePropPhysics() {
        return isFireworkCarried() || getVehicle() instanceof PrimedTnt || wasReleasedThisTick();
    }

    @Override
    public boolean canBeCollidedWith() {
        return !isFireworkCarried() && super.canBeCollidedWith();
    }

    @Override
    public boolean isPushable() {
        return !isFireworkCarried() && !(getVehicle() instanceof PrimedTnt) && super.isPushable();
    }

    @Override
    public Vec3 getVehicleAttachmentPoint(Entity vehicle) {
        if (vehicle instanceof PrimedTnt tnt) {
            return tnt.getPassengerRidingPosition(this).subtract(tntTopPosition(tnt));
        }
        return super.getVehicleAttachmentPoint(vehicle);
    }

    @Override
    public void removeVehicle() {
        Entity vehicle = getVehicle();
        super.removeVehicle();
        if (vehicle instanceof PrimedTnt tnt && getVehicle() != tnt && !isRemoved()
                && level() instanceof ServerLevel server && tnt.level() == server
                && tnt.getRemovalReason() != RemovalReason.UNLOADED_TO_CHUNK
                && server.hasChunkAt(tnt.blockPosition())) {
            Vec3 top = tntTopPosition(tnt);
            setPos(top.x, top.y, top.z);
            inheritFireworkVelocity(tnt.getDeltaMovement());
        }
    }

    public static Vec3 tntTopPosition(PrimedTnt tnt) {
        return new Vec3(tnt.getX(), tnt.getBoundingBox().maxY, tnt.getZ());
    }

    public void onFireworkReleased(Vec3 velocity) {
        releaseTick = level().getGameTime();
        if (!releasingForBlast) {
            inheritFireworkVelocity(velocity);
        }
    }

    public void releaseFromFireworkBlast(Vec3 center, @Nullable ServerPlayer launcher, float power) {
        if (!(getVehicle() instanceof FireworkCarrierEntity carrier)) {
            return;
        }
        Vec3 velocity = carrier.getDeltaMovement();
        releasingForBlast = true;
        try {
            stopRiding();
        } finally {
            releasingForBlast = false;
        }
        if (!isFireworkCarried() && !tryLaunchFromBlast(center, launcher, power, carrier)) {
            inheritFireworkVelocity(velocity);
        }
    }

    private void inheritFireworkVelocity(Vec3 velocity) {
        setDeltaMovement(velocity);
        setOnGround(false);
        setAirborne(true);
        hasImpulse = true;
        hurtMarked = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IS_BUCKET, false);
        builder.define(INVERTED, true);
    }

    @Override
    protected double getBounceRestitution() {
        return 0.42;
    }

    @Override
    protected double getBlastVerticalSpeed(double powerScale, float upwardScale) {
        return BLAST_VERTICAL_SPEED;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return source.is(DamageTypeTags.IS_EXPLOSION) || super.isInvulnerableTo(source);
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    public void launchFromBlast(Vec3 blastPos, @Nullable ServerPlayer launcher) {
        launchFromBlast(blastPos, launcher, 1.5F);
    }

    public void launchFromBlast(Vec3 blastPos, @Nullable ServerPlayer launcher, float power) {
        if (getVehicle() instanceof PrimedTnt tnt) {
            stopRiding();
            if (getVehicle() == tnt) {
                return;
            }
        }
        if (!isFireworkCarried() && !wasReleasedThisTick()) {
            tryLaunchFromBlast(blastPos, launcher, power, null);
        }
    }

    private boolean tryLaunchFromBlast(Vec3 blastPos, @Nullable ServerPlayer launcher, float power,
                                       @Nullable FireworkCarrierEntity formerCarrier) {
        if (!applyBlastImpulse(blastPos, power, 1.0F, 1.0F)) {
            return false;
        }
        lastLaunchTick = level().getGameTime();
        triedHeadTargets.clear();
        recentImpactHits.clear();
        setInverted(true);
        lastLauncher = launcher != null ? launcher.getUUID() : null;

        if (level() instanceof ServerLevel server) {
            server.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_LAND,
                    SoundSource.BLOCKS, 0.9F, 1.3F);

            launchRidersOnTop(server, getDeltaMovement(), formerCarrier);
        }
        return true;
    }

    private void launchRidersOnTop(ServerLevel server, Vec3 launchVel, @Nullable FireworkCarrierEntity formerCarrier) {
        AABB riderBox = getBoundingBox().inflate(0.2, 0.0, 0.2).expandTowards(0.0, 0.65, 0.0);
        List<Entity> riders = server.getEntities(this, riderBox,
                entity -> entity.isAlive() && !entity.isSpectator()
                        && (formerCarrier == null || !entity.isPassengerOfSameVehicle(formerCarrier)));
        double riderY = Math.max(launchVel.y, 0.85);
        for (Entity rider : riders) {
            rider.setDeltaMovement(launchVel.x * 0.85, riderY, launchVel.z * 0.85);
            rider.setOnGround(false);
            rider.hurtMarked = true;
        }
    }

    @Override
    protected void onPhysicsImpact(Vec3 oldVel, Vec3 newVel, boolean hitGround, boolean hitWall) {
        playBounceClang(0.45F, 1.45F);
    }

    @Override
    public void tick() {
        Level startLevel = level();
        AABB start = startLevel instanceof ServerLevel && !skipsFreePropPhysics() && shouldSimulatePhysics()
                ? getBoundingBox() : null;
        super.tick();
        if (!(level() instanceof ServerLevel server) || isRemoved() || skipsFreePropPhysics()) {
            return;
        }

        Vec3 impactVelocity = getDeltaMovement();
        List<LivingEntity> impactTargets = findImpactTargets(server, impactVelocity);
        AABB end = getBoundingBox();
        long launchTick = lastLaunchTick;
        if (start != null && startLevel == server && end.minY < start.minY
                && BasinHeadLandingEvents.queue(server, start, end, candidates -> {
                    if (isRemoved() || level() != server || skipsFreePropPhysics() || launchTick != lastLaunchTick) {
                        return;
                    }
                    if (!end.equals(getBoundingBox()) || !tryEquipHead(server, candidates)) {
                        handleFlyingImpacts(server, impactVelocity, impactTargets);
                    }
                })) {
            return;
        }

        handleFlyingImpacts(server, impactVelocity, impactTargets);
    }

    private void playBounceClang(float volume, float pitch) {
        if (level() instanceof ServerLevel server) {
            server.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_LAND,
                    SoundSource.BLOCKS, volume, pitch);
        }
    }

    private boolean tryEquipHead(ServerLevel server, List<ServerPlayer> candidates) {
        for (ServerPlayer target : candidates) {
            if (target.level() == server && target.isAlive() && !target.isSpectator()
                    && target.getItemBySlot(EquipmentSlot.HEAD).isEmpty()
                    && triedHeadTargets.add(target.getUUID()) && random.nextFloat() < FALL_HEAD_CHANCE) {
                equipOntoHead(server, target);
                return true;
            }
        }

        return false;
    }

    private List<LivingEntity> findImpactTargets(ServerLevel server, Vec3 velocity) {
        if (!isAirborne() || onGround() || velocity.lengthSqr() <= IMPACT_SPEED_SQR_THRESHOLD) {
            return List.of();
        }
        return server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.15),
                entity -> entity.isAlive() && !entity.isSpectator());
    }

    private void handleFlyingImpacts(ServerLevel server, Vec3 vel, List<LivingEntity> targets) {
        if (targets.isEmpty()) {
            return;
        }

        long now = server.getGameTime();
        double speed = vel.length();
        float damage = Mth.lerp(Mth.clamp((float) ((speed - 0.28) / 0.92), 0.0F, 1.0F), 2.0F, 4.0F);
        for (LivingEntity target : targets) {
            if (target.level() != server || !target.isAlive() || target.isSpectator()) {
                continue;
            }
            if (lastLauncher != null && lastLauncher.equals(target.getUUID())
                    && now - lastLaunchTick < LAUNCHER_GRACE_TICKS) {
                continue;
            }
            Long lastHit = recentImpactHits.get(target.getUUID());
            if (lastHit != null && now - lastHit < IMPACT_HIT_COOLDOWN_TICKS) {
                continue;
            }
            recentImpactHits.put(target.getUUID(), now);
            target.hurt(damageSources().flyIntoWall(), damage);
            target.push(vel.x * 0.35, 0.18, vel.z * 0.35);
            target.hurtMarked = true;
            playBounceClang(0.55F, 1.55F);
        }
    }

    private void equipOntoHead(ServerLevel server, ServerPlayer target) {
        ItemStack helmet = isBucket() ? new ItemStack(Items.BUCKET) : new ItemStack(ModItems.IRON_BASIN.get());
        target.setItemSlot(EquipmentSlot.HEAD, helmet);
        server.playSound(null, target.getX(), target.getY() + target.getEyeHeight(), target.getZ(),
                SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.7F, 1.6F);

        ModCriteriaTriggers.BASIN_HEAD.get().trigger(target);
        if (lastLauncher != null && !lastLauncher.equals(target.getUUID())) {
            Entity launcherEntity = server.getEntity(lastLauncher);
            if (launcherEntity instanceof ServerPlayer launcherPlayer) {
                ModCriteriaTriggers.BASIN_HEAD.get().trigger(launcherPlayer);
            }
        }

        discard();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!player.getItemInHand(hand).isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level() instanceof ServerLevel server) {
            collectToPlayer(server, player);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source)) {
            return false;
        }
        if (level() instanceof ServerLevel server) {
            Player attacker = source.getEntity() instanceof Player player ? player : null;
            collectToPlayer(server, attacker);
        }
        return true;
    }

    private void collectToPlayer(ServerLevel server, @Nullable Player player) {
        server.playSound(null, getX(), getY(), getZ(), SoundEvents.LANTERN_BREAK,
                SoundSource.BLOCKS, 0.7F, 1.1F);
        if (player == null || !player.getAbilities().instabuild) {
            ItemStack stack = isBucket() ? new ItemStack(Items.BUCKET) : new ItemStack(ModItems.IRON_BASIN.get());
            if (player == null || !player.getInventory().add(stack)) {
                spawnAtLocation(stack);
            }
        }
        discard();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setBucket(tag.getBoolean(IS_BUCKET_TAG));
        setInverted(tag.getBoolean(INVERTED_TAG));
        lastLauncher = tag.hasUUID(LAST_LAUNCHER_TAG) ? tag.getUUID(LAST_LAUNCHER_TAG) : null;
        triedHeadTargets.clear();
        for (Tag entry : tag.getList(TRIED_HEAD_TARGETS_TAG, Tag.TAG_INT_ARRAY)) {
            if (entry instanceof IntArrayTag uuid && uuid.size() == 4) {
                triedHeadTargets.add(NbtUtils.loadUUID(uuid));
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean(IS_BUCKET_TAG, isBucket());
        tag.putBoolean(INVERTED_TAG, isInverted());
        if (lastLauncher != null) {
            tag.putUUID(LAST_LAUNCHER_TAG, lastLauncher);
        }
        if (!triedHeadTargets.isEmpty()) {
            ListTag targets = new ListTag();
            for (UUID target : triedHeadTargets) {
                targets.add(NbtUtils.createUUID(target));
            }
            tag.put(TRIED_HEAD_TARGETS_TAG, targets);
        }
    }
}
