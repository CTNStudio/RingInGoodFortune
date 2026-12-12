package top.ctnstudio.ringingoodfortune.mixin.item;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.ctnstudio.ringingoodfortune.common.decoration.PaperEntity;
import top.ctnstudio.ringingoodfortune.common.decoration.PaperRun;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class PaperPickMixin {
	@Inject(method = "addBlockDataToItem", at = @At("HEAD"), cancellable = true)
	private static void ringInGoodFortune$pickPaper(BlockState state, ServerLevel level, BlockPos pos,
	                                                ItemStack stack, CallbackInfo callback) {
		if (level.getBlockEntity(pos) instanceof PaperEntity paper) {
			PaperRun.copyArtwork(paper, stack);
			callback.cancel();
		}
	}
}
