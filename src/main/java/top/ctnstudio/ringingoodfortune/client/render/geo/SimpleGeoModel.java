package top.ctnstudio.ringingoodfortune.client.render.geo;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;

public class SimpleGeoModel<T extends GeoAnimatable> extends GeoModel<T> {
	public static final ResourceLocation EMPTY_ANIMATION = RingInGoodFortune.identifier("animations/empty.animation.json");

	private final ResourceLocation modelLocation;
	private final ResourceLocation textureLocation;
	private final ResourceLocation animationLocation;

	public SimpleGeoModel(String modelName) {
		this(
				ModGeoResources.model(modelName),
				ModGeoResources.texture(modelName),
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
