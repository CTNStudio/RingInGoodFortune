package top.ctnstudio.yearecho.events.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.client.granular.GrainConfig;
import top.ctnstudio.yearecho.client.granular.GrainScreen;

@Mod(value = YearEcho.MOD_ID, dist = Dist.CLIENT)
public final class GrainClient {
	public GrainClient(ModContainer container) {
		container.registerConfig(ModConfig.Type.CLIENT, GrainConfig.SPEC);
		container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new GrainScreen(parent));
	}
}
