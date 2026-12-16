package top.ctnstudio.yearecho.common.entity.projectile.firecracker;

import top.ctnstudio.yearecho.server.firecracker.PyroProgress;
import net.minecraft.world.phys.EntityHitResult;
import top.ctnstudio.yearecho.common.gameplay.festival.FestivalProgress;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import top.ctnstudio.yearecho.server.firecracker.PotTransfer;
import top.ctnstudio.yearecho.server.firecracker.FragileBlocks;
import top.ctnstudio.yearecho.api.physics.BlastField;
import top.ctnstudio.yearecho.api.firecracker.ChainIgnitable;
import top.ctnstudio.yearecho.common.gameplay.firecracker.fuse.FuseState;
import top.ctnstudio.yearecho.events.SnapCrackerTickEvents;
import top.ctnstudio.yearecho.network.clientbound.FirecrackerBurstPayload;
import top.ctnstudio.yearecho.registry.ModCriteriaTriggers;
import top.ctnstudio.yearecho.registry.ModItems;
import top.ctnstudio.yearecho.server.firecracker.FirecrackerExplosion;
import top.ctnstudio.yearecho.util.collision.SnapCrackerHitSelection.SurfaceHit;
import top.ctnstudio.yearecho.util.firecracker.FuseIgnitionUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ThrownSnapCracker extends ThrowableItemProjectile implements ChainIgnitable {
	private static final float BLAST_RADIUS = 2.5F;
	private static final int TICKS_PER_ROLL = 10;
	private static final long UNSET_ROLL_START = Long.MIN_VALUE;
	private static final String ROLL_START_TAG = "RollStartGameTime";
	private static final long UNSET_CHAIN_DETONATE_TICK = Long.MIN_VALUE;
	private static final String CHAIN_DETONATE_TICK_TAG = "ChainDetonateTick";
	private static final EntityDataAccessor<Long> ROLL_START = SynchedEntityData.defineId(
			ThrownSnapCracker.class, EntityDataSerializers.LONG);
	private Vec3 launchPoint;
	private long chainDetonateTick = UNSET_CHAIN_DETONATE_TICK;

	public ThrownSnapCracker(EntityType<? extends ThrownSnapCracker> type, Level level) {
		super(type, level);
	}

	private static float rollDegrees(long gameTime, long start, float partialTick) {
		if (start == UNSET_ROLL_START || gameTime <= start) {
			return 0.0F;
		}
		long previousPhase = (gameTime - start - 1) % TICKS_PER_ROLL;
		return (previousPhase + partialTick) * (360.0F / TICKS_PER_ROLL);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
		super.defineSynchedData(builder);
		builder.define(ROLL_START, UNSET_ROLL_START);
	}

	@Override
	public void onAddedToLevel() {
		super.onAddedToLevel();
		if (!level().isClientSide() && entityData.get(ROLL_START) == UNSET_ROLL_START) {
			entityData.set(ROLL_START, level().getGameTime());
			launchPoint = position();
		}
	}

	@Override
	public void addAdditionalSaveData(ValueOutput values) {
		super.addAdditionalSaveData(values);
		CompoundTag tag = new CompoundTag();
		long start = entityData.get(ROLL_START);
		if (start != UNSET_ROLL_START) {
			tag.putLong(ROLL_START_TAG, start);
			if (launchPoint != null) {
				tag.putDouble("LaunchX", launchPoint.x);
				tag.putDouble("LaunchY", launchPoint.y);
				tag.putDouble("LaunchZ", launchPoint.z);
			}
		}
		if (chainDetonateTick != UNSET_CHAIN_DETONATE_TICK) {
			tag.putLong(CHAIN_DETONATE_TICK_TAG, chainDetonateTick);
		}
		values.store("firecracker_snap", CompoundTag.CODEC, tag);
	}

	@Override
	public void readAdditionalSaveData(ValueInput values) {
		super.readAdditionalSaveData(values);
		CompoundTag tag = values.read("firecracker_snap", CompoundTag.CODEC).orElseGet(CompoundTag::new);
		if (tag.contains("LaunchX")) {
			launchPoint = new Vec3(tag.getDoubleOr("LaunchX", 0.0), tag.getDoubleOr("LaunchY", 0.0), tag.getDoubleOr("LaunchZ", 0.0));
		}
		if (tag.contains(ROLL_START_TAG)) {
			entityData.set(ROLL_START, tag.getLongOr(ROLL_START_TAG, 0L));
		}
		chainDetonateTick = tag.contains(CHAIN_DETONATE_TICK_TAG)
				? tag.getLongOr(CHAIN_DETONATE_TICK_TAG, 0L) : UNSET_CHAIN_DETONATE_TICK;
	}

	public void armChainDetonation(ServerLevel server, @Nullable UUID owner) {
		igniteForChainDetonation(server, owner);
	}

	@Override
	public void armChainFuse(ServerLevel server, @Nullable UUID owner, long targetTick) {
		if (chainDetonateTick == UNSET_CHAIN_DETONATE_TICK) {
			PyroProgress.entityLit(this, getOwner() == null ? owner : getOwner().getUUID());
		}
		if (getOwner() == null && owner != null) {
			setOwner(server.getEntity(owner));
		}
		if (chainDetonateTick == UNSET_CHAIN_DETONATE_TICK || targetTick < chainDetonateTick) {
			chainDetonateTick = targetTick;
		}
	}

	@Override
	public void tick() {
		if (level() instanceof ServerLevel server && !isPassenger() && SnapCrackerTickEvents.defer(server, this)) {
			return;
		}
		if (!isRemoved() && level() instanceof ServerLevel server && chainDetonateTick != UNSET_CHAIN_DETONATE_TICK) {
			if (FuseState.now(server) >= chainDetonateTick) {
				chainDetonateTick = UNSET_CHAIN_DETONATE_TICK;
				Vec3 impact = position();
				detonate(server, impact, impact);
				discard();
			}
			return;
		}
		super.tick();
		if (!isRemoved() && level() instanceof ServerLevel server && FuseIgnitionUtil.isInLavaHazard(server, this)) {
			Vec3 impact = position();
			detonate(server, impact, impact);
			discard();
		}
	}

	@Override
	public ItemStack getPickResult() {
		ItemStack stack = getItem();
		return stack.isEmpty() ? new ItemStack(ModItems.FIRECRACKER_SNAP.get()) : stack.copyWithCount(1);
	}

	@Override
	protected @NotNull Item getDefaultItem() {
		return ModItems.FIRECRACKER_SNAP.get();
	}

	public Quaternionf getFlightRotation(float partialTick) {
		float yaw = -Mth.rotLerp(partialTick, yRotO, getYRot());
		float pitch = Mth.rotLerp(partialTick, xRotO, getXRot());
		float roll = rollDegrees(level().getGameTime(), entityData.get(ROLL_START), partialTick);
		return new Quaternionf().rotationYXZ(yaw * Mth.DEG_TO_RAD, pitch * Mth.DEG_TO_RAD, roll * Mth.DEG_TO_RAD);
	}

	@Override
	protected void onHit(@NotNull HitResult hit) {
		if (level() instanceof ServerLevel world && hit instanceof BlockHitResult block && block.getDirection() == Direction.UP
				&& PotTransfer.atMouth(world, block.getLocation(), getItem().copyWithCount(1), getOwner())) {
			discard();
			return;
		}
		boolean potHit = hit instanceof BlockHitResult block && level().getBlockState(block.getBlockPos()).is(Blocks.DECORATED_POT);
		if (hit instanceof EntityHitResult direct && direct.getEntity() instanceof LivingEntity
				&& launchPoint != null && launchPoint.distanceToSqr(hit.getLocation()) >= 625.0
				&& getOwner() instanceof ServerPlayer shooter) {
			FestivalProgress.trigger(shooter, "long_range_snap_hit");
		}
		super.onHit(hit);
		if (!(level() instanceof ServerLevel server) || isRemoved()) {
			return;
		}

		if (potHit && hit instanceof BlockHitResult block && !server.getBlockState(block.getBlockPos()).is(Blocks.DECORATED_POT)
				&& getOwner() instanceof ServerPlayer player) {
			ModCriteriaTriggers.SHATTER_FRAGILE.get().trigger(player);
		}
		Vec3 impact = hit.getLocation();
		detonate(server, impact, hit instanceof SurfaceHit surfaceHit ? surfaceHit.surfacePosition() : impact);
		discard();
	}

	private void detonate(ServerLevel server, Vec3 impact, Vec3 particlePosition) {
		Entity owner = getOwner();
		DamageSource damageSource = server.damageSources().explosion(this, owner);
		ServerExplosion explosion = new ServerExplosion(server, this, damageSource, null, impact, FirecrackerExplosion.SNAP_POWER, false, Explosion.BlockInteraction.KEEP);

		if (EventHooks.onExplosionStart(server, explosion)) {
			return;
		}

		PyroProgress.exploded(server, explosion, this, owner == null ? null : owner.getUUID());
		server.gameEvent(this, GameEvent.EXPLODE, impact);
		server.playSound(null, impact.x, impact.y, impact.z,
				SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.NEUTRAL, 0.85F, 2.1F);

		List<Entity> affected = server.getEntities(this, new AABB(impact, impact).inflate(BLAST_RADIUS),
				entity -> entity instanceof LivingEntity && entity.isAlive() && !entity.isSpectator()
						&& entity.distanceToSqr(impact) <= BLAST_RADIUS * BLAST_RADIUS);
		var fragile = new ArrayList<BlockPos>();
		FragileBlocks.collect(server, impact, FirecrackerExplosion.SNAP_POWER, owner, fragile);
		EventHooks.onExplosionDetonate(server, explosion, affected, fragile);
		boolean shattered = FragileBlocks.shatter(server, fragile, this);

		BlastField field = new BlastField(server, impact, FirecrackerExplosion.SNAP_POWER, 1.0F);
		for (Entity entity : affected) {
			if (entity instanceof LivingEntity living && living.isAlive() && !living.isSpectator()) {
				Vec3 push = living.position().subtract(impact);
				double distance = Math.max(push.length(), 0.25);
				double falloff = 1.0 - Math.min(distance / BLAST_RADIUS, 1.0);
				if (falloff > 0.0) {
					float damage = (float) (FirecrackerExplosion.DAMAGE_SNAP * falloff);
					if (damage > 0.0F && living.hurtServer(server, damageSource, damage)) {
						PyroProgress.harmed(server, explosion, living);
					}
					if (living.isAlive()) {
						Vec3 impulse = push.normalize().scale(FirecrackerExplosion.SNAP_KNOCKBACK * falloff);
						Vec3 focused = field.focus(living.getBoundingBox(), new Vec3(impulse.x,
								Math.max(impulse.y, FirecrackerExplosion.SNAP_LIFT * falloff), impulse.z));
						living.push(focused.x, focused.y, focused.z);
						living.hurtMarked = true;
					}
				}
			}
		}

		PacketDistributor.sendToPlayersTrackingChunk(server, ChunkPos.containing(BlockPos.containing(particlePosition)),
				new FirecrackerBurstPayload(particlePosition, FirecrackerBurstPayload.Style.SNAP));
		PyroProgress.afterDamage(server, explosion);
		FirecrackerExplosion.scareNearby(server, impact, owner == null ? null : owner.getUUID());
		if (owner instanceof ServerPlayer serverPlayer) {
			if (shattered) ModCriteriaTriggers.SHATTER_FRAGILE.get().trigger(serverPlayer);
			ModCriteriaTriggers.SNAP_POP.get().trigger(serverPlayer);
		}
	}
}
