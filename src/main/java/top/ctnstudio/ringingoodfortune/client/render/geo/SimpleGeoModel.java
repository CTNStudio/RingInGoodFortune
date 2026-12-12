package top.ctnstudio.ringingoodfortune.client.render.geo;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import net.minecraft.resources.Identifier;

public class SimpleGeoModel<T extends GeoAnimatable> extends GeoModel<T> {
	public static final Identifier EMPTY_ANIMATION = RingInGoodFortune.identifier("empty");

	private final Identifier modelLocation;
	private final Identifier textureLocation;
	private final Identifier animationLocation;

	public SimpleGeoModel(String modelName) {
		this(
				ModGeoResources.model(modelName),
				ModGeoResources.texture(modelName),
				EMPTY_ANIMATION
		);
	}

	public SimpleGeoModel(Identifier modelLocation, Identifier textureLocation,
	                      Identifier animationLocation) {
		this.modelLocation = modelLocation;
		this.textureLocation = textureLocation;
		this.animationLocation = animationLocation;
	}

	@Override
	public Identifier getModelResource(GeoRenderState state) {
		return modelLocation;
	}

	@Override
	public Identifier getTextureResource(GeoRenderState state) {
		return textureLocation;
	}

	@Override
	public Identifier getAnimationResource(T animatable) {
		return animationLocation;
	}
}
