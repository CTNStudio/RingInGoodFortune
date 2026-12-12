package top.ctnstudio.ringingoodfortune.mixin.client;

import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderMeshingTask", remap = false)
public abstract class SodiumFuseWireMeshingMixin {
	@Redirect(method = "execute", require = 0, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/state/BlockState;hasBlockEntity()Z"))
	private boolean ringInGoodFortune$includeWireRenderer(BlockState state) {
		return state.hasBlockEntity() && (!(state.getBlock() instanceof FuseWireBlock) || state.getValue(FuseWireBlock.LIT));
	}
}
