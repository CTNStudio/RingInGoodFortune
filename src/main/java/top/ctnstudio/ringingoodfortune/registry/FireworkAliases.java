package top.ctnstudio.ringingoodfortune.registry;

import static top.ctnstudio.ringingoodfortune.RingInGoodFortune.id;

public final class FireworkAliases {
	private FireworkAliases() {}

	public static void register() {
		RGFItems.ITEMS.addAlias(id("firecracker"), RGFItems.FIRECRACKER_NORMAL.getId());
		RGFItems.ITEMS.addAlias(id("big_firecrackers"), RGFItems.FIRECRACKER_LARGE.getId());
		RGFItems.ITEMS.addAlias(id("match_cracker"), RGFItems.FIRECRACKER_MATCH.getId());
		RGFItems.ITEMS.addAlias(id("snap_cracker"), RGFItems.FIRECRACKER_SNAP.getId());
		RGFItems.ITEMS.addAlias(id("firecracker_string"), RGFItems.FIRECRACKER_CHAIN.getId());
		RGFItems.ITEMS.addAlias(id("two_stage_firecracker"), RGFItems.FIRECRACKER_TWO_STAGE.getId());
		RGFItems.ITEMS.addAlias(id("big_red_cracker"), RGFItems.FIRECRACKER_BIG_RED.getId());
		RGFItems.ITEMS.addAlias(id("festival_firework"), RGFItems.FIREWORK_TUBE_NORMAL.getId());
		RGFItems.ITEMS.addAlias(id("big_firework"), RGFItems.FIREWORK_TUBE_LARGE.getId());
		RGFItems.ITEMS.addAlias(id("long_firework"), RGFItems.FIREWORK_TUBE_LONG.getId());
		RGFItems.ITEMS.addAlias(id("sparkler"), RGFItems.FIREWORK_SPARKLER.getId());
		RGFBlocks.BLOCKS.addAlias(id("firecracker"), RGFBlocks.FIRECRACKER_NORMAL.getId());
		RGFBlocks.BLOCKS.addAlias(id("match_cracker"), RGFBlocks.FIRECRACKER_MATCH.getId());
		RGFBlocks.BLOCKS.addAlias(id("two_stage_firecracker"), RGFBlocks.FIRECRACKER_TWO_STAGE.getId());
		RGFBlocks.BLOCKS.addAlias(id("firecracker_string"), RGFBlocks.FIRECRACKER_CHAIN.getId());
		RGFBlocks.BLOCKS.addAlias(id("big_red_cracker"), RGFBlocks.FIRECRACKER_BIG_RED.getId());
		RGFBlocks.BLOCKS.addAlias(id("festival_firework"), RGFBlocks.FIREWORK_TUBE_NORMAL.getId());
		RGFBlocks.BLOCKS.addAlias(id("big_firework"), RGFBlocks.FIREWORK_TUBE_LARGE.getId());
		RGFEntityTypes.ENTITIES.addAlias(id("firecracker"), RGFEntityTypes.FIRECRACKER_NORMAL.getId());
		RGFEntityTypes.ENTITIES.addAlias(id("big_firecrackers"), RGFEntityTypes.FIRECRACKER_LARGE.getId());
		RGFEntityTypes.ENTITIES.addAlias(id("thrown_snap_cracker"), RGFEntityTypes.FIRECRACKER_SNAP.getId());
		RGFEntityTypes.ENTITIES.addAlias(id("two_stage_firecracker"), RGFEntityTypes.FIRECRACKER_TWO_STAGE.getId());
		RGFEntityTypes.ENTITIES.addAlias(id("firecracker_string"), RGFEntityTypes.FIRECRACKER_CHAIN.getId());
		RGFEntityTypes.ENTITIES.addAlias(id("festival_firework"), RGFEntityTypes.FIREWORK_TUBE_NORMAL.getId());
		RGFEntityTypes.ENTITIES.addAlias(id("rideable_firework"), RGFEntityTypes.FIREWORK_TUBE_LARGE.getId());
		RGFEntityTypes.ENTITIES.addAlias(id("long_firework"), RGFEntityTypes.FIREWORK_TUBE_LONG.getId());
		RGFBlockEntityTypes.BLOCK_ENTITIES.addAlias(id("firecracker"), RGFBlockEntityTypes.FIRECRACKER_NORMAL.getId());
	}
}
