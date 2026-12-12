package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import com.geckolib.renderer.base.GeoRenderState;
import io.github.ctnstudio.ringingoodfortune.client.render.geo.PropGeoRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FestivalFireworkEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class FestivalFireworkRenderer<State extends EntityRenderState & GeoRenderState> extends PropGeoRenderer<FestivalFireworkEntity, State> {
	public FestivalFireworkRenderer(EntityRendererProvider.Context context) {
		super(context, new SimpleGeoModel<>("festival_firework"), 0.25F);
	}

}
