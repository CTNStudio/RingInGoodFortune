package top.ctnstudio.yearecho.client.render.entity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.client.render.geo.SimpleGeoModel;
import top.ctnstudio.yearecho.common.entity.festival.NianBeast;
import top.ctnstudio.yearecho.common.resource.ModGeoResources;

public final class NianBeastRenderer<State extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<NianBeast, State> {
	public NianBeastRenderer(EntityRendererProvider.Context context) {
		super(context, new SimpleGeoModel<>(ModGeoResources.model("nian_beast"), ModGeoResources.texture("nian_beast"),
				YearEcho.identifier("entity/nian_beast")));
	}
}
