package top.ctnstudio.yearecho.events.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.client.festival.GuzhengScreen;
import top.ctnstudio.yearecho.registry.GuzhengMenus;

@EventBusSubscriber(modid = YearEcho.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class GuzhengClient {
	@SubscribeEvent
	public static void register(FMLClientSetupEvent event) {
		event.enqueueWork(() -> MenuScreens.register(GuzhengMenus.GUZHENG.get(), GuzhengScreen::new));
	}
}
