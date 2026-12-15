package top.ctnstudio.yearecho.client.render.entity;

import com.geckolib.renderer.base.GeoRenderState;
import top.ctnstudio.yearecho.client.render.geo.PropGeoRenderer;
import top.ctnstudio.yearecho.common.entity.firework.TwoStageFirecrackerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public final class TwoStageFirecrackerRenderer<State extends EntityRenderState & GeoRenderState> extends PropGeoRenderer<TwoStageFirecrackerEntity, State> {
	public TwoStageFirecrackerRenderer(EntityRendererProvider.Context context) {
		super(context, new TwoStageFirecrackerModel(), 0.22F);
	}

}
