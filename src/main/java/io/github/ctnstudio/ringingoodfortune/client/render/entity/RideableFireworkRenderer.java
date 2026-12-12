package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import com.geckolib.renderer.base.GeoRenderState;
import io.github.ctnstudio.ringingoodfortune.client.render.geo.PropGeoRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.RideableFireworkEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class RideableFireworkRenderer<State extends EntityRenderState & GeoRenderState> extends PropGeoRenderer<RideableFireworkEntity, State> {
	public RideableFireworkRenderer(EntityRendererProvider.Context context) {
		super(context, new SimpleGeoModel<>("big_firework"), 0.4F);
	}

}
