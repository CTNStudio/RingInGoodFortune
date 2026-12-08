package io.github.ctnstudio.ringingoodfortune.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SectionCompiler.class)
public abstract class FuseWireSectionCompilerMixin {
    @ModifyExpressionValue(method = "compile(Lnet/minecraft/core/SectionPos;Lnet/minecraft/client/renderer/chunk/RenderChunkRegion;Lcom/mojang/blaze3d/vertex/VertexSorting;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;Ljava/util/List;)Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;hasBlockEntity()Z"))
    private boolean ringInGoodFortune$includeWireRenderer(boolean hasBlockEntity, @Local(ordinal = 0) BlockState state) {
        return hasBlockEntity && (!(state.getBlock() instanceof FuseWireBlock) || state.getValue(FuseWireBlock.LIT));
    }
}
