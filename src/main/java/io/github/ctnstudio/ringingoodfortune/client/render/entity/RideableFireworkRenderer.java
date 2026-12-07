package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.RideableFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class RideableFireworkRenderer extends GeoEntityRenderer<RideableFireworkEntity> {
    public RideableFireworkRenderer(EntityRendererProvider.Context context) {
        super(context, new SimpleGeoModel<>("big_firework"));
        this.shadowRadius = 0.4F;
    }

    @Override
    protected void applyRotations(RideableFireworkEntity animatable, PoseStack poseStack, float ageInTicks,
            float rotationYaw, float partialTick, float nativeScale) {
        if (animatable.isIgnited() && animatable.getFuseTicks() > 0) {
            float progress = 1.0F - (animatable.getFuseTicks() - partialTick)
                    / (float) RideableFireworkEntity.DEFAULT_FUSE_TICKS;
            float intensity = 0.025F + 0.035F * Mth.clamp(progress, 0.0F, 1.0F);
            float time = animatable.tickCount + partialTick;
            poseStack.translate(Math.sin(time * 2.7) * intensity, 0.0, Math.cos(time * 3.1) * intensity);
        }
        double pivot = EntityContactBoxes.pivotY(animatable);
        poseStack.translate(0.0, pivot, 0.0);
        poseStack.mulPose(EntityContactBoxes.rotation(animatable, partialTick));
        poseStack.translate(0.0, -pivot, 0.0);
    }
}
