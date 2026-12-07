package io.github.ctnstudio.ringingoodfortune.events;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FireworkBurstPayload;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.TwoStageBurstPayload;
import io.github.ctnstudio.ringingoodfortune.network.serverbound.FireworkAimPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class FirecrackerPayloadEvents {
    private FirecrackerPayloadEvents() {}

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
        FireworkAimPayload.register(event);
    }
}
