package top.ctnstudio.ringingoodfortune.common.entity.physics;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import top.ctnstudio.ringingoodfortune.api.physics.PhysicsBody;
import top.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import top.ctnstudio.ringingoodfortune.util.collision.PropPoseUtil;

import java.util.List;

public final class PhysicsItemEntity extends ItemEntity implements PhysicsBody {
	private static final EntityDataAccessor<Quaternionfc> ROTATION = SynchedEntityData.defineId(
			PhysicsItemEntity.class, EntityDataSerializers.QUATERNION);
	private final Quaternionf previousRotation = new Quaternionf();
	private final Quaternionf rotation = new Quaternionf();
	private final Vector3f spin = new Vector3f();
	private long lastBlastTick = -10L;

	public PhysicsItemEntity(EntityType<? extends PhysicsItemEntity> type, Level level) {
		super(type, level);
	}

	public static PhysicsItemEntity create(Level level, ItemStack stack, int pickupDelay) {
		PhysicsItemEntity entity = new PhysicsItemEntity(ModEntityTypes.PHYSICS_ITEM.get(), level);
		entity.setItem(stack.copy());
		entity.lifespan = stack.getEntityLifespan(level);
		entity.setPickUpDelay(Math.max(0, pickupDelay));
		return entity;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(ROTATION, new Quaternionf());
	}

	@Override
	public void setAirborne(boolean airborne) {
		setOnGround(!airborne);
	}

	@Override
	public void setAngularVelocity(float pitch, float yaw, float roll) {
		spin.set(pitch, yaw, roll);
	}

	@Override
	public Quaternionf getPhysicsRotation(float partialTick) {
		return PhysicsBody.interpolateRotation(previousRotation, rotation, partialTick);
	}

	public static void pushFromBlast(ServerLevel level, Vec3 center, double range, float power, float impulseScale, List<Entity> affected) {
		double rangeSquared = range * range;
		List<PhysicsItemEntity> drops = level.getEntitiesOfClass(PhysicsItemEntity.class,
				new AABB(center, center).inflate(range),
				drop -> drop.isAlive() && drop.position().distanceToSqr(center) <= rangeSquared);
		if (drops.isEmpty()) {
			return;
		}
		affected.removeIf(entity -> entity instanceof PhysicsItemEntity && entity.position().distanceToSqr(center) <= rangeSquared);
		for (PhysicsItemEntity drop : drops) {
			drop.applyBlastImpulse(center, power, 1.0F, 1.2F, impulseScale);
		}
	}

	@Override
	public boolean applyBlastImpulse(Vec3 blastPos, float power, float upwardScale, float spinScale) {
		return applyBlastImpulse(blastPos, power, upwardScale, spinScale, 1.0F);
	}

	private boolean applyBlastImpulse(Vec3 blastPos, float power, float upwardScale, float spinScale, float impulseScale) {
		long now = level().getGameTime();
		if (level().isClientSide() || isRemoved() || now - lastBlastTick <= 1L) {
			return false;
		}
		lastBlastTick = now;
		Vec3 offset = position().subtract(blastPos);
		Vec3 horizontal = new Vec3(offset.x, 0.0, offset.z).normalize();
		float strength = Math.min(2.2F, Math.max(0.55F, power * 0.5F)) * impulseScale;
		Vec3 impulse = horizontal.scale(0.25 * strength).add(0.0, 0.38 * strength * upwardScale, 0.0);
		launchWithSpin(impulse, random, 32.0F * strength * spinScale);
		needsSync = true;
		hurtMarked = true;
		return true;
	}

	@Override
	public void tick() {
		double fallingSpeed = -getDeltaMovement().y;
		boolean grounded = onGround();
		super.tick();
		if (isRemoved()) {
			return;
		}
		previousRotation.set(rotation);
		if (level().isClientSide()) {
			rotation.set(entityData.get(ROTATION));
			return;
		}
		if (!grounded && onGround() && fallingSpeed > 0.2 && getDeltaMovement().y < fallingSpeed * 0.24) {
			setDeltaMovement(getDeltaMovement().x, fallingSpeed * 0.24, getDeltaMovement().z);
			setOnGround(false);
		}
		if (spin.lengthSquared() > 0.001F) {
			rotation.premul(PropPoseUtil.fromDegrees(spin.x, spin.y, spin.z)).normalize();
			entityData.set(ROTATION, new Quaternionf(rotation));
			spin.mul(onGround() ? 0.68F : 0.98F);
		}
	}

	@Override
	public boolean isPickable() {
		return isAlive();
	}

	@Override
	public ItemStack getPickResult() {
		return getItem().copyWithCount(1);
	}

	@Override
	public @NotNull InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand, Vec3 hitPosition) {
		if (isRemoved() || player.isSpectator() || hasPickUpDelay()) {
			return InteractionResult.PASS;
		}
		if (level().isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		int before = getItem().getCount();
		playerTouch(player);
		return isRemoved() || getItem().getCount() < before ? InteractionResult.CONSUME : InteractionResult.PASS;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput values) {
		super.addAdditionalSaveData(values);
		CompoundTag tag = new CompoundTag();
		tag.putFloat("AngVelX", spin.x);
		tag.putFloat("AngVelY", spin.y);
		tag.putFloat("AngVelZ", spin.z);
		tag.putFloat("RotX", rotation.x);
		tag.putFloat("RotY", rotation.y);
		tag.putFloat("RotZ", rotation.z);
		tag.putFloat("RotW", rotation.w);
		values.store("physics_prop_entity", CompoundTag.CODEC, tag);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput values) {
		super.readAdditionalSaveData(values);
		CompoundTag tag = values.read("physics_prop_entity", CompoundTag.CODEC).orElseGet(CompoundTag::new);
		spin.set(tag.getFloatOr("AngVelX", 0.0F), tag.getFloatOr("AngVelY", 0.0F), tag.getFloatOr("AngVelZ", 0.0F));
		if (tag.contains("RotW")) {
			rotation.set(tag.getFloatOr("RotX", 0.0F), tag.getFloatOr("RotY", 0.0F), tag.getFloatOr("RotZ", 0.0F), tag.getFloatOr("RotW", 0.0F)).normalize();
			previousRotation.set(rotation);
			entityData.set(ROTATION, new Quaternionf(rotation));
		}
	}
}
