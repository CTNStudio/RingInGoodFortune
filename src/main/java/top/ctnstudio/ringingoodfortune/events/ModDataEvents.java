package top.ctnstudio.ringingoodfortune.events;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.data.ModDataGenerators;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
public final class ModDataEvents {
	@SubscribeEvent
	public static void gatherData(GatherDataEvent event) {
		ModDataGenerators.gather(event);
	}
}
