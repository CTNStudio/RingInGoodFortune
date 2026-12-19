package top.ctnstudio.yearecho.common.entity.firework;

import top.ctnstudio.yearecho.common.resource.FireworkLocators;
import net.minecraft.world.item.Items;
import top.ctnstudio.yearecho.registry.ModItems;
import java.util.UUID;
import org.joml.Quaternionf;
import net.minecraft.server.level.ServerPlayer;
import top.ctnstudio.yearecho.common.firework.ShowItems;
import top.ctnstudio.yearecho.api.firework.FireworkProgram;
import top.ctnstudio.yearecho.registry.ModCriteriaTriggers;
import top.ctnstudio.yearecho.registry.ModBlocks;
import top.ctnstudio.yearecho.network.clientbound.FirecrackerBurstPayload;
import top.ctnstudio.yearecho.api.firecracker.ChainIgnitable;
import top.ctnstudio.yearecho.common.entity.firecracker.FlyingBasinEntity;
import top.ctnstudio.yearecho.common.entity.physics.PhysicsPropEntity;
import top.ctnstudio.yearecho.common.gameplay.firecracker.fuse.FuseState;
import top.ctnstudio.yearecho.events.BasinHeadLandingEvents;
import top.ctnstudio.yearecho.events.EntityMotionEvents;
import top.ctnstudio.yearecho.network.clientbound.FireworkBurstPayload;
import top.ctnstudio.yearecho.registry.ModDataComponents;
import top.ctnstudio.yearecho.server.firecracker.FuseExposure;
import top.ctnstudio.yearecho.util.collision.EntityContactBoxes;
import top.ctnstudio.yearecho.util.collision.OrientedBox;
import top.ctnstudio.yearecho.util.entity.BasinHeadLandingUtil;
import top.ctnstudio.yearecho.util.entity.PropInteractionUtil;
import top.ctnstudio.yearecho.util.firecracker.FireworkFlightUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

public abstract class FireworkCarrierEntity extends PhysicsPropEntity implements ChainIgnitable {
	private static final EntityDataAccessor<Boolean> RACKED = SynchedEntityData.defineId(FireworkCarrierEntity.class, EntityDataSerializers.BOOLEAN);
	private BlockPos rack;
	private static final EntityDataAccessor<ItemStack> LOAD = SynchedEntityData.defineId(FireworkCarrierEntity.class, EntityDataSerializers.ITEM_STACK);
	private static final EntityDataAccessor<Integer> FIRED = SynchedEntityData.defineId(FireworkCarrierEntity.class, EntityDataSerializers.INT);
	private FireworkProgram program;
	private int waitTicks;

	public final boolean onRack(BlockPos pos) {
		return pos.equals(rack);
	}

	public final boolean mounted() {
		return entityData.get(RACKED);
	}

	public final boolean isSalvo() {
		return salvoCapacity() > 0;
	}

	private int salvoCapacity() {
		if (this instanceof LargeFireworkTubeEntity) return 8;
		if (this instanceof FireworkTubeEntity tube && !tube.isRocket()) return tube.isLongTube() ? 6 : 4;
		return 0;
	}

	public final boolean isSpentTube() {
		int capacity = salvoCapacity();
		return capacity > 0 && entityData.get(FIRED) >= capacity;
	}

	public final void loadProgram(ItemStack stack) {
		entityData.set(LOAD, stack.copyWithCount(1));
		entityData.set(FIRED, ShowItems.progress(stack));
		program = FireworkProgram.decode(ShowItems.data(stack));
		inheritedFireworks = ShowItems.inherited(stack);
	}

	protected final @Nullable FireworkProgram.Shot rocketShot() {
		return program == null ? null : program.shot(0);
	}

	protected final void releaseRack() {
		rack = null;
		entityData.set(RACKED, false);
		wakePhysics();
	}

	protected final int delay(int fallback) {
		return program == null ? fallback : program.fuse();
	}

	public final void mount(BlockPos pos, Vec3 direction) {
		rack = pos.immutable();
		entityData.set(RACKED, true);
		setDeltaMovement(Vec3.ZERO);
		setAirborne(false);
		Vec3 normal = direction.lengthSqr() < 1.0E-6 ? new Vec3(0, 1, 0) : direction.normalize();
		setPhysicsRotation(new Quaternionf().rotationTo(0, 1, 0, (float)normal.x, (float)normal.y, (float)normal.z));
		double pivot = EntityContactBoxes.pivotY(this);
		setPos(pos.getCenter().add(0, 0.15 - pivot, 0).add(normal.scale(pivot)));
	}

	protected final boolean adjustRack(Player player, InteractionHand hand, ItemStack load) {
		if (!mounted() || isIgnited() || !player.getItemInHand(hand).isEmpty()) return false;
		if (hand != InteractionHand.MAIN_HAND) return true;
		if (rack != null && level() instanceof ServerLevel && player.mayBuild() && !player.isSpectator()) {
			if (player.isShiftKeyDown()) {
				mount(rack, player.getEyePosition().subtract(rack.getCenter().add(0, 0.15, 0)));
			} else {
				if (!player.getAbilities().instabuild && !player.getInventory().add(load)) player.drop(load, false);
				discard();
			}
		}
		return true;
	}

	protected final void advanceSalvo(ServerLevel server, UUID owner) {
		if (waitTicks > 0 && --waitTicks > 0) return;
		int capacity = salvoCapacity();
		int fired = entityData.get(FIRED);
		if (fired >= capacity) return;
		Entity source = owner == null ? null : server.getEntity(owner);
		String model = capacity == 8 ? "firework_tube_large"
				: capacity == 6 ? "firework_tube_long" : "firework_tube_normal";
		Vec3 local = FireworkLocators.launch(model, getUUID(), fired);
		Vec3 origin = EntityContactBoxes.localToWorldPosition(this, local, 1.0F);
		if (!ShowItems.launch(server, source, origin, flightDirection(), inheritedFireworks, program, fired,
				null, this, fired + 1 == capacity)) {
			waitTicks = salvoInterval();
			return;
		}
		entityData.set(FIRED, ++fired);
		if (fired == capacity) {
			if (capacity == 8 && source instanceof ServerPlayer player) ModCriteriaTriggers.SKY_RIDER.get().trigger(player);
			waitTicks = 0;
			clearChainDetonation();
			clearBurningFuse();
		} else {
			waitTicks = salvoInterval();
		}
	}

	private int salvoInterval() {
		return program == null ? FireworkProgram.DEFAULT_INTERVAL : program.interval();
	}

	private static final double CONTACT_MARGIN = 0.1;
	private static final double MOUTH_CONTACT_DEPTH = 0.04;
	private static final String FUSE_EXPOSED_TAG = "FuseEnvironmentExposed";
	private static final String FIREWORKS_TAG = "InheritedFireworks";
	private static final long UNSET_CHAIN_DETONATE_TICK = Long.MIN_VALUE;
	private static final String CHAIN_DETONATE_TICK_TAG = "ChainDetonateTick";
	private static final EntityDataAccessor<Boolean> WATERPROOF =
			SynchedEntityData.defineId(FireworkCarrierEntity.class, EntityDataSerializers.BOOLEAN);
	private boolean fuseEnvironmentExposed;
	private long chainDetonateTick = UNSET_CHAIN_DETONATE_TICK;
	private @Nullable Fireworks inheritedFireworks;
	private @Nullable FlyingBasinEntity supportedBasin;
	private int customTntSourceId;
	private long customTntImpulseTick = Long.MIN_VALUE;

	protected FireworkCarrierEntity(EntityType<? extends FireworkCarrierEntity> type, Level level) {
		super(type, level);
	}

	private static Vec3 mouthCenter(OrientedBox carrier) {
		return carrier.center().add(carrier.axisY().scale(carrier.halfExtents().y));
	}

	private static OrientedBox mouthZone(OrientedBox carrier) {
		Vec3 half = carrier.halfExtents();
		Vec3 center = mouthCenter(carrier).add(carrier.axisY().scale((CONTACT_MARGIN - MOUTH_CONTACT_DEPTH) * 0.5));
		return new OrientedBox(center,
				new Vec3(half.x - 0.05, (CONTACT_MARGIN + MOUTH_CONTACT_DEPTH) * 0.5, half.z - 0.05),
				carrier.axisX(), carrier.axisY(), carrier.axisZ());
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(WATERPROOF, false);
		builder.define(RACKED, false);
		builder.define(LOAD, ItemStack.EMPTY);
		builder.define(FIRED, 0);
	}

	public abstract boolean isIgnited();

	public abstract int getFuseTicks();

	public abstract int getFlightTicks();

	public final boolean isWaterproof() {
		return entityData.get(WATERPROOF);
	}

	public final void setWaterproof(boolean waterproof) {
		entityData.set(WATERPROOF, waterproof);
	}

	protected final InteractionResult tryInteractWaxing(Player player, InteractionHand hand) {
		if (isIgnited()) {
			return InteractionResult.PASS;
		}
		return PropInteractionUtil.tryWaxOrUnwax(this, player, hand, isWaterproof(), this::setWaterproof);
	}

	public final @Nullable Fireworks getFireworks() {
		return inheritedFireworks;
	}

	public final void setFireworks(@Nullable Fireworks fireworks) {
		this.inheritedFireworks = fireworks;
		ItemStack stack = baseStack();
		if (fireworks == null) stack.remove(DataComponents.FIREWORKS);
		else stack.set(DataComponents.FIREWORKS, fireworks);
		entityData.set(LOAD, stack);
	}

	public final List<FireworkExplosion> inheritedExplosions() {
		return inheritedFireworks == null ? List.of() : inheritedFireworks.explosions();
	}

	protected final int flightDurationBonusTicks(int ticksPerExtraLevel) {
		if (inheritedFireworks == null || inheritedFireworks.flightDuration() <= 1) {
			return 0;
		}
		return (inheritedFireworks.flightDuration() - 1) * ticksPerExtraLevel;
	}

	private ItemStack baseStack() {
		ItemStack stored = entityData.get(LOAD);
		if (!stored.isEmpty()) return stored.copyWithCount(1);
		if (this instanceof FireworkTubeEntity firework) {
			if (firework.isRocket()) return new ItemStack(Items.FIREWORK_ROCKET);
			return new ItemStack(firework.isLongTube() ? ModItems.FIREWORK_TUBE_LONG.get() : ModItems.FIREWORK_TUBE_NORMAL.get());
		}
		return new ItemStack(this instanceof LargeFireworkTubeEntity ? ModItems.FIREWORK_TUBE_LARGE.get() : ModItems.FIRECRACKER_TWO_STAGE.get());
	}

	public final ItemStack recoveryStack() {
		ItemStack stack = baseStack();
		ShowItems.progress(stack, entityData.get(FIRED));
		if (isWaterproof()) stack.set(ModDataComponents.HONEYCOMB_WATERPROOF.get(), true);
		else stack.remove(ModDataComponents.HONEYCOMB_WATERPROOF.get());
		return stack;
	}

	protected abstract void clearBurningFuse();

	protected final void resetFuseExposure() {
		fuseEnvironmentExposed = false;
	}

	protected final void armChainDetonation(long targetTick) {
		if (!isChainDetonationScheduled() || targetTick < chainDetonateTick) {
			chainDetonateTick = targetTick;
		}
		fuseEnvironmentExposed = true;
	}

	protected final boolean isChainDetonationScheduled() {
		return chainDetonateTick != UNSET_CHAIN_DETONATE_TICK;
	}

	protected final boolean isChainDetonationDue(ServerLevel server) {
		return isChainDetonationScheduled() && FuseState.now(server) >= chainDetonateTick;
	}

	protected final void clearChainDetonation() {
		chainDetonateTick = UNSET_CHAIN_DETONATE_TICK;
	}

	public final boolean splashFuse(ServerLevel server, float chance) {
		if (!isIgnited() || getFuseTicks() <= 0 || isWaterproof() || !FuseExposure.roll(server, chance, position())) {
			return false;
		}
		resetFuseExposure();
		clearBurningFuse();
		clearChainDetonation();
		return true;
	}

	@Override
	public void tick() {
		if (isSalvo() && !getPassengers().isEmpty() && level() instanceof ServerLevel) ejectPassengers();
		if (rack != null && level() instanceof ServerLevel server && server.hasChunkAt(rack)) {
			if (!server.getBlockState(rack).is(ModBlocks.FIREWORK_RACK.get())) {
				releaseRack();
			} else if (!isSpentTube() && !isIgnited() && server.hasNeighborSignal(rack)) {
				if (this instanceof FireworkTubeEntity firework) firework.ignite(null);
				if (this instanceof LargeFireworkTubeEntity large) large.ignite(null);
			}
		}
		if (level() instanceof ServerLevel) {
			for (Entity passenger : getPassengers()) {
				if (passenger instanceof FlyingBasinEntity basin) {
					basin.stopRiding();
					if (basin.getVehicle() == null) {
						attachBasin(basin);
					}
				}
			}
		}
		super.tick();
	}

	@Override
	protected void afterPhysicsTick() {
		if (level() instanceof ServerLevel server
				&& !isRemoved()
				&& isIgnited()
				&& getFuseTicks() > 0
				&& !isWaterproof()
				&& !isChainDetonationScheduled()) {
			float chance = FuseExposure.exposure(server, position(), getBoundingBox());
			if (chance > 0.0F && !fuseEnvironmentExposed) {
				fuseEnvironmentExposed = true;
				splashFuse(server, chance);
			} else if (chance == 0.0F) {
				resetFuseExposure();
			}
		}
	}

	public final void markTntImpulse(PrimedTnt source) {
		customTntSourceId = source.getId();
		customTntImpulseTick = level().getGameTime();
	}

	public final boolean hasTntImpulse(PrimedTnt source) {
		return customTntSourceId == source.getId() && customTntImpulseTick == level().getGameTime();
	}

	@Override
	protected void readAdditionalSaveData(ValueInput values) {
		super.readAdditionalSaveData(values);
		CompoundTag tag = values.read("firework_carrier_entity", CompoundTag.CODEC).orElseGet(CompoundTag::new);
		program = FireworkProgram.decode(tag.getStringOr("ShowProgram", ""));
		int fired = Math.min(salvoCapacity(), Math.max(0, tag.getIntOr("ShowFired", 0)));
		waitTicks = Math.min(40, Math.max(0, tag.getIntOr("ShowWait", 0)));
		rack = tag.contains("ShowRack") ? BlockPos.of(tag.getLongOr("ShowRack", 0L)) : null;
		entityData.set(RACKED, rack != null);
		setWaterproof(tag.getBooleanOr("HoneycombWaterproof", false));
		fuseEnvironmentExposed = tag.getBooleanOr(FUSE_EXPOSED_TAG, false);
		chainDetonateTick = tag.contains(CHAIN_DETONATE_TICK_TAG)
				? tag.getLongOr(CHAIN_DETONATE_TICK_TAG, 0L) : UNSET_CHAIN_DETONATE_TICK;
		inheritedFireworks = tag.contains(FIREWORKS_TAG)
				? Fireworks.CODEC.parse(NbtOps.INSTANCE, tag.get(FIREWORKS_TAG)).result().orElse(null)
				: null;
		ItemStack stored = values.read("ShowLoad", ItemStack.CODEC).orElse(ItemStack.EMPTY);
		if (!stored.isEmpty() && stored.is(baseStack().getItem())) {
			loadProgram(stored);
		} else {
			ItemStack legacy = baseStack();
			if (program != null) ShowItems.write(legacy, program.encode());
			ShowItems.progress(legacy, fired);
			entityData.set(LOAD, legacy);
			entityData.set(FIRED, fired);
			if (inheritedFireworks != null) setFireworks(inheritedFireworks);
		}
		boolean ignited = tag.contains("Ignited") ? tag.getBooleanOr("Ignited", false) : this instanceof FireworkTubeEntity;
		if (!tag.contains("ShowWait") && ignited && tag.getIntOr("FuseTicks", 0) == 0 && entityData.get(FIRED) > 0 && !isSpentTube()) {
			waitTicks = salvoInterval();
		}
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput values) {
		super.addAdditionalSaveData(values);
		CompoundTag tag = new CompoundTag();
		if (isWaterproof()) {
			tag.putBoolean("HoneycombWaterproof", true);
		}
		values.store("ShowLoad", ItemStack.CODEC, recoveryStack());
		if (waitTicks > 0) tag.putInt("ShowWait", waitTicks);
		if (rack != null) tag.putLong("ShowRack", rack.asLong());
		tag.putBoolean(FUSE_EXPOSED_TAG, fuseEnvironmentExposed);
		if (isChainDetonationScheduled()) {
			tag.putLong(CHAIN_DETONATE_TICK_TAG, chainDetonateTick);
		}
		values.store("firework_carrier_entity", CompoundTag.CODEC, tag);
	}

	protected final Vec3 flightDirection() {
		return FireworkFlightUtil.direction(EntityContactBoxes.rotation(this, 1.0F));
	}

	protected final Vec3 barrelPoint(double height) {
		return EntityContactBoxes.localToWorldPosition(this, new Vec3(0.0, height, 0.0), 1.0F);
	}

	protected final void addLocalParticle(ParticleOptions particle, Vec3 origin, Vec3 velocity) {
		level().addParticle(particle, origin.x, origin.y, origin.z, velocity.x, velocity.y, velocity.z);
	}

	protected final Vec3 exhaustSpread(double amount) {
		return EntityContactBoxes.localToWorldVector(this,
				new Vec3(random.nextGaussian() * amount, 0.0, random.nextGaussian() * amount), 1.0F);
	}

	protected final void sendLaunchVisual(ServerLevel server, Vec3 position) {
		PacketDistributor.sendToPlayersTrackingChunk(server, ChunkPos.containing(BlockPos.containing(position)),
				new FirecrackerBurstPayload(position, FirecrackerBurstPayload.Style.LAUNCH));
	}

	protected final void sendBurstVisual(ServerLevel server, Vec3 position, boolean large) {
		PacketDistributor.sendToPlayersTrackingChunk(server, ChunkPos.containing(BlockPos.containing(position)),
				new FireworkBurstPayload(position, large, inheritedExplosions()));
	}

	public final boolean replaceBlockAndClaimBasin(ServerLevel server, BlockPos pos, BlockState original) {
		if (!server.addFreshEntity(this)) {
			return false;
		}
		if (!isRemoved() && server.getBlockState(pos) == original) {
			claimBasin(pos.above());
		}
		if (isRemoved() || server.getBlockState(pos) != original || !server.removeBlock(pos, false)) {
			discard();
			return false;
		}
		return true;
	}

	protected final void claimBasin() {
		claimBasin(null);
	}

	private void claimBasin(@Nullable BlockPos blockTop) {
		if (isSalvo()) return;
		if (!(level() instanceof ServerLevel server) || !isAddedToLevel() || isRemoved() || carriedBasin() != null) {
			return;
		}
		OrientedBox carrierBox = EntityContactBoxes.at(this);
		OrientedBox top = mouthZone(carrierBox);
		if (blockTop != null) {
			double difference = blockTop.getY() - mouthCenter(carrierBox).y;
			OrientedBox originalTop = BasinHeadLandingUtil.shifted(top, new Vec3(0.0, difference, 0.0));
			if (catchBasin(server, originalTop, originalTop)) {
				return;
			}
		}
		catchBasin(server, top, top);
	}

	@Override
	public void move(@NotNull MoverType type, @NotNull Vec3 movement) {
		super.move(type, movement);
		if (level() instanceof ServerLevel) {
			FlyingBasinEntity basin = carriedBasin();
			if (basin != null) {
				updateBasinSupport(basin);
			}
		}
	}

	protected final boolean moveInFlight(ServerLevel server, Vec3 movement) {
		Vec3 oldPosition = position();
		OrientedBox oldTop = mouthZone(EntityContactBoxes.at(this));
		move(MoverType.SELF, movement);
		OrientedBox newTop = mouthZone(EntityContactBoxes.at(this));
		Vec3 axis = oldTop.axisY();
		if (movement.dot(axis) <= 0.0
				|| newTop.center().subtract(oldTop.center()).dot(axis) < 0.0
				|| carriedBasin() != null
				|| level() != server
				|| BasinHeadLandingEvents.isContinuous(this, oldPosition)) {
			return false;
		}

		boolean caught = catchBasin(server, oldTop, newTop);
		if (!caught) {
			Vec3 endPosition = position();
			BasinHeadLandingEvents.queueCarrierCatch(server, () -> {
				if (isAlive() && level() == server && carriedBasin() == null && position().equals(endPosition)) {
					catchBasin(server, oldTop, newTop);
				}
			});
		}
		if (caught && (horizontalCollision || verticalCollision)) {
			Vec3 remainder = movement.subtract(position().subtract(oldPosition));
			AABB remainingPath = getBoundingBox().expandTowards(remainder);
			if (server.getBlockCollisions(this, remainingPath).iterator().hasNext()
					|| !server.noCollision(this, getBoundingBox().move(remainder))) {
				return false;
			}
			setDeltaMovement(movement);
		}
		return caught;
	}

	private boolean catchBasin(ServerLevel server, OrientedBox topStart, OrientedBox topEnd) {
		AABB bounds = BasinHeadLandingUtil.sweptBounds(topStart, topEnd);
		var candidates = new LinkedHashSet<>(server.getEntitiesOfClass(FlyingBasinEntity.class,
				bounds.inflate(EntityContactBoxes.BROAD_PHASE_MARGIN)));
		if (topStart != topEnd) {
			candidates.addAll(BasinHeadLandingEvents.movingBasins(server, bounds));
		}
		return candidates.stream().filter(basin -> basin.isAlive() && basin.level() == server
						&& !basin.isPassenger() && !basin.isGlued() && !basin.isAirborne() && !basin.wasReleasedThisTick()
						&& !EntityMotionEvents.isDiscontinuous(server, basin))
				.map(basin -> Map.entry(basin, catchTime(server, topStart, topEnd, bounds, basin)))
				.filter(candidate -> Double.isFinite(candidate.getValue()))
				.anyMatch(candidate -> attachBasin(candidate.getKey()));
	}

	private double catchTime(
			ServerLevel server,
			OrientedBox topStart,
			OrientedBox topEnd,
			AABB bounds,
			FlyingBasinEntity basin) {
		OrientedBox basinEnd = EntityContactBoxes.at(basin);
		OrientedBox bottomEnd = BasinHeadLandingUtil.faceLayer(basinEnd, false);
		if (topStart == topEnd) {
			return topEnd.intersects(bottomEnd) ? 0.0 : Double.POSITIVE_INFINITY;
		}

		OrientedBox basinStart = BasinHeadLandingEvents.startBox(server, basin, basinEnd);
		if (basinStart == null) {
			return topEnd.intersects(bottomEnd) ? 1.0 : Double.POSITIVE_INFINITY;
		}
		OrientedBox bottomStart = BasinHeadLandingUtil.faceLayer(basinStart, false);
		Vec3 up = topStart.axisY();
		double startGap = bottomStart.center().subtract(topStart.center()).dot(up);
		double endGap = bottomEnd.center().subtract(topEnd.center()).dot(up);
		if (startGap < -CONTACT_MARGIN || endGap >= startGap
				|| !bounds.intersects(BasinHeadLandingUtil.sweptBounds(bottomStart, bottomEnd))) {
			return Double.POSITIVE_INFINITY;
		}
		return topStart.sweep(topEnd, bottomStart, bottomEnd);
	}

	private boolean attachBasin(FlyingBasinEntity basin) {
		if (isSalvo()) return false;
		if (!isAlive() || carriedBasin() != null || !basin.isAlive() || basin.isPassenger() || basin.level() != level()) {
			return false;
		}
		basin.setTopSupport(this);
		supportedBasin = basin;
		basin.setDeltaMovement(Vec3.ZERO);
		basin.setAngularVelocity(0.0F, 0.0F, 0.0F);
		basin.setAirborne(false);
		if (!updateBasinSupport(basin)) {
			return false;
		}
		return hasValidBasin(basin);
	}

	private boolean hasValidBasin(FlyingBasinEntity basin) {
		return isAlive()
				&& isAddedToLevel()
				&& basin.isAlive()
				&& basin.isAddedToLevel()
				&& basin.level() == level()
				&& basin.hasTopSupport(this);
	}

	public final @Nullable FlyingBasinEntity carriedBasin() {
		return supportedBasin != null && hasValidBasin(supportedBasin) ? supportedBasin : null;
	}

	@Override
	protected boolean supportsPropTop() {
		return !isSalvo() && isAlive();
	}

	@Override
	protected boolean canAddPassenger(@NotNull Entity passenger) {
		return !isSalvo() && !(passenger instanceof FlyingBasinEntity) && super.canAddPassenger(passenger);
	}

	private boolean updateBasinSupport(FlyingBasinEntity basin) {
		if (basin.followTopSupport(this)) {
			return true;
		}
		basin.setTopSupport(null);
		supportedBasin = null;
		return false;
	}

	@Override
	public void remove(@NotNull RemovalReason reason) {
		FlyingBasinEntity basin = carriedBasin();
		if (level() instanceof ServerLevel && basin != null && reason.shouldDestroy()) {
			basin.setTopSupport(null);
			basin.onFireworkReleased(getDeltaMovement());
		}
		super.remove(reason);
	}

	@Override
	protected void removePassenger(@NotNull Entity passenger) {
		super.removePassenger(passenger);
		RemovalReason reason = getRemovalReason();
		if (level() instanceof ServerLevel && passenger instanceof FlyingBasinEntity basin && !basin.isRemoved()
				&& reason != null && reason.shouldDestroy()) {
			basin.onFireworkReleased(getDeltaMovement());
		}
	}
}
