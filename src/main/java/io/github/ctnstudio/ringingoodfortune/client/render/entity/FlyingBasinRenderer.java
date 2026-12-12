package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import io.github.ctnstudio.ringingoodfortune.client.render.geo.PropGeoRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;

public class FlyingBasinRenderer<State extends EntityRenderState & GeoRenderState> extends PropGeoRenderer<FlyingBasinEntity, State> {
	public FlyingBasinRenderer(EntityRendererProvider.Context context) {
		super(context, new DynamicBasinModel(), 0.35F);
	}

	private static final DataTicket<Boolean> BUCKET = DataTicket.create("ring_in_good_fortune:bucket", Boolean.class);

	@Override
	public void addRenderData(FlyingBasinEntity entity, Void unused, State state, float partialTick) {
		super.addRenderData(entity, unused, state, partialTick);
		state.addGeckolibData(BUCKET, entity.isBucket());
	}

	private static final class DynamicBasinModel extends GeoModel<FlyingBasinEntity> {
		private static final Identifier BASIN_MODEL = ModGeoResources.model("iron_basin");
		private static final Identifier BASIN_TEXTURE = ModGeoResources.texture("iron_basin");
		private static final Identifier BUCKET_MODEL = ModGeoResources.model("iron_bucket");
		private static final Identifier BUCKET_TEXTURE = ModGeoResources.texture("iron_bucket");

		@Override
		public Identifier getModelResource(GeoRenderState state) {
			return state.getOrDefaultGeckolibData(BUCKET, false) ? BUCKET_MODEL : BASIN_MODEL;
		}

		@Override
		public Identifier getTextureResource(GeoRenderState state) {
			return state.getOrDefaultGeckolibData(BUCKET, false) ? BUCKET_TEXTURE : BASIN_TEXTURE;
		}

		@Override
		public Identifier getAnimationResource(FlyingBasinEntity animatable) {
			return SimpleGeoModel.EMPTY_ANIMATION;
		}
	}
}
