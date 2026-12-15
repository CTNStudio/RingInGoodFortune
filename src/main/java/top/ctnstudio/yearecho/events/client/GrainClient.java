package top.ctnstudio.yearecho.events.client;

import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import top.ctnstudio.yearecho.client.granular.GrainConfig;
import top.ctnstudio.yearecho.client.granular.GrainScreen;

public final class GrainClient {
	public static void register() {
		var context = ModLoadingContext.get();
		context.registerConfig(ModConfig.Type.CLIENT, GrainConfig.SPEC);
		context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
				() -> new ConfigScreenHandler.ConfigScreenFactory(GrainScreen::new));
	}
}
