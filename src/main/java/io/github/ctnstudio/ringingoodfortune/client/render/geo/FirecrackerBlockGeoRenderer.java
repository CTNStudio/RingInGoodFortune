package io.github.ctnstudio.ringingoodfortune.client.render.geo;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.client.effect.firecracker.FirecrackerEffects;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class FirecrackerBlockGeoRenderer extends GeoBlockRenderer<FirecrackerBlockEntity> {
    private static final ResourceLocation MATCH_MODEL =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "geo/match_cracker.geo.json");
    private static final ResourceLocation MATCH_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "textures/geo/match_cracker.png");
    private static final ResourceLocation WATER_MODEL =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "geo/water_firecracker.geo.json");
    private static final ResourceLocation WATER_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "textures/geo/water_firecracker.png");

    private final Map<FirecrackerBlockEntity, Long> lastSpark = new WeakHashMap<>();

    public FirecrackerBlockGeoRenderer(BlockEntityRendererProvider.Context context) {
        super(new FirecrackerGeoModel());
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
            boolean match = block.getBlockState().is(ModBlocks.MATCH_CRACKER.get());
            Vec3 offset = match ? new Vec3(0.5, 0.16, 0.10) : new Vec3(0.5, 15.5 / 16.0, 0.5);
            FirecrackerEffects.spark(level, Vec3.atLowerCornerOf(block.getBlockPos()).add(offset));
        }
    }

    private static final class FirecrackerGeoModel extends SimpleGeoModel<FirecrackerBlockEntity> {
        private FirecrackerGeoModel() {
            super("firecracker");
        }

        @Override
        public ResourceLocation getModelResource(FirecrackerBlockEntity animatable) {
            if (animatable.getBlockState().is(ModBlocks.WATER_FIRECRACKER.get())) {
                return WATER_MODEL;
            }
            return animatable.getBlockState().is(ModBlocks.MATCH_CRACKER.get())
                    ? MATCH_MODEL : super.getModelResource(animatable);
        }

        @Override
        public ResourceLocation getTextureResource(FirecrackerBlockEntity animatable) {
            if (animatable.getBlockState().is(ModBlocks.WATER_FIRECRACKER.get())) {
                return WATER_TEXTURE;
            }
            return animatable.getBlockState().is(ModBlocks.MATCH_CRACKER.get())
                    ? MATCH_TEXTURE : super.getTextureResource(animatable);
        }
    }
}
