package io.github.ctnstudio.ringingoodfortune.client.render.geo;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;

public class SimpleGeoModel<T extends GeoAnimatable> extends GeoModel<T> {
    public static final ResourceLocation EMPTY_ANIMATION =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "animations/empty.animation.json");

    private final ResourceLocation modelLocation;
    private final ResourceLocation textureLocation;
    private final ResourceLocation animationLocation;

    public SimpleGeoModel(String modelName) {
        this(
                ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "geo/" + modelName + ".geo.json"),
                ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "textures/geo/" + modelName + ".png"),
                EMPTY_ANIMATION
        );
    }

    public SimpleGeoModel(ResourceLocation modelLocation, ResourceLocation textureLocation,
            ResourceLocation animationLocation) {
        this.modelLocation = modelLocation;
        this.textureLocation = textureLocation;
        this.animationLocation = animationLocation;
    }

    @Override
    public ResourceLocation getModelResource(T animatable) {
        return modelLocation;
    }

    @Override
    public ResourceLocation getTextureResource(T animatable) {
        return textureLocation;
    }

    @Override
    public ResourceLocation getAnimationResource(T animatable) {
        return animationLocation;
    }
}
