package io.github.ctnstudio.ringingoodfortune.client.render.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ctnstudio.ringingoodfortune.client.effect.firecracker.FirecrackerEffects;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.phys.Vec3;

public class FirecrackerBlockEntityRenderer implements BlockEntityRenderer<FirecrackerBlockEntity> {
    private final Map<FirecrackerBlockEntity, Long> lastSpark = new WeakHashMap<>();

    @Override
    public void render(FirecrackerBlockEntity block, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light, int overlay) {
        var level = block.getLevel();
        if (level == null || !block.getBlockState().getValue(FirecrackerBlock.LIT)) {
            return;
        }

        long now = level.getGameTime();
        if (now % 3 == 0 && !Long.valueOf(now).equals(lastSpark.put(block, now))) {
            FirecrackerEffects.spark(level, Vec3.atLowerCornerOf(block.getBlockPos()).add(0.5, 0.16, 0.10));
        }
    }
}
