package top.ctnstudio.ringingoodfortune.client.render.geo;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;

public class SimpleGeoModel<T extends GeoAnimatable> extends GeoModel<T> {
	public static final Identifier EMPTY_ANIMATION = RingInGoodFortune.id("empty");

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

	public SimpleGeoModel(
			Identifier modelLocation,
			Identifier textureLocation,
			Identifier animationLocation) {
		this.modelLocation = modelLocation;
		this.textureLocation = textureLocation;
		this.animationLocation = animationLocation;
	}

	@Override
	public @NonNull Identifier getModelResource(@NonNull GeoRenderState renderState) {
		return modelLocation;
	}

	@Override
	public @NonNull Identifier getTextureResource(@NonNull GeoRenderState renderState) {
		return textureLocation;
	}

	@Override
	public @NonNull Identifier getAnimationResource(@NonNull T animatable) {
		return animationLocation;
	}
}
