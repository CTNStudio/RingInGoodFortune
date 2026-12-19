package top.ctnstudio.yearecho.events.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.block.firecracker.FuseWireBlock;
import top.ctnstudio.yearecho.registry.ModBlocks;

@EventBusSubscriber(modid = YearEcho.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class FuseWireColorEvents {
	@SubscribeEvent
	public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
		event.register((state, level, pos, tintIndex) ->
						tintIndex == 0 && state.getBlock() instanceof FuseWireBlock wire
								? 0xFF000000 | wire.tier().colorRgb() : -1,
				ModBlocks.GREEN_FUSE.get(), ModBlocks.YELLOW_FUSE.get(), ModBlocks.RED_FUSE.get(), ModBlocks.WHITE_FUSE.get());
	}
}
