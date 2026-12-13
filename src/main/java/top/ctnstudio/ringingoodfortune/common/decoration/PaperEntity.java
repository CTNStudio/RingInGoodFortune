package top.ctnstudio.ringingoodfortune.common.decoration;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import top.ctnstudio.ringingoodfortune.registry.ModBlockEntityTypes;

public final class PaperEntity extends BlockEntity {
	private String ink = "";
	private @Nullable PaperSurface cachedSurface;

	public PaperEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntityTypes.PAPER.get(), pos, state);
	}

	public String ink() {
		return ink;
	}

	public void setInk(String value) {
		if (ink.equals(value) || !Ink.valid(value)) return;
		ink = value;
		setChanged();
		if (level != null && !level.isClientSide()) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
		}
	}

	public void invalidateSurface() {
		cachedSurface = null;
	}

	public PaperSurface surface() {
		if (cachedSurface == null || cachedSurface.state != getBlockState()) {
			cachedSurface = PaperSurface.resolve(level, worldPosition, getBlockState());
		}
		return cachedSurface;
	}

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		tag.putString("Ink", ink);
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		String value = tag.getString("Ink");
		ink = Ink.valid(value) ? value : "";
	}

	@Override
	public CompoundTag getUpdateTag() {
		return saveWithoutMetadata();
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}
}
