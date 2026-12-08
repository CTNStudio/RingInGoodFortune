package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ThrownFirecrackerRenderer extends GeoEntityRenderer<ThrownFirecracker> {
    private static final ResourceLocation MATCH_MODEL =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "geo/match_cracker.geo.json");
    private static final ResourceLocation MATCH_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "textures/geo/match_cracker.png");
    private static final ResourceLocation WATER_MODEL =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "geo/water_firecracker.geo.json");
    private static final ResourceLocation WATER_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "textures/geo/water_firecracker.png");

    public ThrownFirecrackerRenderer(EntityRendererProvider.Context context) {
        super(context, new ThrownFirecrackerGeoModel());
        this.shadowRadius = 0.15F;
    }

    @Override
    public void render(ThrownFirecracker entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        Vec3 center = entity.getBoundingBox().getCenter();
        int raised = LevelRenderer.getLightColor(entity.level(),
                BlockPos.containing(center.x, Math.max(center.y, entity.getY()) + 0.18, center.z));
        int blockLight = Math.max(LightTexture.block(packedLight), LightTexture.block(raised));
        int skyLight = Math.max(LightTexture.sky(packedLight), LightTexture.sky(raised));
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, LightTexture.pack(blockLight, skyLight));
    }

    @Override
    protected void applyRotations(ThrownFirecracker animatable, PoseStack poseStack, float ageInTicks,
            float rotationYaw, float partialTick, float nativeScale) {
        double pivotY = EntityContactBoxes.pivotY(animatable);
        poseStack.translate(0.0, pivotY, 0.0);
        poseStack.mulPose(EntityContactBoxes.rotation(animatable, partialTick));
        poseStack.translate(0.0, -pivotY, 0.0);
    }

    private static final class ThrownFirecrackerGeoModel extends SimpleGeoModel<ThrownFirecracker> {
        private ThrownFirecrackerGeoModel() {
            super("firecracker");
        }

        @Override
        public ResourceLocation getModelResource(ThrownFirecracker animatable) {
            if (FirecrackerWaterproof.isFloating(animatable.getItem())) {
                return WATER_MODEL;
            }
            return animatable.isMatchCracker() ? MATCH_MODEL : super.getModelResource(animatable);
        }

        @Override
        public ResourceLocation getTextureResource(ThrownFirecracker animatable) {
            if (FirecrackerWaterproof.isFloating(animatable.getItem())) {
                return WATER_TEXTURE;
            }
            return animatable.isMatchCracker() ? MATCH_TEXTURE : super.getTextureResource(animatable);
        }
    }
}
