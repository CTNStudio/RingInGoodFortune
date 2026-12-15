package top.ctnstudio.yearecho.events;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.data.ModDataGenerators;

@EventBusSubscriber(modid = YearEcho.MOD_ID)
public final class ModDataEvents {
	@SubscribeEvent
	public static void gatherClientData(GatherDataEvent.Client event) {
		ModDataGenerators.gatherClient(event);
	}

	@SubscribeEvent
	public static void gatherServerData(GatherDataEvent.Server event) {
		ModDataGenerators.gatherServer(event);
	}
}
