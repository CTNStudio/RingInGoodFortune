package top.ctnstudio.yearecho;

import top.ctnstudio.yearecho.gametest.PropPhysicsGameTests;
import top.ctnstudio.yearecho.registry.*;
import top.ctnstudio.yearecho.events.FestivalChildAttributes;
import top.ctnstudio.yearecho.network.serverbound.SealEnvelopePayload;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(YearEcho.MOD_ID)
public final class YearEcho {
	public static final String MOD_ID = "yearecho";

	public YearEcho(IEventBus modBus) {
		ModDataComponents.SERIALIZERS.register(modBus);
		ModDataComponents.COMPONENTS.register(modBus);
		ModBlocks.BLOCKS.register(modBus);
		ModItems.ITEMS.register(modBus);
		ModSounds.SOUNDS.register(modBus);
		ModBlockEntityTypes.BLOCK_ENTITIES.register(modBus);
		ModEntityTypes.ENTITIES.register(modBus);
		EnvelopeMenus.MENUS.register(modBus);
		modBus.addListener(FestivalChildAttributes::register);
		modBus.addListener(SealEnvelopePayload::register);
		GuzhengMenus.MENUS.register(modBus);
		ModCriteriaTriggers.TRIGGERS.register(modBus);
		ModRecipeSerializers.SERIALIZERS.register(modBus);
		ModCreativeModeTabs.register(modBus);
		PropPhysicsGameTests.register(modBus);
	}

	public static Identifier identifier(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
