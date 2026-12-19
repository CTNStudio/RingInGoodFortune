package top.ctnstudio.yearecho.common.gameplay.granular;

import net.minecraft.world.item.ItemStack;
import top.ctnstudio.yearecho.registry.ModItems;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import top.ctnstudio.yearecho.registry.ModBlockEntityTypes;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Identity and contents of a placed dustpan. */
public final class GrainCell extends BlockEntity {
	private static final Map<Level,Set<BlockPos>> CLIENT_PANS = new WeakHashMap<>();

	public static Set<BlockPos> pans(Level level) {
		return CLIENT_PANS.getOrDefault(level, Set.of());
	}

	private GrainSnapshot cargo = GrainSnapshot.EMPTY;
	private boolean taken;
	private int key;

	public GrainCell(BlockPos pos, BlockState state) {
		super(ModBlockEntityTypes.GRAIN_CELL.get(), pos, state);
		key = (pos.hashCode() & 0x7fffff) + 1;
	}

	public GrainSnapshot cargo() { return cargo; }

	public void cargo(GrainSnapshot cargo) {
		if (this.cargo.equals(cargo)) return;
		this.cargo = cargo;
		identify(key);
	}

	public int key() { return key; }

	boolean taken() { return taken; }

	boolean takePan(ServerLevel server) {
		if (taken || isRemoved()) return false;
		taken = true;
		if (server.removeBlock(worldPosition, false)) return true;
		taken = false;
		return false;
	}

	public void identify(int id) {
		if (id > 0) key = id;
		setChanged();
		if (level instanceof ServerLevel server) server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
	}

	@Override
	public void onLoad() {
		super.onLoad();
		if (level instanceof ServerLevel server) server.scheduleTick(worldPosition, getBlockState().getBlock(), 3);
		else if (level != null && level.isClientSide()) CLIENT_PANS.computeIfAbsent(level, ignored -> new HashSet<>()).add(worldPosition);
	}

	@Override
	public void setRemoved() {
		if (level != null && level.isClientSide() && CLIENT_PANS.containsKey(level)) CLIENT_PANS.get(level).remove(worldPosition);
		super.setRemoved();
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		if (!cargo.empty()) output.store("PanLoad", CompoundTag.CODEC, cargo.save());
		output.putInt("Key", key);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		cargo = input.read("PanLoad", CompoundTag.CODEC).map(tag -> GrainSnapshot.load(tag, true))
				.orElseGet(() -> GrainSnapshot.legacyPan(input.read("Contents", CompoundTag.CODEC).orElseGet(CompoundTag::new)));
		key = Math.max(1, input.getIntOr("Key", key));
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (!taken && level instanceof ServerLevel server) {
			var stack = new ItemStack(ModItems.DUSTPAN.get());
			GrainTool.identify(stack, key);
			cargo.write(stack);
			Block.popResource(server, pos, stack);
		}
		super.preRemoveSideEffects(pos, state);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveWithoutMetadata(registries);
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
