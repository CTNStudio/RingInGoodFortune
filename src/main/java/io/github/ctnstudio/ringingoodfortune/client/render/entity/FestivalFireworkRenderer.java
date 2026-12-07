package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FestivalFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class FestivalFireworkRenderer extends GeoEntityRenderer<FestivalFireworkEntity> {
    public FestivalFireworkRenderer(EntityRendererProvider.Context context) {
        super(context, new SimpleGeoModel<>("festival_firework"));
        this.shadowRadius = 0.25F;
    }

    @Override
    protected void applyRotations(FestivalFireworkEntity animatable, PoseStack poseStack, float ageInTicks,
            float rotationYaw, float partialTick, float nativeScale) {
        double pivot = EntityContactBoxes.pivotY(animatable);
        poseStack.translate(0.0, pivot, 0.0);
        poseStack.mulPose(EntityContactBoxes.rotation(animatable, partialTick));
        poseStack.translate(0.0, -pivot, 0.0);
    }
}
