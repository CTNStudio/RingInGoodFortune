package top.ctnstudio.yearecho;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import top.ctnstudio.yearecho.registry.*;

@Mod(YearEcho.MOD_ID)
public final class YearEcho {
	public static final String MOD_ID = "yearecho";

	public YearEcho(IEventBus modBus) {
		YearEchoDataComponents.COMPONENTS.register(modBus);
		YearEchoBlocks.BLOCKS.register(modBus);
		YearEchoItems.ITEMS.register(modBus);
		YearEchoSounds.SOUNDS.register(modBus);
		YearEchoBlockEntityTypes.BLOCK_ENTITIES.register(modBus);
		YearEchoEntityTypes.ENTITIES.register(modBus);
		YearEchoCriteriaTriggers.TRIGGERS.register(modBus);
		YearEchoRecipeSerializers.SERIALIZERS.register(modBus);
		YearEchoCreativeModeTabs.register(modBus);
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
