package top.ctnstudio.yearecho;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import top.ctnstudio.yearecho.events.client.GrainClient;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import top.ctnstudio.yearecho.events.FirecrackerPayloadEvents;
import top.ctnstudio.yearecho.registry.*;
import top.ctnstudio.yearecho.events.FestivalChildAttributes;
import top.ctnstudio.yearecho.network.serverbound.SealEnvelopePayload;

@Mod(YearEcho.MOD_ID)
public final class YearEcho {
	public static final String MOD_ID = "yearecho";

	public YearEcho() {
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		if (FMLEnvironment.dist == Dist.CLIENT) GrainClient.register();
		ModBlocks.BLOCKS.register(modBus);
		ModItems.ITEMS.register(modBus);
		ModSounds.SOUNDS.register(modBus);
		ModBlockEntityTypes.BLOCK_ENTITIES.register(modBus);
		ModEntityTypes.ENTITIES.register(modBus);
		GuzhengMenus.MENUS.register(modBus);
		EnvelopeMenus.MENUS.register(modBus);
		modBus.addListener(FestivalChildAttributes::register);
		SealEnvelopePayload.register();
		modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(ModCriteriaTriggers::register));
		FirecrackerPayloadEvents.register();
		ModRecipeSerializers.SERIALIZERS.register(modBus);
		ModCreativeModeTabs.register(modBus);
	}

	public static ResourceLocation identifier(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
