package top.ctnstudio.yearecho.common.entity.firework;

import top.ctnstudio.yearecho.server.firecracker.PyroProgress;
import top.ctnstudio.yearecho.registry.ModSounds;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;
import top.ctnstudio.yearecho.registry.ModBlocks;
import top.ctnstudio.yearecho.util.entity.PropInteractionUtil;
import top.ctnstudio.yearecho.util.firecracker.FuseIgnitionUtil;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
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

public class LargeFireworkTubeEntity extends FireworkCarrierEntity implements GeoEntity {
	public static final int DEFAULT_FUSE_TICKS = 20;
	private static final double RENDER_DISTANCE_SQR = 16384.0;
	private static final String IGNITED_TAG = "Ignited";
	private static final String FUSE_TICKS_TAG = "FuseTicks";
	private static final String FLIGHT_TICKS_TAG = "FlightTicks";
	private static final String OWNER_TAG = "Owner";
	private static final EntityDataAccessor<Boolean> IGNITED = SynchedEntityData.defineId(
			LargeFireworkTubeEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> FUSE_TICKS = SynchedEntityData.defineId(
			LargeFireworkTubeEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> FLIGHT_TICKS = SynchedEntityData.defineId(
			LargeFireworkTubeEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache(this);
	@Nullable
	private UUID ownerUuid;

	public LargeFireworkTubeEntity(EntityType<? extends LargeFireworkTubeEntity> type, Level level) {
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

	@Override
	public int getFlightTicks() {
		return entityData.get(FLIGHT_TICKS);
	}

	public void setFlightTicks(int flightTicks) {
		entityData.set(FLIGHT_TICKS, Math.max(0, flightTicks));
	}

	public void ignite(@Nullable UUID owner) {
		if (isSpentTube()) return;
		freezePhysicsRotation();
		this.ownerUuid = owner;
		entityData.set(IGNITED, true);
		resetFuseExposure();
		PyroProgress.entityLit(this, owner);
		setFuseTicks(delay(DEFAULT_FUSE_TICKS));
		setFlightTicks(0);
	}

	@Override
	public void armChainFuse(ServerLevel server, @Nullable UUID owner, long deadline) {
		if (isRemoved() || isSpentTube()) {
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

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(IGNITED, false);
		builder.define(FUSE_TICKS, 0);
		builder.define(FLIGHT_TICKS, 0);
	}

	@Override
	protected boolean shouldSimulatePhysics() {
		return !mounted() && !isIgnited();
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
		return recoveryStack();
	}

	@Override
	public @NotNull InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand, Vec3 hitPosition) {
		if (mounted() && player.getItemInHand(hand).isEmpty() && adjustRack(player, hand, recoveryStack())) return InteractionResult.SUCCESS;
		InteractionResult waxing = tryInteractWaxing(player, hand);
		if (waxing.consumesAction()) {
			return waxing;
		}
		ItemStack stack = player.getItemInHand(hand);
		if (FuseIgnitionUtil.isIgniter(stack)) {
			if (isSpentTube()) return InteractionResult.PASS;
			if (isIgnited()) {
				return InteractionResult.PASS;
			}
			if (level() instanceof ServerLevel server) {
				ignite(player.getUUID());
				FuseIgnitionUtil.consumeIgniter(player, hand, stack);
				ModSounds.ignite(server, this);
			}
			return InteractionResult.SUCCESS;
		}

		if (!isIgnited() && PropInteractionUtil.hasPendingOffhandIgnition(player, hand)) {
			return InteractionResult.PASS;
		}

		if (!isIgnited() && getPassengers().isEmpty() && PropInteractionUtil.canRecover(player, hand)) {
			return PropInteractionUtil.recover(this, player, hand, recoveryStack(),
					SoundEvents.BAMBOO_BREAK, 0.8F, 0.9F);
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
			PropInteractionUtil.breakByPlayer(this, player, recoveryStack(),
					ModBlocks.FIREWORK_TUBE_LARGE.get().defaultBlockState(), SoundEvents.BAMBOO_BREAK, 0.8F, 0.9F);
		}
		return true;
	}

	@Override
	protected void afterPhysicsTick() {
		super.afterPhysicsTick();
		if (isRemoved() || isSpentTube()) return;
		if (level() instanceof ServerLevel server) {
			if (isChainDetonationDue(server) || FuseIgnitionUtil.isInLavaHazard(server, this)) {
				clearChainDetonation();
				if (!isIgnited()) ignite(ownerUuid);
				setFuseTicks(0);
			} else if (!isIgnited() && FuseIgnitionUtil.isTouchingFireHazard(server, this)) {
				ignite(ownerUuid);
				ModSounds.ignite(server, this);
			}
			if (isIgnited() && !isChainDetonationScheduled()) {
				if (getFuseTicks() > 0) setFuseTicks(getFuseTicks() - 1);
				if (getFuseTicks() == 0) advanceSalvo(server, ownerUuid);
			}
		}
	}

	public void detonateNow(ServerLevel server, @Nullable UUID owner) {
		if (isRemoved()) return;
		if (!isIgnited()) ignite(owner);
		setFuseTicks(0);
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
