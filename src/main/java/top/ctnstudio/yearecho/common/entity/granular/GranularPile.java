package top.ctnstudio.yearecho.common.entity.granular;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;
import org.joml.Quaternionf;

import java.util.UUID;

/** Read-only representation of legacy saved piles. New grains live exclusively on the client. */
public final class GranularPile extends Entity {
	private static final EntityDataAccessor<BlockState> MATERIAL = SynchedEntityData.defineId(GranularPile.class, EntityDataSerializers.BLOCK_STATE);
	private static final EntityDataAccessor<Integer> UNITS = SynchedEntityData.defineId(GranularPile.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> BASIN = SynchedEntityData.defineId(GranularPile.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> REST = SynchedEntityData.defineId(GranularPile.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Direction> FACE = SynchedEntityData.defineId(GranularPile.class, EntityDataSerializers.DIRECTION);
	private int attachedTicks;
	private UUID carrier;

	public GranularPile(EntityType<? extends GranularPile> type, Level level) {
		super(type, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(MATERIAL, Blocks.SAND.defaultBlockState());
		builder.define(UNITS, 0);
		builder.define(BASIN, -1);
		builder.define(REST, false);
		builder.define(FACE, Direction.UP);
	}

	public BlockState material() { return entityData.get(MATERIAL); }
	public int units() { return entityData.get(UNITS); }
	public boolean resting() { return entityData.get(REST); }
	public int basinId() { return entityData.get(BASIN); }
	public boolean isSnow() { return material().is(BlockTags.SNOW); }
	public Direction surface() { return entityData.get(FACE); }

	public int grainMode() {
		if (basinId() >= 0) return 2;
		if (surface() != Direction.UP) return 4;
		return resting() ? 0 : 1;
	}

	public Quaternionf grainRotation(float partialTick) {
		Direction face = surface();
		if (face != Direction.UP) return new Quaternionf().rotationTo(0, 1, 0, face.getStepX(), 0, face.getStepZ());
		return new Quaternionf();
	}

	public static boolean accepts(BlockState state) {
		return !state.hasBlockEntity() && (state.is(BlockTags.SAND) || state.is(Tags.Blocks.SANDS) || state.is(BlockTags.SNOW));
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
		tag.putInt("AttachedTicks", attachedTicks);
		tag.putInt("Surface", surface().ordinal());
		if (carrier != null) tag.store("Carrier", UUIDUtil.CODEC, carrier);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput tag) {
		BlockState state = tag.read("Material", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
		entityData.set(MATERIAL, state);
		entityData.set(UNITS, accepts(state) ? Math.min(4096, tag.getIntOr("Units", 0)) : 0);
		carrier = tag.read("Carrier", UUIDUtil.CODEC).orElse(null);
		entityData.set(REST, carrier == null && tag.getBooleanOr("Settled", false));
		int face = tag.getIntOr("Surface", 0);
		if (!resting() && carrier == null && face >= 0 && face < Direction.values().length && Direction.values()[face].getAxis().isHorizontal()) {
			attachedTicks = Math.max(0, Math.min(40, tag.getIntOr("AttachedTicks", 0)));
			if (attachedTicks > 0) entityData.set(FACE, Direction.values()[face]);
		}
	}
}
