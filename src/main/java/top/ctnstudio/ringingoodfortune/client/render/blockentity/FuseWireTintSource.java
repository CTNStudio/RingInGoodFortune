package top.ctnstudio.ringingoodfortune.client.render.blockentity;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;

public final class FuseWireTintSource implements BlockTintSource {
	public static final FuseWireTintSource INSTANCE = new FuseWireTintSource();

	@Override
	public int color(@NotNull BlockState state) {
		return state.getBlock() instanceof FuseWireBlock wire
				? 0xFF000000 | wire.tier().colorRgb() : -1;
	}
}
