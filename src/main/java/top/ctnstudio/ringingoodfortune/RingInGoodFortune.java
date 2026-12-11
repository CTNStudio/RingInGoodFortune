package top.ctnstudio.ringingoodfortune;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import top.ctnstudio.ringingoodfortune.registry.*;

@Mod(RingInGoodFortune.MOD_ID)
public final class RingInGoodFortune {
	public static final String MOD_ID = "ring_in_good_fortune";

	public RingInGoodFortune(IEventBus modBus) {
		ModDataComponents.COMPONENTS.register(modBus);
		ModBlocks.BLOCKS.register(modBus);
		ModItems.ITEMS.register(modBus);
		ModBlockEntityTypes.BLOCK_ENTITIES.register(modBus);
		ModEntityTypes.ENTITIES.register(modBus);
		ModCriteriaTriggers.TRIGGERS.register(modBus);
		ModRecipeSerializers.SERIALIZERS.register(modBus);
		ModCreativeModeTabs.register(modBus);
	}

	public static ResourceLocation identifier(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
