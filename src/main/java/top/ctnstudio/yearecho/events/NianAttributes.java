package top.ctnstudio.yearecho.events;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.entity.festival.NianBeast;
import top.ctnstudio.yearecho.registry.ModEntityTypes;

@EventBusSubscriber(modid = YearEcho.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class NianAttributes {
	private NianAttributes() {}

	@SubscribeEvent
	public static void register(EntityAttributeCreationEvent event) {
		event.put(ModEntityTypes.NIAN_BEAST.get(), NianBeast.attributes().build());
	}
}
