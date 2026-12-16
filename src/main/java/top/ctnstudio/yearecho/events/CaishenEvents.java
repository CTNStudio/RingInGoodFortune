package top.ctnstudio.yearecho.events;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.entity.festival.Caishen;
import top.ctnstudio.yearecho.registry.ModEntityTypes;

@EventBusSubscriber(modid = YearEcho.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class CaishenEvents {
	@SubscribeEvent
	public static void attributes(EntityAttributeCreationEvent event) {
		event.put(ModEntityTypes.CAISHEN.get(), Caishen.attributes().build());
	}
}
