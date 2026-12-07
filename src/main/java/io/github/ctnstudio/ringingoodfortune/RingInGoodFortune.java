package io.github.ctnstudio.ringingoodfortune;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import io.github.ctnstudio.ringingoodfortune.firecracker.FirecrackerContent;

@Mod(RingInGoodFortune.MOD_ID)
public final class RingInGoodFortune {
    public static final String MOD_ID = "ring_in_good_fortune";

    public RingInGoodFortune(IEventBus modBus) {
        FirecrackerContent.register(modBus);
    }
}
