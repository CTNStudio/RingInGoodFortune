package io.github.ctnstudio.ringingoodfortune;

import io.github.ctnstudio.ringingoodfortune.gametest.PropPhysicsGameTests;
import io.github.ctnstudio.ringingoodfortune.registry.*;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(RingInGoodFortune.MOD_ID)
public final class RingInGoodFortune {
	public static final String MOD_ID = "ring_in_good_fortune";

	public RingInGoodFortune(IEventBus modBus) {
		ModDataComponents.SERIALIZERS.register(modBus);
		ModDataComponents.COMPONENTS.register(modBus);
		ModBlocks.BLOCKS.register(modBus);
		ModItems.ITEMS.register(modBus);
		ModBlockEntityTypes.BLOCK_ENTITIES.register(modBus);
		ModEntityTypes.ENTITIES.register(modBus);
		ModCriteriaTriggers.TRIGGERS.register(modBus);
		ModRecipeSerializers.SERIALIZERS.register(modBus);
		ModCreativeModeTabs.register(modBus);
		PropPhysicsGameTests.register(modBus);
	}

	public static Identifier identifier(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
