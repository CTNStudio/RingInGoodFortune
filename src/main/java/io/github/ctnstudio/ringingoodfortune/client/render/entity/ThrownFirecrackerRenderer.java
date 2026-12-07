package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ThrownFirecrackerRenderer extends GeoEntityRenderer<ThrownFirecracker> {
    public ThrownFirecrackerRenderer(EntityRendererProvider.Context context) {
        super(context, new SimpleGeoModel<>("firecracker"));
        this.shadowRadius = 0.15F;
    }

    @Override
    protected void applyRotations(ThrownFirecracker animatable, PoseStack poseStack, float ageInTicks,
            float rotationYaw, float partialTick, float nativeScale) {
        double pivotY = EntityContactBoxes.pivotY(animatable);
        poseStack.translate(0.0, pivotY, 0.0);
        poseStack.mulPose(EntityContactBoxes.rotation(animatable, partialTick));
        poseStack.translate(0.0, -pivotY, 0.0);
    }
}
