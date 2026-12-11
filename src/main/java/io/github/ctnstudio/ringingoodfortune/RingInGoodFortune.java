package io.github.ctnstudio.ringingoodfortune;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModCreativeModeTabs;
import io.github.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlockEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModRecipeSerializers;

@Mod(RingInGoodFortune.MOD_ID)
public final class RingInGoodFortune {
    public static final String MOD_ID = "ring_in_good_fortune";

    public RingInGoodFortune(IEventBus modBus) {
        ModDataComponents.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModItems.register(modBus);
        ModBlockEntityTypes.BLOCK_ENTITIES.register(modBus);
        ModEntityTypes.register(modBus);
        ModCriteriaTriggers.register(modBus);
        ModRecipeSerializers.register(modBus);
        ModCreativeModeTabs.register(modBus);
    }
}
