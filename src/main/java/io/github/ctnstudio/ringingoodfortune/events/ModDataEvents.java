package io.github.ctnstudio.ringingoodfortune.events;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.data.ModDataGenerators;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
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
