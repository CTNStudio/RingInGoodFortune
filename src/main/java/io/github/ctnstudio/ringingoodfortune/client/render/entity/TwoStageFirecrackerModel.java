package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.TwoStageFirecrackerEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class TwoStageFirecrackerModel extends GeoModel<TwoStageFirecrackerEntity> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "geo/entity/two_stage_firecracker.geo.json");
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "textures/entity/two_stage_firecracker.png");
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
