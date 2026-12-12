package top.ctnstudio.ringingoodfortune.client.render.geo;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoBlockRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import top.ctnstudio.ringingoodfortune.common.blockentity.geo.GeoPropBlockEntity;

public class GeoPropBlockRenderer extends GeoBlockRenderer<GeoPropBlockEntity, GeoBlockRenderState> {
	private static final DataTicket<Identifier> MODEL = DataTicket.create("rig_geo_prop_model", Identifier.class);
	private static final DataTicket<Identifier> TEXTURE = DataTicket.create("rig_geo_prop_texture", Identifier.class);

	public GeoPropBlockRenderer(BlockEntityRendererProvider.Context context) {
		super(context, new DynamicGeoPropModel());
	}

	@Override
	public GeoBlockRenderState createRenderState() {
		return new GeoBlockRenderState();
	}

	@Override
	public void extractRenderState(
			GeoPropBlockEntity blockEntity,
			GeoBlockRenderState renderState,
			float partialTick,
			Vec3 cameraPosition,
			ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(blockEntity, renderState, partialTick, cameraPosition, breakProgress);
		renderState.addGeckolibData(MODEL, blockEntity.getModelResource());
		renderState.addGeckolibData(TEXTURE, blockEntity.getTextureResource());
	}

	private static final class DynamicGeoPropModel extends GeoModel<GeoPropBlockEntity> {
		@Override
		public Identifier getModelResource(GeoRenderState renderState) {
			return renderState.getGeckolibData(MODEL);
		}

		@Override
		public Identifier getTextureResource(GeoRenderState renderState) {
			return renderState.getGeckolibData(TEXTURE);
		}

		@Override
		public Identifier getAnimationResource(GeoPropBlockEntity animatable) {
			return SimpleGeoModel.EMPTY_ANIMATION;
		}
	}
}
