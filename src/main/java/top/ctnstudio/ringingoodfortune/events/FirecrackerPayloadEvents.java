package top.ctnstudio.ringingoodfortune.events;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload;
import top.ctnstudio.ringingoodfortune.network.clientbound.FireworkBurstPayload;
import top.ctnstudio.ringingoodfortune.network.clientbound.TwoStageBurstPayload;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class FirecrackerPayloadEvents {
	@SubscribeEvent
	public static void registerPayload(RegisterPayloadHandlersEvent event) {
		FirecrackerBurstPayload.register(event, (payload, context) -> {
			throw new IllegalStateException("Clientbound firecracker effect received on a dedicated server");
		});
		FireworkBurstPayload.register(event, (payload, context) -> {
			throw new IllegalStateException("Clientbound firework effect received on a dedicated server");
		});
		TwoStageBurstPayload.register(event, (payload, context) -> {
			throw new IllegalStateException("Clientbound two-stage firecracker effect received on a dedicated server");
		});
	}
}
