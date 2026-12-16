package top.ctnstudio.yearecho.client.render.geo;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.client.event.EntityRenderersEvent;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.entity.festival.Caishen;
import top.ctnstudio.yearecho.common.resource.ModGeoResources;
import top.ctnstudio.yearecho.registry.ModEntityTypes;

public final class CaishenRenderer extends GeoEntityRenderer<Caishen> {
	public CaishenRenderer(EntityRendererProvider.Context context) {
		super(context, new SimpleGeoModel<>(ModGeoResources.model("caishen"), ModGeoResources.texture("caishen"),
				YearEcho.identifier("animations/entity/caishen.animation.json")));
	}

	public static void register(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(ModEntityTypes.CAISHEN.get(), CaishenRenderer::new);
		event.registerEntityRenderer(ModEntityTypes.CAISHEN_PROJECTILE.get(), context -> new ThrownItemRenderer<>(context, 1.5F, true));
	}
}
