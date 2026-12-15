package top.ctnstudio.yearecho.client.render.entity;

import com.geckolib.renderer.base.GeoRenderState;
import top.ctnstudio.yearecho.client.render.geo.PropGeoRenderer;
import top.ctnstudio.yearecho.client.render.geo.SimpleGeoModel;
import top.ctnstudio.yearecho.common.entity.firework.LargeFireworkTubeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class LargeFireworkTubeRenderer<State extends EntityRenderState & GeoRenderState> extends PropGeoRenderer<LargeFireworkTubeEntity, State> {
	public LargeFireworkTubeRenderer(EntityRendererProvider.Context context) {
		super(context, new SimpleGeoModel<>("firework_tube_large"), 0.4F);
	}

}
