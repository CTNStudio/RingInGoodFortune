package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.TwoStageFirecrackerEntity;
import io.github.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class TwoStageFirecrackerModel extends GeoModel<TwoStageFirecrackerEntity> {
    private static final ResourceLocation MODEL = ModGeoResources.model("two_stage_firecracker");
    private static final ResourceLocation TEXTURE = ModGeoResources.texture("two_stage_firecracker");
    private static final ResourceLocation ANIMATION =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "animations/entity/two_stage_firecracker.animation.json");

    @Override
    public ResourceLocation getModelResource(TwoStageFirecrackerEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(TwoStageFirecrackerEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(TwoStageFirecrackerEntity animatable) {
        return ANIMATION;
    }
}
