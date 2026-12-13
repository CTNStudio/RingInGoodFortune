package top.ctnstudio.ringingoodfortune.common.entity.firework;

import top.ctnstudio.ringingoodfortune.registry.ModSounds;
import top.ctnstudio.ringingoodfortune.mixin.entity.FireworkRocketInvoker;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import top.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import net.minecraft.world.item.Items;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;
import top.ctnstudio.ringingoodfortune.registry.ModBlocks;
import top.ctnstudio.ringingoodfortune.registry.ModItems;
import top.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;
import top.ctnstudio.ringingoodfortune.util.entity.PropInteractionUtil;
import top.ctnstudio.ringingoodfortune.util.firecracker.FireworkFlightUtil;
import top.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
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

public class FestivalFireworkEntity extends FireworkCarrierEntity implements GeoEntity {
	public static final int DEFAULT_FUSE_TICKS = 16;
	public static final int MAX_FLIGHT_TICKS = 36;
	private static final double LAUNCH_SPEED = 0.72;
	private static final double ACCELERATION = 0.035;
	private static final double MAX_SPEED = 1.25;
	private static final double RENDER_DISTANCE_SQR = 16384.0;
	private static final String IGNITED_TAG = "Ignited";
	private static final String FUSE_TICKS_TAG = "FuseTicks";
	private static final String FLIGHT_TICKS_TAG = "FlightTicks";
	private static final String OWNER_TAG = "Owner";
	private static final EntityDataAccessor<Boolean> IGNITED = SynchedEntityData.defineId(
			FestivalFireworkEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> FUSE_TICKS = SynchedEntityData.defineId(
			FestivalFireworkEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> FLIGHT_TICKS = SynchedEntityData.defineId(
			FestivalFireworkEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache(this);
	@Nullable
	private UUID ownerUuid;

	public FestivalFireworkEntity(EntityType<? extends FestivalFireworkEntity> type, Level level) {
		super(type, level);
	}

	public boolean isRocket() {
		return getType() == ModEntityTypes.FIREWORK_ROCKET.get();
	}

	public boolean isIgnited() {
		return entityData.get(IGNITED);
	}

	public void setIgnited(boolean ignited) {
		entityData.set(IGNITED, ignited);
	}

	@Override
	protected void clearBurningFuse() {
		setIgnited(false);
		setFuseTicks(0);
		ownerUuid = null;
	}

	public void ignite(@Nullable UUID owner) {
		freezePhysicsRotation();
		this.ownerUuid = owner;
		setIgnited(true);
		resetFuseExposure();
		setFuseTicks(DEFAULT_FUSE_TICKS);
		setFlightTicks(0);
		claimBasin();
	}

	@Override
	public void armChainFuse(ServerLevel server, @Nullable UUID owner, long deadline) {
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
		armChainDetonation(deadline);
	}

	public int getFuseTicks() {
		return entityData.get(FUSE_TICKS);
	}

	public void setFuseTicks(int fuseTicks) {
		entityData.set(FUSE_TICKS, Math.max(0, fuseTicks));
	}

	@Override
	public int getFlightTicks() {
		return entityData.get(FLIGHT_TICKS);
	}

	public void setFlightTicks(int flightTicks) {
		entityData.set(FLIGHT_TICKS, Math.max(0, flightTicks));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(IGNITED, true);
		builder.define(FUSE_TICKS, DEFAULT_FUSE_TICKS);
		builder.define(FLIGHT_TICKS, 0);
	}

	@Override
	protected boolean shouldSimulatePhysics() {
		return !isIgnited() || getFuseTicks() > 0;
	}

	@Override
	public boolean participatesInObbContact() {
		return shouldSimulatePhysics() && super.participatesInObbContact();
	}

	@Override
	public boolean isPickable() {
		return !isIgnited() && super.isPickable();
	}

	@Override
	public boolean shouldRenderAtSqrDistance(double distance) {
		return distance < RENDER_DISTANCE_SQR;
	}

	@Override
	public ItemStack getPickResult() {
		return recoverCoating(new ItemStack(isRocket() ? Items.FIREWORK_ROCKET : ModItems.FESTIVAL_FIREWORK.get()));
	}

	@Override
	public @NotNull InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand, Vec3 hitPosition) {
		if (isIgnited()) {
			return InteractionResult.PASS;
		}
		InteractionResult waxing = tryInteractWaxing(player, hand);
		if (waxing.consumesAction()) {
			return waxing;
		}
		ItemStack stack = player.getItemInHand(hand);
		if (FuseIgnitionUtil.isIgniter(stack)) {
			if (level() instanceof ServerLevel server) {
				ignite(player.getUUID());
				FuseIgnitionUtil.consumeIgniter(player, hand, stack);
				ModSounds.ignite(server, this);
			}
			return InteractionResult.SUCCESS;
		}
		if (PropInteractionUtil.hasPendingOffhandIgnition(player, hand)) {
			return InteractionResult.PASS;
		}
		return PropInteractionUtil.recover(this, player, hand, recoverCoating(new ItemStack(isRocket() ? Items.FIREWORK_ROCKET : ModItems.FESTIVAL_FIREWORK.get())),
				SoundEvents.BAMBOO_BREAK, 0.7F, 1.0F);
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
		if (!isIgnited() && !isAirborne()) {
			PropInteractionUtil.breakByPlayer(this, player, recoverCoating(new ItemStack(isRocket() ? Items.FIREWORK_ROCKET : ModItems.FESTIVAL_FIREWORK.get())),
					ModBlocks.FESTIVAL_FIREWORK.get().defaultBlockState(), SoundEvents.BAMBOO_BREAK, 0.7F, 1.0F);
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
				ModSounds.ignite(server, this);
			}
		}
		if (!isIgnited()) {
			return;
		}

		int fuse = getFuseTicks();
		if (fuse > 0) {
			if (level().isClientSide()) {
				spawnFuseSparks();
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
			spawnFlightTrail();
			return;
		}

		if (level() instanceof ServerLevel server) {
			setDeltaMovement(FireworkFlightUtil.accelerate(flightDirection(), getDeltaMovement(), ACCELERATION, MAX_SPEED));
			boolean caughtBasin = moveInFlight(server, getDeltaMovement());
			int nextFlight = getFlightTicks() + 1;
			setFlightTicks(nextFlight);
			int maxFlight = MAX_FLIGHT_TICKS + flightDurationBonusTicks(10);
			if (nextFlight >= maxFlight || (!isRocket() && !caughtBasin && (horizontalCollision || verticalCollision))) {
				explode(server);
			}
		}
	}

	private void launch(ServerLevel server) {
		sendLaunchVisual(server, position());
		detachGlue();
		setDeltaMovement(flightDirection().scale(LAUNCH_SPEED));
		this.needsSync = true;
		this.hurtMarked = true;
		server.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH,
				SoundSource.AMBIENT, 3.0F, 1.0F);
	}

	public void detonateNow(ServerLevel server, @Nullable UUID owner) {
		if (owner != null) {
			this.ownerUuid = owner;
		}
		explode(server);
	}

	private void explode(ServerLevel server) {
		if (isRocket()) {
			ItemStack payload = recoverCoating(new ItemStack(Items.FIREWORK_ROCKET));
			var owner = ownerUuid == null ? null : server.getEntity(ownerUuid);
			var rocket = new FireworkRocketEntity(server, owner, getX(), getY(), getZ(), payload);
			rocket.setDeltaMovement(getDeltaMovement());
			if (server.addFreshEntity(rocket)) {
				((FireworkRocketInvoker) rocket).ringInGoodFortune$burst(server);
			}
			discard();
			return;
		}
		Vec3 pos = position();
		server.playSound(null, pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST,
				SoundSource.AMBIENT, 4.0F, 0.95F + random.nextFloat() * 0.1F);
		server.playSound(null, pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_TWINKLE,
				SoundSource.AMBIENT, 3.0F, 1.1F);

		sendBurstVisual(server, pos, false);

		FirecrackerExplosion.burst(server, pos, this, ownerUuid, FirecrackerExplosion.DAMAGE_HEAVY);
		discard();
	}

	private void spawnFuseSparks() {
		Vec3 mouth = barrelPoint(0.65);
		Vec3 axis = flightDirection();
		addLocalParticle(ParticleTypes.FLAME, mouth, axis.scale(0.05 + random.nextDouble() * 0.04));
		if (tickCount % 2 == 0) {
			addLocalParticle(ParticleTypes.SMOKE, mouth, axis.scale(0.04));
		}
	}

	private void spawnFlightTrail() {
		Vec3 bottom = barrelPoint(-0.04);
		Vec3 axis = flightDirection();
		Vec3 exhaust = FireworkFlightUtil.exhaust(axis, 0.32);
		for (int i = 0; i < 2; i++) {
			addLocalParticle(ParticleTypes.FIREWORK, bottom, exhaust.add(exhaustSpread(0.025)));
		}
	}

	@Override
	protected void readAdditionalSaveData(ValueInput values) {
		super.readAdditionalSaveData(values);
		CompoundTag tag = values.read("festival_firework_entity", CompoundTag.CODEC).orElseGet(CompoundTag::new);
		setIgnited(!tag.contains(IGNITED_TAG) || tag.getBooleanOr(IGNITED_TAG, false));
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
		values.store("festival_firework_entity", CompoundTag.CODEC, tag);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animatableCache;
	}
}
