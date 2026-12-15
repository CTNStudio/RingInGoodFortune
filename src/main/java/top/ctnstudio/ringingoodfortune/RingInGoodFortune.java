package top.ctnstudio.ringingoodfortune;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import top.ctnstudio.ringingoodfortune.events.client.GrainClient;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import top.ctnstudio.ringingoodfortune.events.FirecrackerPayloadEvents;
import top.ctnstudio.ringingoodfortune.registry.*;

@Mod(RingInGoodFortune.MOD_ID)
public final class RingInGoodFortune {
	public static final String MOD_ID = "ring_in_good_fortune";

	public RingInGoodFortune() {
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		if (FMLEnvironment.dist == Dist.CLIENT) GrainClient.register();
		ModBlocks.BLOCKS.register(modBus);
		ModItems.ITEMS.register(modBus);
		ModSounds.SOUNDS.register(modBus);
		ModBlockEntityTypes.BLOCK_ENTITIES.register(modBus);
		ModEntityTypes.ENTITIES.register(modBus);
		modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(ModCriteriaTriggers::register));
		FirecrackerPayloadEvents.register();
		ModRecipeSerializers.SERIALIZERS.register(modBus);
		ModCreativeModeTabs.register(modBus);
	}

	public static ResourceLocation identifier(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
