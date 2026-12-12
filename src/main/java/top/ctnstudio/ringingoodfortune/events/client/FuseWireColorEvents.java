package top.ctnstudio.ringingoodfortune.events.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.client.render.blockentity.FuseWireTintSource;
import top.ctnstudio.ringingoodfortune.registry.RGFBlocks;

import java.util.List;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, value = Dist.CLIENT)
public final class FuseWireColorEvents {
	@SubscribeEvent
	public static void registerBlockColors(RegisterColorHandlersEvent.BlockTintSources event) {
		event.register(List.of(FuseWireTintSource.INSTANCE),
				RGFBlocks.FUSE.get(), RGFBlocks.FAST_FUSE.get(), RGFBlocks.STRONG_FUSE.get());
	}
}
