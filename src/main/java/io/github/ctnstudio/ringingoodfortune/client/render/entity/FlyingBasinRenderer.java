package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class FlyingBasinRenderer extends GeoEntityRenderer<FlyingBasinEntity> {
    public FlyingBasinRenderer(EntityRendererProvider.Context context) {
        super(context, new DynamicBasinModel());
        this.shadowRadius = 0.35F;
    }

    @Override
    protected void applyRotations(FlyingBasinEntity animatable, PoseStack poseStack, float ageInTicks,
            float rotationYaw, float partialTick, float nativeScale) {
        double pivotY = EntityContactBoxes.pivotY(animatable);
        poseStack.translate(0.0, pivotY, 0.0);
        poseStack.mulPose(EntityContactBoxes.rotation(animatable, partialTick));
        poseStack.translate(0.0, -pivotY, EntityContactBoxes.basinOffsetZ(animatable));
        float scale = EntityContactBoxes.basinScale(animatable);
        poseStack.scale(scale, scale, scale);
    }

    private static final class DynamicBasinModel extends GeoModel<FlyingBasinEntity> {
        private static final ResourceLocation BASIN_MODEL =
                ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "geo/iron_basin.geo.json");
        private static final ResourceLocation BASIN_TEXTURE =
                ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "textures/geo/iron_basin.png");
        private static final ResourceLocation BUCKET_MODEL =
                ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "geo/iron_bucket.geo.json");
        private static final ResourceLocation BUCKET_TEXTURE =
                ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "textures/geo/iron_bucket.png");

        @Override
        public ResourceLocation getModelResource(FlyingBasinEntity animatable) {
            return animatable.isBucket() ? BUCKET_MODEL : BASIN_MODEL;
        }

        @Override
        public ResourceLocation getTextureResource(FlyingBasinEntity animatable) {
            return animatable.isBucket() ? BUCKET_TEXTURE : BASIN_TEXTURE;
        }

        @Override
        public ResourceLocation getAnimationResource(FlyingBasinEntity animatable) {
            return SimpleGeoModel.EMPTY_ANIMATION;
        }
    }
}
