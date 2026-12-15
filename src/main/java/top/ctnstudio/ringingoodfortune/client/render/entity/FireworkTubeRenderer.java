package top.ctnstudio.ringingoodfortune.client.render.entity;

import com.geckolib.renderer.base.GeoRenderState;
import top.ctnstudio.ringingoodfortune.client.render.geo.PropGeoRenderer;
import top.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import top.ctnstudio.ringingoodfortune.common.entity.firework.FireworkTubeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class FireworkTubeRenderer<State extends EntityRenderState & GeoRenderState> extends PropGeoRenderer<FireworkTubeEntity, State> {
	public FireworkTubeRenderer(EntityRendererProvider.Context context) {
		this(context, "firework_tube_normal");
	}

	public FireworkTubeRenderer(EntityRendererProvider.Context context, String model) {
		super(context, new SimpleGeoModel<>(model), 0.25F);
	}

}
