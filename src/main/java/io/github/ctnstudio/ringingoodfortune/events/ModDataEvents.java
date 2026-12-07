package io.github.ctnstudio.ringingoodfortune.events;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.data.ModDataGenerators;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
public final class ModDataEvents {
    private ModDataEvents() {}

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        ModDataGenerators.gather(event);
    }
}
