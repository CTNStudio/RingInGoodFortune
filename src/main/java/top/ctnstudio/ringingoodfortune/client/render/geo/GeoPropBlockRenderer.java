package top.ctnstudio.ringingoodfortune.client.render.geo;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import top.ctnstudio.ringingoodfortune.common.blockentity.geo.GeoPropBlockEntity;

public class GeoPropBlockRenderer extends GeoBlockRenderer<GeoPropBlockEntity> {
	public GeoPropBlockRenderer(BlockEntityRendererProvider.Context context) {
		super(new DynamicGeoPropModel());
	}

	private static final class DynamicGeoPropModel extends GeoModel<GeoPropBlockEntity> {
		@Override
		public ResourceLocation getModelResource(GeoPropBlockEntity animatable) {
			return animatable.getModelResource();
		}

		@Override
		public ResourceLocation getTextureResource(GeoPropBlockEntity animatable) {
			return animatable.getTextureResource();
		}

		@Override
		public ResourceLocation getAnimationResource(GeoPropBlockEntity animatable) {
			return SimpleGeoModel.EMPTY_ANIMATION;
		}
	}
}
