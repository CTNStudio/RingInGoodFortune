package top.ctnstudio.yearecho.events.client;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.client.gui.RedEnvelopeScreen;
import top.ctnstudio.yearecho.client.render.geo.SimpleGeoModel;
import top.ctnstudio.yearecho.common.entity.festival.FestivalChild;
import top.ctnstudio.yearecho.common.item.festival.RedEnvelopeItem;
import top.ctnstudio.yearecho.common.resource.ModGeoResources;
import top.ctnstudio.yearecho.registry.EnvelopeMenus;
import top.ctnstudio.yearecho.registry.ModEntityTypes;
import top.ctnstudio.yearecho.registry.ModItems;

public final class FestivalGiftClient {
	public static void setup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> MenuScreens.register(EnvelopeMenus.RED_ENVELOPE.get(), RedEnvelopeScreen::new));
		event.enqueueWork(() -> ItemProperties.register(ModItems.RED_ENVELOPE.get(), YearEcho.identifier("sealed"),
				(stack, level, entity, seed) -> RedEnvelopeItem.sealed(stack) ? 1 : 0));
	}

	public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(ModEntityTypes.FESTIVAL_CHILD.get(), context -> new GeoEntityRenderer<>(context,
				new SimpleGeoModel<FestivalChild>(ModGeoResources.model("festival_child"), ModGeoResources.texture("festival_child"),
						YearEcho.identifier("animations/entity/festival_child.animation.json"))));
	}
}
