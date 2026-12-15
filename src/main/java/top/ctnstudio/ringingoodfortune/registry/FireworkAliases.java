package top.ctnstudio.ringingoodfortune.registry;

import net.minecraft.core.registries.Registries;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.MissingMappingsEvent;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;

@Mod.EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
public final class FireworkAliases {
	private FireworkAliases() {}

	@SubscribeEvent
	public static void remap(MissingMappingsEvent event) {
		for (var mapping : event.getMappings(Registries.ITEM, RingInGoodFortune.MOD_ID)) {
			switch (mapping.getKey().getPath()) {
				case "firecracker" -> mapping.remap(ModItems.FIRECRACKER_NORMAL.get());
				case "big_firecrackers" -> mapping.remap(ModItems.FIRECRACKER_LARGE.get());
				case "match_cracker" -> mapping.remap(ModItems.FIRECRACKER_MATCH.get());
				case "snap_cracker" -> mapping.remap(ModItems.FIRECRACKER_SNAP.get());
				case "firecracker_string" -> mapping.remap(ModItems.FIRECRACKER_CHAIN.get());
				case "two_stage_firecracker" -> mapping.remap(ModItems.FIRECRACKER_TWO_STAGE.get());
				case "big_red_cracker" -> mapping.remap(ModItems.FIRECRACKER_BIG_RED.get());
				case "festival_firework" -> mapping.remap(ModItems.FIREWORK_TUBE_NORMAL.get());
				case "big_firework" -> mapping.remap(ModItems.FIREWORK_TUBE_LARGE.get());
				case "long_firework" -> mapping.remap(ModItems.FIREWORK_TUBE_LONG.get());
				case "sparkler" -> mapping.remap(ModItems.FIREWORK_SPARKLER.get());
			}
		}
		for (var mapping : event.getMappings(Registries.BLOCK, RingInGoodFortune.MOD_ID)) {
			switch (mapping.getKey().getPath()) {
				case "firecracker" -> mapping.remap(ModBlocks.FIRECRACKER_NORMAL.get());
				case "match_cracker" -> mapping.remap(ModBlocks.FIRECRACKER_MATCH.get());
				case "two_stage_firecracker" -> mapping.remap(ModBlocks.FIRECRACKER_TWO_STAGE.get());
				case "firecracker_string" -> mapping.remap(ModBlocks.FIRECRACKER_CHAIN.get());
				case "big_red_cracker" -> mapping.remap(ModBlocks.FIRECRACKER_BIG_RED.get());
				case "festival_firework" -> mapping.remap(ModBlocks.FIREWORK_TUBE_NORMAL.get());
				case "big_firework" -> mapping.remap(ModBlocks.FIREWORK_TUBE_LARGE.get());
			}
		}
		for (var mapping : event.getMappings(Registries.ENTITY_TYPE, RingInGoodFortune.MOD_ID)) {
			switch (mapping.getKey().getPath()) {
				case "firecracker" -> mapping.remap(ModEntityTypes.FIRECRACKER_NORMAL.get());
				case "big_firecrackers" -> mapping.remap(ModEntityTypes.FIRECRACKER_LARGE.get());
				case "thrown_snap_cracker" -> mapping.remap(ModEntityTypes.FIRECRACKER_SNAP.get());
				case "two_stage_firecracker" -> mapping.remap(ModEntityTypes.FIRECRACKER_TWO_STAGE.get());
				case "firecracker_string" -> mapping.remap(ModEntityTypes.FIRECRACKER_CHAIN.get());
				case "festival_firework" -> mapping.remap(ModEntityTypes.FIREWORK_TUBE_NORMAL.get());
				case "rideable_firework" -> mapping.remap(ModEntityTypes.FIREWORK_TUBE_LARGE.get());
				case "long_firework" -> mapping.remap(ModEntityTypes.FIREWORK_TUBE_LONG.get());
			}
		}
		for (var mapping : event.getMappings(Registries.BLOCK_ENTITY_TYPE, RingInGoodFortune.MOD_ID)) {
			switch (mapping.getKey().getPath()) {
				case "firecracker" -> mapping.remap(ModBlockEntityTypes.FIRECRACKER_NORMAL.get());
			}
		}
	}
}
