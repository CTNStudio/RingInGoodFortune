package top.ctnstudio.ringingoodfortune.client.render.entity;

import com.geckolib.renderer.base.GeoRenderState;
import top.ctnstudio.ringingoodfortune.client.render.geo.PropGeoRenderer;
import top.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import top.ctnstudio.ringingoodfortune.common.entity.firework.FestivalFireworkEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class FestivalFireworkRenderer<State extends EntityRenderState & GeoRenderState> extends PropGeoRenderer<FestivalFireworkEntity, State> {
	public FestivalFireworkRenderer(EntityRendererProvider.Context context) {
		this(context, "festival_firework");
	}

	public FestivalFireworkRenderer(EntityRendererProvider.Context context, String model) {
		super(context, new SimpleGeoModel<>(model), 0.25F);
	}

}
