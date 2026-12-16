package top.ctnstudio.yearecho.common.entity.granular;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import top.ctnstudio.yearecho.api.physics.BlastField;
import top.ctnstudio.yearecho.common.entity.firecracker.FlyingBasinEntity;
import top.ctnstudio.yearecho.common.gameplay.granular.PilePhysics;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainSculpture;
import top.ctnstudio.yearecho.registry.ModEntityTypes;
import top.ctnstudio.yearecho.util.collision.EntityContactBoxes;
import top.ctnstudio.yearecho.util.collision.EntityMovementContacts;
import top.ctnstudio.yearecho.util.collision.OrientedBox;

import java.util.UUID;

public final class GranularPile extends Entity {
	private static final EntityDataAccessor<BlockState> MATERIAL = SynchedEntityData.defineId(GranularPile.class, EntityDataSerializers.BLOCK_STATE);
	private static final EntityDataAccessor<Integer> UNITS = SynchedEntityData.defineId(GranularPile.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> BASIN = SynchedEntityData.defineId(GranularPile.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> REST = SynchedEntityData.defineId(GranularPile.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> PACKED = SynchedEntityData.defineId(GranularPile.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Direction> FACE = SynchedEntityData.defineId(GranularPile.class, EntityDataSerializers.DIRECTION);
	private static final EntityDataAccessor<String> SCULPTURE = SynchedEntityData.defineId(GranularPile.class, EntityDataSerializers.STRING);
	private static final EntityDataAccessor<Integer> MOTION = SynchedEntityData.defineId(GranularPile.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> REVISION = SynchedEntityData.defineId(GranularPile.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> SOURCE = SynchedEntityData.defineId(GranularPile.class, EntityDataSerializers.INT);
	private GrainSculpture sculpture;
	private String cachedGeometry = "";
	private int attachedTicks;
	private int freeTicks;
	private UUID carrier;
	private int missingTicks;
	private Quaternionf sampled;
	private boolean balanced;

	public GranularPile(EntityType<? extends GranularPile> type, Level level) {
		super(type, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(MATERIAL, Blocks.SAND.defaultBlockState());
		builder.define(UNITS, 0);
		builder.define(BASIN, -1);
		builder.define(REST, false);
		builder.define(PACKED, false);
		builder.define(FACE, Direction.UP);
		builder.define(SCULPTURE, "");
		builder.define(MOTION, 0);
		builder.define(REVISION, 0);
		builder.define(SOURCE, -1);
	}

	public BlockState material() { return entityData.get(MATERIAL); }
	public int units() { return entityData.get(UNITS); }
	public boolean resting() { return entityData.get(REST); }
	public int basinId() { return entityData.get(BASIN); }
	public int motionRevision() { return entityData.get(REVISION); }
	public int sourceId() { return entityData.get(SOURCE); }

	// One launch snapshot per disturbance. Movement packets never steer individual grains.
	public Vec3 visualVelocity() {
		int packed = entityData.get(MOTION);
		return new Vec3(packed << 22 >> 22, packed << 12 >> 22, packed << 2 >> 22).scale(1.0 / 64);
	}

	private static int component(double speed) {
		return (int) Math.max(-511, Math.min(511, Math.round(speed * 64))) & 1023;
	}

	private void signal(Vec3 velocity, int source) {
		entityData.set(SOURCE, source);
		entityData.set(MOTION, component(velocity.x) | component(velocity.y) << 10 | component(velocity.z) << 20);
		entityData.set(REVISION, motionRevision() + 1);
	}
	public boolean compacted() { return entityData.get(PACKED); }
	public boolean isSnow() { return material().is(BlockTags.SNOW); }
	public Direction surface() { return entityData.get(FACE); }

	public GrainSculpture sculpture() {
		String geometry = entityData.get(SCULPTURE);
		if (!cachedGeometry.equals(geometry)) {
			sculpture = GrainSculpture.decode(geometry, units());
			cachedGeometry = geometry;
		}
		return sculpture;
	}

	private void sculpt(GrainSculpture shape) {
		sculpture = shape;
		cachedGeometry = shape == null ? "" : shape.encode();
		entityData.set(SCULPTURE, cachedGeometry);
	}

	@Override
	public float getPickRadius() { return sculpture() == null ? super.getPickRadius() : .86f; }

	private InteractionResult carve(Player player) {
		if (!(level() instanceof ServerLevel server)) return InteractionResult.SUCCESS;
		if (!server.mayInteract(player, blockPosition())) return InteractionResult.FAIL;
		Vec3 eye = player.getEyePosition();
		Vec3 start = eye.subtract(position()).scale(16).add(8, 0, 8);
		Vec3 ray = player.pick(5, 1, false).getLocation().subtract(eye).scale(16);
		var before = sculpture() == null ? GrainSculpture.solid(units()) : sculpture();
		var after = before.edit(start.x, start.y, start.z, ray.x, ray.y, ray.z, player.isShiftKeyDown());
		if (before == after && sculpture() != null) return InteractionResult.PASS;
		entityData.set(PACKED, false);
		sculpt(after);
		return InteractionResult.SUCCESS;
	}

	public int grainMode() {
		if (basinId() >= 0) return 2;
		if (surface() != Direction.UP) return 4;
		if (compacted()) return resting() ? 3 : 5;
		return resting() ? 0 : 1;
	}

	public Quaternionf grainRotation(float partialTick) {
		Direction face = surface();
		if (face != Direction.UP) return new Quaternionf().rotationTo(0, 1, 0, face.getStepX(), 0, face.getStepZ());
		if (compacted()) return new Quaternionf().rotateY((float) Math.toRadians(getYRot()))
				.rotateX((float) Math.toRadians(getXRot()));
		return new Quaternionf();
	}

	public double grainLift() {
		if (!compacted() || !resting()) return 0;
		double angle = Math.toRadians(getXRot());
		double side = Math.ceil(Math.cbrt(units()));
		return side * (Math.abs(Math.sin(angle)) + Math.abs(Math.cos(angle)) - Math.cos(angle)) / 32;
	}

	private static int portion(BlockState state) {
		return state.is(Blocks.SNOW) ? 512 * state.getValue(SnowLayerBlock.LAYERS) : 4096;
	}

	private static BlockState sourceState(ItemStack stack, BlockItem item) {
		BlockState base = item.getBlock().defaultBlockState();
		return stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY).apply(base);
	}

	private ItemStack recoverMaterial() {
		BlockState state = material();
		ItemStack stack = new ItemStack(state.getBlock());
		if (state != state.getBlock().defaultBlockState()) {
			var properties = BlockItemStateProperties.EMPTY;
			for (var property : state.getProperties()) properties = properties.with(property, state);
			stack.set(DataComponents.BLOCK_STATE, properties);
		}
		return stack;
	}

	public static boolean accepts(BlockState state) {
		return !state.hasBlockEntity() && (state.is(BlockTags.SAND) || state.is(Tags.Blocks.SANDS) || state.is(BlockTags.SNOW));
	}

	private static GranularPile create(Level level, BlockState state, int units, Vec3 position) {
		GranularPile pile = new GranularPile(ModEntityTypes.GRANULAR_PILE.get(), level);
		pile.entityData.set(MATERIAL, state);
		pile.entityData.set(UNITS, units);
		pile.setPos(position);
		return pile;
	}

	public static boolean heap(Player player, InteractionHand hand, BlockHitResult hit) {
		if (hand != InteractionHand.MAIN_HAND || !player.isShiftKeyDown() || !player.getOffhandItem().is(ItemTags.SHOVELS)
				|| hit.getDirection() != Direction.UP) return false;
		return place(player, hand, hit.getLocation().add(0, .01, 0), null);
	}

	public static boolean fill(FlyingBasinEntity basin, Player player, InteractionHand hand) {
		if (basin.isBucket() || !basin.isAlive()) return false;
		return place(player, hand, EntityContactBoxes.worldBodyCenter(basin), basin);
	}

	private static boolean place(Player player, InteractionHand hand, Vec3 position, FlyingBasinEntity basin) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem item) || !player.mayBuild() || player.isSpectator()) return false;
		BlockState state = sourceState(stack, item);
		if (!accepts(state)) return false;
		Level level = player.level();
		if (!(level instanceof ServerLevel server)) return true;
		if (!server.mayInteract(player, BlockPos.containing(position))) return false;
		if (basin != null && !server.getEntitiesOfClass(GranularPile.class, basin.getBoundingBox().inflate(1),
				pile -> basin.getUUID().equals(pile.carrier)).isEmpty()) return false;
		int total = portion(state);
		int load = basin == null ? total : PilePhysics.CAPACITY;
		GranularPile pile = create(server, state, load, position);
		if (basin != null) {
			pile.carrier = basin.getUUID();
			pile.entityData.set(BASIN, basin.getId());
		}
		if (!server.addFreshEntity(pile)) return false;
		if (total > load) {
			Vec3 rim = EntityContactBoxes.localToWorldPosition(basin, new Vec3(7.5 / 16, .40, 0), 1);
			GranularPile overflow = create(server, state, total - load, rim);
			overflow.launch(new Vec3(.11, .04, 0));
			overflow.entityData.set(SOURCE, basin.getId());
			if (!server.addFreshEntity(overflow)) {
				pile.discard();
				return false;
			}
		}
		if (!player.getAbilities().instabuild) stack.shrink(1);
		return true;
	}

	private void detach() {
		freeTicks = 0;
		carrier = null;
		entityData.set(BASIN, -1);
		balanced = false;
	}

	private void eject(ServerLevel server, PilePhysics.Step step) {
		balanced = step.released == 0;
		if (balanced) return;
		Vec3 exit = position().add(step.offset);
		if (step.released == units()) {
			detach();
			setPos(exit);
			launch(step.velocity);
		} else {
			GranularPile stream = create(server, material(), step.released, exit);
			stream.setDeltaMovement(step.velocity);
			stream.signal(step.velocity, getId());
			if (server.addFreshEntity(stream)) entityData.set(UNITS, units() - step.released);
		}
	}

	private void settle(ServerLevel server) {
		setDeltaMovement(Vec3.ZERO);
		entityData.set(REST, true);
		if (compacted() || sculpture() != null) return;
		for (GranularPile other : server.getEntitiesOfClass(GranularPile.class, getBoundingBox().inflate(.35),
				pile -> pile != this && pile.resting() && !pile.compacted() && pile.sculpture() == null
						&& pile.material() == material() && pile.units() < 4096)) {
			if (Math.abs(other.getY() - getY()) > .125 || other.distanceToSqr(this) > .64) continue;
			int transfer = Math.min(4096 - other.units(), units());
			other.entityData.set(UNITS, other.units() + transfer);
			other.signal(Vec3.ZERO, getId());
			entityData.set(UNITS, units() - transfer);
			if (units() == 0) {
				discard();
				return;
			}
		}
	}

	private void launch(Vec3 motion) {
		if (sculpture() != null) sculpt(null);
		if (compacted()) setYRot((float) Math.toDegrees(Math.atan2(motion.x, motion.z)));
		signal(motion, -1);
		entityData.set(REST, false);
		entityData.set(FACE, Direction.UP);
		attachedTicks = freeTicks = 0;
		setDeltaMovement(motion);
	}

	private boolean catchInBasin(ServerLevel server, Vec3 from) {
		if (freeTicks < 3 || units() > PilePhysics.CAPACITY || compacted()) return false;
		for (FlyingBasinEntity holder : server.getEntitiesOfClass(FlyingBasinEntity.class,
				new AABB(from, position()).inflate(.55), candidate -> !candidate.isBucket() && candidate.isAlive())) {
			var rotation = EntityContactBoxes.rotation(holder, 1);
			var center = EntityContactBoxes.worldBodyCenter(holder);
			Vector3f start = rotation.transformInverse(from.subtract(center).add(holder.getDeltaMovement()).toVector3f());
			Vector3f end = rotation.transformInverse(position().subtract(center).toVector3f());
			float rim = 3f / 16;
			if (start.y < rim || end.y >= rim || end.y >= start.y) continue;
			start.lerp(end, (start.y - rim) / (start.y - end.y));
			if (Math.max(Math.abs(start.x), Math.abs(start.z)) > 5f / 16) continue;
			var inside = server.getEntitiesOfClass(GranularPile.class, holder.getBoundingBox().inflate(1),
					pile -> holder.getUUID().equals(pile.carrier));
			if (inside.isEmpty()) {
				carrier = holder.getUUID();
				entityData.set(BASIN, holder.getId());
				setPos(center);
				setDeltaMovement(Vec3.ZERO);
				balanced = false;
				return true;
			}
			GranularPile load = inside.get(0);
			if (load.material() == material() && load.units() + units() <= PilePhysics.CAPACITY) {
				load.entityData.set(UNITS, load.units() + units());
				load.signal(Vec3.ZERO, getId());
				load.balanced = false;
				discard();
				return true;
			}
		}
		return false;
	}

	private boolean touchWall(Vec3 previous, Vec3 motion) {
		if (!horizontalCollision || units() > 256 || motion.horizontalDistanceSqr() < .001) return false;
		Vec3 blocked = previous.add(motion).subtract(position());
		Direction face = Math.abs(blocked.x) > Math.abs(blocked.z)
				? (blocked.x > 0 ? Direction.WEST : Direction.EAST) : (blocked.z > 0 ? Direction.NORTH : Direction.SOUTH);
		attachedTicks = isSnow() ? 40 : 3;
		entityData.set(FACE, face);
		entityData.set(PACKED, false);
		setDeltaMovement(Vec3.ZERO);
		return true;
	}

	private boolean hasSupport() {
		Vec3 down = new Vec3(0, -.02, 0);
		AABB probe = getBoundingBox().move(down);
		if (!level().noCollision(this, probe)) return true;
		// Vanilla noCollision omits the multipart props which clipped the falling pile.
		OrientedBox shape = OrientedBox.fromAabb(probe);
		for (OrientedBox part : EntityMovementContacts.find(this, down, getBoundingBox())) {
			Vec3 lift = shape.minimumTranslationVector(part);
			if (lift != null && lift.y > .5 * lift.length()) return true;
		}
		return false;
	}

	@Override
	public void tick() {
		super.tick();
		if (!(level() instanceof ServerLevel server)) return;
		if (units() <= 0) { discard(); return; }
		if (attachedTicks > 0) {
			Direction face = surface();
			if (--attachedTicks > 0 && !server.noCollision(this, getBoundingBox().move(-face.getStepX() * .02, 0, -face.getStepZ() * .02))) return;
			launch(new Vec3(face.getStepX() * .04, -.03, face.getStepZ() * .04));
		}
		if (resting()) {
			// Footprints and local displacement are visual. Only loss of support moves the saved pile.
			if ((tickCount + getId()) % 6 != 0 || hasSupport()) return;
			launch(Vec3.ZERO);
		}
		if (carrier != null) {
			if (!(server.getEntity(carrier) instanceof FlyingBasinEntity basin) || basin.isBucket() || !basin.isAlive()) {
				if (++missingTicks > 10) detach();
				return;
			}
			missingTicks = 0;
			entityData.set(BASIN, basin.getId());
			setPos(EntityContactBoxes.worldBodyCenter(basin));
			Quaternionf rotation = EntityContactBoxes.rotation(basin, 1);
			if (balanced && Math.abs(sampled.dot(rotation)) > .99999f) return;
			sampled = new Quaternionf(rotation);
			eject(server, PilePhysics.pour(rotation, basin.getDeltaMovement(), units(), isSnow()));
			return;
		}
		// Only the material group's coarse trajectory is needed for collection and world interaction.
		Vec3 motion = PilePhysics.flight(getDeltaMovement(), isSnow());
		setDeltaMovement(motion);
		Vec3 previous = position();
		move(MoverType.SELF, motion);
		if (compacted()) setXRot((float) ((getXRot() + motion.length() * 60) % 360));
		freeTicks++;
		if (catchInBasin(server, previous)) return;
		if (compacted() && (horizontalCollision || verticalCollision) && motion.lengthSqr() > .12) {
			entityData.set(PACKED, false);
			server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, material()), getX(), getY(), getZ(), 10, .13, .08, .13, .06);
		}
		if (touchWall(previous, motion)) return;
		if (onGround()) { settle(server); return; }
		if (horizontalCollision) setDeltaMovement(0, getDeltaMovement().y, 0);
		if (verticalCollision) setDeltaMovement(getDeltaMovement().multiply(1, 0, 1));
	}

	public static void scatter(ServerLevel server, BlastField field, double radius) {
		Vec3 origin = field.origin();
		var affected = server.getEntitiesOfClass(GranularPile.class, new AABB(origin, origin).inflate(radius),
				pile -> pile.carrier == null && pile.distanceToSqr(origin) <= radius * radius);
		int splits = Math.max(0, 32 - affected.size());
		int dust = 16;
		for (GranularPile pile : affected) {
			Vec3 velocity = field.impulse(pile.getBoundingBox(), 1);
			pile.launch(velocity);
			if (pile.compacted() && velocity.lengthSqr() > .16) pile.entityData.set(PACKED, false);
			if (splits > 0 && !pile.compacted() && pile.units() >= 128) {
				int count = pile.units() / 2;
				GranularPile part = create(server, pile.material(), count, pile.position());
				part.setDeltaMovement(velocity.add(.11, .08, -.12));
				part.signal(part.getDeltaMovement(), pile.getId());
				if (server.addFreshEntity(part)) {
					pile.entityData.set(UNITS, pile.units() - count);
					splits--;
				}
			}
			if (dust-- > 0) server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, pile.material()),
					pile.getX(), pile.getY(), pile.getZ(), 12, .18, .1, .18, .09);
		}
	}

	@Override
	public boolean isPickable() { return resting() || surface() != Direction.UP; }

	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 hitPosition) {
		if (isRemoved() || !isPickable() || !player.mayBuild() || player.isSpectator()) return InteractionResult.PASS;
		if (resting() && player.getItemInHand(hand).is(Items.STICK)) return carve(player);
		boolean shape = resting() && player.getItemInHand(hand).isEmpty() && player.isShiftKeyDown();
		if (!shape && !player.getItemInHand(hand).is(ItemTags.SHOVELS)) return InteractionResult.PASS;
		int portion = portion(material());
		if (level() instanceof ServerLevel server) {
			if (!server.mayInteract(player, blockPosition())) return InteractionResult.FAIL;
			if (sculpture() != null) sculpt(null);
			if (shape && isSnow() && !compacted()) {
				entityData.set(PACKED, true);
			} else if (shape || !resting()) {
				launch(player.getLookAngle().scale(compacted() ? .38 : .19).add(0, .18, 0));
			} else if (units() >= portion) {
				ItemStack recovered = recoverMaterial();
				if (units() == portion) discard();
				else entityData.set(UNITS, units() - portion);
				if (!player.getAbilities().instabuild) player.getInventory().placeItemBackInInventory(recovered);
			} else {
				launch(player.getLookAngle().scale(.18).add(0, .18, 0));
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public boolean hurtServer(ServerLevel server, DamageSource source, float amount) {
		return false;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput tag) {
		tag.store("Material", BlockState.CODEC, material());
		tag.putInt("Units", units());
		tag.putBoolean("Settled", resting());
		tag.putBoolean("Compacted", compacted());
		tag.putInt("AttachedTicks", attachedTicks);
		tag.putInt("Surface", surface().ordinal());
		if (sculpture() != null) tag.putString("Sculpture", cachedGeometry);
		if (carrier != null) tag.store("Carrier", UUIDUtil.CODEC, carrier);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput tag) {
		BlockState state = tag.read("Material", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
		entityData.set(MATERIAL, state);
		entityData.set(UNITS, accepts(state) ? Math.min(4096, tag.getIntOr("Units", 0)) : 0);
		carrier = tag.read("Carrier", UUIDUtil.CODEC).orElse(null);
		entityData.set(REST, carrier == null && tag.getBooleanOr("Settled", false));
		sculpt(resting() ? GrainSculpture.decode(tag.getStringOr("Sculpture", ""), units()) : null);
		entityData.set(PACKED, carrier == null && state.is(BlockTags.SNOW) && tag.getBooleanOr("Compacted", false));
		int face = tag.getIntOr("Surface", 0);
		if (!resting() && carrier == null && face >= 0 && face < Direction.values().length && Direction.values()[face].getAxis().isHorizontal()) {
			attachedTicks = Math.max(0, Math.min(40, tag.getIntOr("AttachedTicks", 0)));
			if (attachedTicks > 0) entityData.set(FACE, Direction.values()[face]);
		}
	}
}
