package top.ctnstudio.ringingoodfortune.registry;

import static top.ctnstudio.ringingoodfortune.RingInGoodFortune.identifier;

public final class FireworkAliases {
	private FireworkAliases() {}

	public static void register() {
		ModItems.ITEMS.addAlias(identifier("firecracker"), ModItems.FIRECRACKER_NORMAL.getId());
		ModItems.ITEMS.addAlias(identifier("big_firecrackers"), ModItems.FIRECRACKER_LARGE.getId());
		ModItems.ITEMS.addAlias(identifier("match_cracker"), ModItems.FIRECRACKER_MATCH.getId());
		ModItems.ITEMS.addAlias(identifier("snap_cracker"), ModItems.FIRECRACKER_SNAP.getId());
		ModItems.ITEMS.addAlias(identifier("firecracker_string"), ModItems.FIRECRACKER_CHAIN.getId());
		ModItems.ITEMS.addAlias(identifier("two_stage_firecracker"), ModItems.FIRECRACKER_TWO_STAGE.getId());
		ModItems.ITEMS.addAlias(identifier("big_red_cracker"), ModItems.FIRECRACKER_BIG_RED.getId());
		ModItems.ITEMS.addAlias(identifier("festival_firework"), ModItems.FIREWORK_TUBE_NORMAL.getId());
		ModItems.ITEMS.addAlias(identifier("big_firework"), ModItems.FIREWORK_TUBE_LARGE.getId());
		ModItems.ITEMS.addAlias(identifier("long_firework"), ModItems.FIREWORK_TUBE_LONG.getId());
		ModItems.ITEMS.addAlias(identifier("sparkler"), ModItems.FIREWORK_SPARKLER.getId());
		ModBlocks.BLOCKS.addAlias(identifier("firecracker"), ModBlocks.FIRECRACKER_NORMAL.getId());
		ModBlocks.BLOCKS.addAlias(identifier("match_cracker"), ModBlocks.FIRECRACKER_MATCH.getId());
		ModBlocks.BLOCKS.addAlias(identifier("two_stage_firecracker"), ModBlocks.FIRECRACKER_TWO_STAGE.getId());
		ModBlocks.BLOCKS.addAlias(identifier("firecracker_string"), ModBlocks.FIRECRACKER_CHAIN.getId());
		ModBlocks.BLOCKS.addAlias(identifier("big_red_cracker"), ModBlocks.FIRECRACKER_BIG_RED.getId());
		ModBlocks.BLOCKS.addAlias(identifier("festival_firework"), ModBlocks.FIREWORK_TUBE_NORMAL.getId());
		ModBlocks.BLOCKS.addAlias(identifier("big_firework"), ModBlocks.FIREWORK_TUBE_LARGE.getId());
		ModEntityTypes.ENTITIES.addAlias(identifier("firecracker"), ModEntityTypes.FIRECRACKER_NORMAL.getId());
		ModEntityTypes.ENTITIES.addAlias(identifier("big_firecrackers"), ModEntityTypes.FIRECRACKER_LARGE.getId());
		ModEntityTypes.ENTITIES.addAlias(identifier("thrown_snap_cracker"), ModEntityTypes.FIRECRACKER_SNAP.getId());
		ModEntityTypes.ENTITIES.addAlias(identifier("two_stage_firecracker"), ModEntityTypes.FIRECRACKER_TWO_STAGE.getId());
		ModEntityTypes.ENTITIES.addAlias(identifier("firecracker_string"), ModEntityTypes.FIRECRACKER_CHAIN.getId());
		ModEntityTypes.ENTITIES.addAlias(identifier("festival_firework"), ModEntityTypes.FIREWORK_TUBE_NORMAL.getId());
		ModEntityTypes.ENTITIES.addAlias(identifier("rideable_firework"), ModEntityTypes.FIREWORK_TUBE_LARGE.getId());
		ModEntityTypes.ENTITIES.addAlias(identifier("long_firework"), ModEntityTypes.FIREWORK_TUBE_LONG.getId());
		ModBlockEntityTypes.BLOCK_ENTITIES.addAlias(identifier("firecracker"), ModBlockEntityTypes.FIRECRACKER_NORMAL.getId());
	}
}
