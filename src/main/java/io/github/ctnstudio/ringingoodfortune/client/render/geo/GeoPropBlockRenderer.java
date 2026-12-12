package io.github.ctnstudio.ringingoodfortune.client.render.geo;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoBlockRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import io.github.ctnstudio.ringingoodfortune.common.blockentity.geo.GeoPropBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.resources.Identifier;

public class GeoPropBlockRenderer<State extends BlockEntityRenderState & GeoRenderState> extends GeoBlockRenderer<GeoPropBlockEntity, State> {
	public GeoPropBlockRenderer(BlockEntityRendererProvider.Context context) {
		super(context, new DynamicGeoPropModel());
	}

	private static final DataTicket<Identifier> MODEL = DataTicket.create("ring_in_good_fortune:block_model", Identifier.class);
	private static final DataTicket<Identifier> TEXTURE = DataTicket.create("ring_in_good_fortune:block_texture", Identifier.class);

	@Override
	public void addRenderData(GeoPropBlockEntity block, Void unused, State state, float partialTick) {
		super.addRenderData(block, unused, state, partialTick);
		state.addGeckolibData(MODEL, block.getModelResource());
		state.addGeckolibData(TEXTURE, block.getTextureResource());
	}

	private static final class DynamicGeoPropModel extends GeoModel<GeoPropBlockEntity> {
		@Override
		public Identifier getModelResource(GeoRenderState state) {
			return state.getGeckolibData(MODEL);
		}

		@Override
		public Identifier getTextureResource(GeoRenderState state) {
			return state.getGeckolibData(TEXTURE);
		}

		@Override
		public Identifier getAnimationResource(GeoPropBlockEntity animatable) {
			return SimpleGeoModel.EMPTY_ANIMATION;
		}
	}
}
