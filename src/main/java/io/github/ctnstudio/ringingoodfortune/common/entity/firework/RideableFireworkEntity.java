package io.github.ctnstudio.ringingoodfortune.common.entity.firework;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;
import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import io.github.ctnstudio.ringingoodfortune.util.entity.PropInteractionUtil;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FireworkFlightUtil;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class RideableFireworkEntity extends FireworkCarrierEntity implements GeoEntity {
	public static final int DEFAULT_FUSE_TICKS = 20;
	public static final int MAX_FLIGHT_TICKS = 45;
	private static final double PASSENGER_OFFSET_Y = 0.95;
	private static final double LAUNCH_SPEED = 0.85;
	private static final double ACCELERATION = 0.03;
	private static final double MAX_SPEED = 1.45;
	private static final double RENDER_DISTANCE_SQR = 16384.0;
	private static final String IGNITED_TAG = "Ignited";
	private static final String FUSE_TICKS_TAG = "FuseTicks";
	private static final String FLIGHT_TICKS_TAG = "FlightTicks";
	private static final String OWNER_TAG = "Owner";
	private static final EntityDataAccessor<Boolean> IGNITED = SynchedEntityData.defineId(
			RideableFireworkEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> FUSE_TICKS = SynchedEntityData.defineId(
			RideableFireworkEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> FLIGHT_TICKS = SynchedEntityData.defineId(
			RideableFireworkEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache(this);
	@Nullable
	private UUID ownerUuid;

	public RideableFireworkEntity(EntityType<? extends RideableFireworkEntity> type, Level level) {
		super(type, level);
	}

	public boolean isIgnited() {
		return entityData.get(IGNITED);
	}

	@Override
	protected void clearBurningFuse() {
		entityData.set(IGNITED, false);
		setFuseTicks(0);
		ownerUuid = null;
	}

	public int getFuseTicks() {
		return entityData.get(FUSE_TICKS);
	}

	public void setFuseTicks(int fuseTicks) {
		entityData.set(FUSE_TICKS, Math.max(0, fuseTicks));
	}

	public int getFlightTicks() {
		return entityData.get(FLIGHT_TICKS);
	}

	public void setFlightTicks(int flightTicks) {
		entityData.set(FLIGHT_TICKS, Math.max(0, flightTicks));
	}

	public void ignite(@Nullable UUID owner) {
		freezePhysicsRotation();
		this.ownerUuid = owner;
		entityData.set(IGNITED, true);
		resetFuseExposure();
		setFuseTicks(DEFAULT_FUSE_TICKS);
		setFlightTicks(0);
		claimBasin();
	}

	public void igniteForChainDetonation(ServerLevel server, @Nullable UUID owner) {
		if (isRemoved()) {
			return;
		}
		if (!isIgnited()) {
			ignite(owner);
		} else {
			if (owner != null && ownerUuid == null) {
				ownerUuid = owner;
			}
			if (getFuseTicks() == 1) {
				setFuseTicks(2);
			}
		}
		armChainDetonation(server);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(IGNITED, false);
		builder.define(FUSE_TICKS, 0);
		builder.define(FLIGHT_TICKS, 0);
	}

	@Override
	protected boolean shouldSimulatePhysics() {
		return !isIgnited() || getFuseTicks() > 0;
	}

	@Override
	protected boolean canAddPassenger(@NotNull Entity passenger) {
		if (passenger instanceof FlyingBasinEntity) {
			return super.canAddPassenger(passenger);
		}
		return getPassengers().stream().allMatch(rider -> rider instanceof FlyingBasinEntity);
	}

	@Override
	public boolean canRiderInteract() {
		return true;
	}

	@Override
	protected @NotNull Vec3 getPassengerAttachmentPoint(
			@NotNull Entity entity,
			@NotNull EntityDimensions dimensions,
			float partialTick) {
		double pivot = EntityContactBoxes.pivotY(this);
		Vec3 localOffset = new Vec3(0.0, PASSENGER_OFFSET_Y - pivot, 0.0);
		return EntityContactBoxes.localToWorldVector(this, localOffset, partialTick)
				.add(0.0, pivot, 0.0);
	}

	@Override
	public boolean isPickable() {
		return super.isPickable();
	}

	@Override
	public boolean participatesInObbContact() {
		return shouldSimulatePhysics() && super.participatesInObbContact();
	}

	@Override
	public boolean shouldRenderAtSqrDistance(double distance) {
		return distance < RENDER_DISTANCE_SQR;
	}

	@Override
	public ItemStack getPickResult() {
		return recoverCoating(new ItemStack(ModBlocks.BIG_FIREWORK.get()));
	}

	@Override
	public @NotNull InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand, Vec3 hitPosition) {
		InteractionResult waxing = tryInteractWaxing(player, hand);
		if (waxing.consumesAction()) {
			return waxing;
		}
		ItemStack stack = player.getItemInHand(hand);
		if (FuseIgnitionUtil.isIgniter(stack)) {
			if (isIgnited()) {
				return InteractionResult.PASS;
			}
			if (level() instanceof ServerLevel server) {
				ignite(player.getUUID());
				FuseIgnitionUtil.consumeIgniter(player, hand, stack);
				server.playSound(null, getX(), getY(), getZ(), SoundEvents.TNT_PRIMED,
						SoundSource.BLOCKS, 1.0F, 1.0F);
			}
			return InteractionResult.SUCCESS;
		}

		if (!isIgnited() && PropInteractionUtil.hasPendingOffhandIgnition(player, hand)) {
			return InteractionResult.PASS;
		}

		if (!isIgnited() && getPassengers().isEmpty() && PropInteractionUtil.canRecover(player, hand)) {
			return PropInteractionUtil.recover(this, player, hand, recoverCoating(new ItemStack(ModBlocks.BIG_FIREWORK.get())),
					SoundEvents.BAMBOO_BREAK, 0.8F, 0.9F);
		}

		if (!isIgnited() && !player.isShiftKeyDown() && PropInteractionUtil.hasEmptyInteractionHand(player, hand)
				&& !player.isPassengerOfSameVehicle(this) && canAddPassenger(player)) {
			if (!level().isClientSide()) {
				player.startRiding(this);
			}
			return InteractionResult.SUCCESS;
		}

		return InteractionResult.PASS;
	}

	@Override
	public boolean hurtServer(ServerLevel damageLevel, @NotNull DamageSource source, float amount) {
		return false;
	}

	@Override
	public boolean skipAttackInteraction(@NotNull Entity attacker) {
		if (!(attacker instanceof Player player)) {
			return super.skipAttackInteraction(attacker);
		}
		if (!isIgnited() && !isAirborne() && getPassengers().isEmpty()) {
			PropInteractionUtil.breakByPlayer(this, player, recoverCoating(new ItemStack(ModBlocks.BIG_FIREWORK.get())),
					ModBlocks.BIG_FIREWORK.get().defaultBlockState(), SoundEvents.BAMBOO_BREAK, 0.8F, 0.9F);
		}
		return true;
	}

	@Override
	public void tick() {
		super.tick();
		if (isRemoved()) {
			return;
		}
		if (level() instanceof ServerLevel server) {
			if (FuseIgnitionUtil.isInLavaHazard(server, this)) {
				explode(server);
				return;
			}
			if (isChainDetonationDue(server)) {
				clearChainDetonation();
				detonateNow(server, ownerUuid);
				return;
			}
			if (isChainDetonationScheduled()) {
				return;
			}
			if (!isIgnited() && FuseIgnitionUtil.isTouchingFireHazard(server, this)) {
				ignite(ownerUuid);
				server.playSound(null, getX(), getY(), getZ(), SoundEvents.TNT_PRIMED,
						SoundSource.BLOCKS, 1.0F, 1.0F);
			}
		}

		if (!isIgnited()) {
			return;
		}

		int fuse = getFuseTicks();
		if (fuse > 0) {
			if (level().isClientSide()) {
				spawnCountdownSparks();
			} else if (level() instanceof ServerLevel server) {
				int nextFuse = fuse - 1;
				setFuseTicks(nextFuse);
				if (nextFuse == 0) {
					launch(server);
				}
			}
			return;
		}

		if (level().isClientSide()) {
			spawnFlightExhaust();
			return;
		}

		if (level() instanceof ServerLevel server) {
			setDeltaMovement(FireworkFlightUtil.accelerate(flightDirection(), getDeltaMovement(), ACCELERATION, MAX_SPEED));
			boolean caughtBasin = moveInFlight(server, getDeltaMovement());
			int nextFlight = getFlightTicks() + 1;
			setFlightTicks(nextFlight);
			int maxFlight = MAX_FLIGHT_TICKS + flightDurationBonusTicks(12);
			if (nextFlight >= maxFlight || ((horizontalCollision || verticalCollision) && !caughtBasin)) {
				explode(server);
			}
		}
	}

	private void launch(ServerLevel server) {
		detachGlue();
		setDeltaMovement(flightDirection().scale(LAUNCH_SPEED));
		this.needsSync = true;
		this.hurtMarked = true;
		server.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH,
				SoundSource.AMBIENT, 3.5F, 0.85F);
	}

	public void detonateNow(ServerLevel server, @Nullable UUID owner) {
		if (owner != null) {
			this.ownerUuid = owner;
		}
		explode(server);
	}

	private void explode(ServerLevel server) {
		Vec3 pos = position();
		server.playSound(null, pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST,
				SoundSource.AMBIENT, 5.0F, 0.9F);
		server.playSound(null, pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_TWINKLE,
				SoundSource.AMBIENT, 4.0F, 1.0F);

		sendBurstVisual(server, barrelPoint(0.5), true);

		FirecrackerExplosion.burst(server, pos, this, ownerUuid, FirecrackerExplosion.DAMAGE_PEAK);
		for (Entity passenger : getPassengers()) {
			if (passenger instanceof ServerPlayer serverPlayer) {
				ModCriteriaTriggers.SKY_RIDER.get().trigger(serverPlayer);
			}
		}
		ejectPassengers();
		discard();
	}

	private void spawnCountdownSparks() {
		Vec3 bottom = barrelPoint(0.1);
		Vec3 axis = flightDirection();
		for (int i = 0; i < 3; i++) {
			Vec3 offset = EntityContactBoxes.localToWorldVector(this,
					new Vec3((random.nextDouble() - 0.5) * 0.4, 0.0, (random.nextDouble() - 0.5) * 0.4), 1.0F);
			addLocalParticle(ParticleTypes.FLAME, bottom.add(offset), axis.scale(0.05 + random.nextDouble() * 0.06)
					.add(offset.scale(0.18)));
		}
		addLocalParticle(ParticleTypes.SMOKE, bottom, axis.scale(0.05));
		if (tickCount % 2 == 0) {
			addLocalParticle(ParticleTypes.FIREWORK, barrelPoint(0.95), axis.scale(0.12));
		}
	}

	private void spawnFlightExhaust() {
		Vec3 bottom = barrelPoint(-0.06);
		Vec3 axis = flightDirection();
		Vec3 exhaust = FireworkFlightUtil.exhaust(axis, 0.43);
		for (int i = 0; i < 4; i++) {
			addLocalParticle(ParticleTypes.FIREWORK, bottom, exhaust.add(exhaustSpread(0.04)));
		}
		for (int i = 0; i < 2; i++) {
			addLocalParticle(ParticleTypes.FLAME, bottom, FireworkFlightUtil.exhaust(axis, 0.25));
		}
		addLocalParticle(ParticleTypes.LARGE_SMOKE, bottom, FireworkFlightUtil.exhaust(axis, 0.15));
	}

	@Override
	protected void readAdditionalSaveData(ValueInput values) {
		super.readAdditionalSaveData(values);
		CompoundTag tag = values.read("rideable_firework_entity", CompoundTag.CODEC).orElseGet(CompoundTag::new);
		entityData.set(IGNITED, tag.getBooleanOr(IGNITED_TAG, false));
		setFuseTicks(tag.getIntOr(FUSE_TICKS_TAG, 0));
		setFlightTicks(tag.getIntOr(FLIGHT_TICKS_TAG, 0));
		ownerUuid = tag.read(OWNER_TAG, UUIDUtil.CODEC).orElse(null);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput values) {
		super.addAdditionalSaveData(values);
		CompoundTag tag = new CompoundTag();
		tag.putBoolean(IGNITED_TAG, isIgnited());
		tag.putInt(FUSE_TICKS_TAG, getFuseTicks());
		tag.putInt(FLIGHT_TICKS_TAG, getFlightTicks());
		if (ownerUuid != null) {
			tag.store(OWNER_TAG, UUIDUtil.CODEC, ownerUuid);
		}
		values.store("rideable_firework_entity", CompoundTag.CODEC, tag);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animatableCache;
	}
}
