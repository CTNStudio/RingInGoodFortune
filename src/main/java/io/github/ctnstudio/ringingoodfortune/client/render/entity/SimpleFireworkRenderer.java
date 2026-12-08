package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock.Kind;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.SimpleFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class SimpleFireworkRenderer extends GeoEntityRenderer<SimpleFireworkEntity> {
    private static final String CRACKER_BONE_PREFIX = "cracker_";

    public SimpleFireworkRenderer(EntityRendererProvider.Context context, Kind kind) {
        super(context, new SimpleGeoModel<>(kind.getSerializedName()));
        this.shadowRadius = 0.22F;
    }

    @Override
    protected void applyRotations(SimpleFireworkEntity animatable, PoseStack poseStack, float ageInTicks,
            float rotationYaw, float partialTick, float nativeScale) {
        double pivot = EntityContactBoxes.pivotY(animatable);
        poseStack.translate(0.0, pivot, 0.0);
        poseStack.mulPose(EntityContactBoxes.rotation(animatable, partialTick));
        poseStack.translate(0.0, -pivot, 0.0);
    }

    @Override
    public void preRender(PoseStack poseStack, SimpleFireworkEntity animatable, BakedGeoModel model,
            @Nullable MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, boolean isReRender,
            float partialTick, int packedLight, int packedOverlay, int colour) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender,
                partialTick, packedLight, packedOverlay, colour);
        if (animatable.kind() == Kind.FIRECRACKER_STRING) {
            int popped = animatable.getPoppedCount();
            for (int index = 0; index < SimpleFireworkEntity.STRING_CRACKER_COUNT; index++) {
                GeoBone bone = model.getBone(CRACKER_BONE_PREFIX + index).orElse(null);
                if (bone != null) {
                    bone.setHidden(index < popped);
                }
            }
        }
    }
}
