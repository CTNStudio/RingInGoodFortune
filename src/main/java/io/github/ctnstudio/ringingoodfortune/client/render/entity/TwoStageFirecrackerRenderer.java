package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.TwoStageFirecrackerEntity;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class TwoStageFirecrackerRenderer extends GeoEntityRenderer<TwoStageFirecrackerEntity> {
    public TwoStageFirecrackerRenderer(EntityRendererProvider.Context context) {
        super(context, new TwoStageFirecrackerModel());
        this.shadowRadius = 0.22F;
    }

    @Override
    protected void applyRotations(TwoStageFirecrackerEntity animatable, PoseStack poseStack, float ageInTicks,
            float rotationYaw, float partialTick, float nativeScale) {
        double pivot = EntityContactBoxes.pivotY(animatable);
        poseStack.translate(0.0, pivot, 0.0);
        poseStack.mulPose(EntityContactBoxes.rotation(animatable, partialTick));
        poseStack.translate(0.0, -pivot, 0.0);
    }
}
