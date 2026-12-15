package top.ctnstudio.ringingoodfortune.client.render.entity;

import com.geckolib.renderer.base.GeoRenderState;
import top.ctnstudio.ringingoodfortune.client.render.geo.PropGeoRenderer;
import top.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import top.ctnstudio.ringingoodfortune.common.entity.firework.LargeFireworkTubeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class LargeFireworkTubeRenderer<State extends EntityRenderState & GeoRenderState> extends PropGeoRenderer<LargeFireworkTubeEntity, State> {
	public LargeFireworkTubeRenderer(EntityRendererProvider.Context context) {
		super(context, new SimpleGeoModel<>("firework_tube_large"), 0.4F);
	}

}
