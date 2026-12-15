package top.ctnstudio.ringingoodfortune;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import top.ctnstudio.ringingoodfortune.registry.*;

@Mod(RingInGoodFortune.MOD_ID)
public final class RingInGoodFortune {
	public static final String MOD_ID = "ring_in_good_fortune";

	public RingInGoodFortune(IEventBus modBus) {
		RGFDataComponents.COMPONENTS.register(modBus);
		FireworkAliases.register();
		RGFBlocks.BLOCKS.register(modBus);
		RGFItems.ITEMS.register(modBus);
		RGFSounds.SOUNDS.register(modBus);
		RGFBlockEntityTypes.BLOCK_ENTITIES.register(modBus);
		RGFEntityTypes.ENTITIES.register(modBus);
		RGFCriteriaTriggers.TRIGGERS.register(modBus);
		RGFRecipeSerializers.SERIALIZERS.register(modBus);
		RGFCreativeModeTabs.register(modBus);
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
