package top.ctnstudio.ringingoodfortune;

import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import top.ctnstudio.ringingoodfortune.gametest.PropPhysicsGameTests;
import top.ctnstudio.ringingoodfortune.registry.*;

@Mod(RingInGoodFortune.MOD_ID)
public final class RingInGoodFortune {
	public static final String MOD_ID = "ring_in_good_fortune";

	public RingInGoodFortune(IEventBus modBus) {
		RGFDataComponents.COMPONENTS.register(modBus);
		RGFDataSerializers.SERIALIZERS.register(modBus);
		RGFBlocks.BLOCKS.register(modBus);
		RGFItems.ITEMS.register(modBus);
		RGFBlockEntityTypes.BLOCK_ENTITIES.register(modBus);
		RGFEntityTypes.ENTITIES.register(modBus);
		RGFCriteriaTriggers.TRIGGERS.register(modBus);
		RGFRecipeSerializers.SERIALIZERS.register(modBus);
		RGFCreativeModeTabs.register(modBus);
		PropPhysicsGameTests.TICKET_TYPES.register(modBus);
		PropPhysicsGameTests.TEST_FUNCTIONS.register(modBus);
		modBus.addListener(PropPhysicsGameTests::registerTests);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
