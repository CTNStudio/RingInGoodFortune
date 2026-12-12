package top.ctnstudio.ringingoodfortune.mixin.client;

import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;

@Mixin(targets = "net.minecraft.client.renderer.chunk.ChunkRenderDispatcher$RenderChunk$RebuildTask")
public abstract class FuseWireSectionCompilerMixin {
	@Redirect(method = "compile", require = 0, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/state/BlockState;hasBlockEntity()Z"))
	private boolean ringInGoodFortune$includeWireRenderer(BlockState state) {
		return state.hasBlockEntity() && (!(state.getBlock() instanceof FuseWireBlock) || state.getValue(FuseWireBlock.LIT));
	}
}
