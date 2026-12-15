package top.ctnstudio.ringingoodfortune.events.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.client.granular.GrainConfig;
import top.ctnstudio.ringingoodfortune.client.granular.GrainScreen;

@Mod(value = RingInGoodFortune.MOD_ID, dist = Dist.CLIENT)
public final class GrainClient {
	public GrainClient(ModContainer container) {
		container.registerConfig(ModConfig.Type.CLIENT, GrainConfig.SPEC);
		container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new GrainScreen(parent));
	}
}
