package io.github.ctnstudio.ringingoodfortune.client.render.geo;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ctnstudio.ringingoodfortune.client.effect.firecracker.FirecrackerEffects;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class FirecrackerBlockGeoRenderer extends GeoBlockRenderer<FirecrackerBlockEntity> {
    private final Map<FirecrackerBlockEntity, Long> lastSpark = new WeakHashMap<>();

    public FirecrackerBlockGeoRenderer(BlockEntityRendererProvider.Context context) {
        super(new SimpleGeoModel<>("firecracker"));
    }

    @Override
    public void render(FirecrackerBlockEntity block, float partialTick, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay) {
        super.render(block, partialTick, pose, buffers, light, overlay);

        Level level = block.getLevel();
        if (level == null || !block.getBlockState().getValue(FirecrackerBlock.LIT)) {
            return;
        }

        long now = level.getGameTime();
        if (now % 3 == 0 && !Long.valueOf(now).equals(lastSpark.put(block, now))) {
            FirecrackerEffects.spark(level, Vec3.atLowerCornerOf(block.getBlockPos()).add(0.5, 0.16, 0.10));
        }
    }
}
