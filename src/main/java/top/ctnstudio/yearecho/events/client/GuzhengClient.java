package top.ctnstudio.yearecho.events.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.client.festival.GuzhengScreen;
import top.ctnstudio.yearecho.registry.GuzhengMenus;

@EventBusSubscriber(modid = YearEcho.MOD_ID, value = Dist.CLIENT)
public final class GuzhengClient {
	@SubscribeEvent
	public static void register(RegisterMenuScreensEvent event) {
		event.register(GuzhengMenus.GUZHENG.get(), GuzhengScreen::new);
	}
}
