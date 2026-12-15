package top.ctnstudio.ringingoodfortune.registry;

import net.minecraft.advancements.CriteriaTriggers;
import top.ctnstudio.ringingoodfortune.common.advancement.SimpleEventTrigger;

public final class ModCriteriaTriggers {
	public static final SimpleEventTrigger SNAP_POP = new SimpleEventTrigger("snap_pop");
	public static final SimpleEventTrigger SPARKLER_NIGHT = new SimpleEventTrigger("sparkler_night");
	public static final SimpleEventTrigger BOW_SHOT = new SimpleEventTrigger("bow_shot");
	public static final SimpleEventTrigger BLAST_FISHING = new SimpleEventTrigger("blast_fishing");
	public static final SimpleEventTrigger SHATTER_FRAGILE = new SimpleEventTrigger("shatter_fragile");
	public static final SimpleEventTrigger CHEST_PRANK = new SimpleEventTrigger("chest_prank");
	public static final SimpleEventTrigger SKY_RIDER = new SimpleEventTrigger("sky_rider");
	public static final SimpleEventTrigger BASIN_HEAD = new SimpleEventTrigger("basin_head");
	public static final SimpleEventTrigger KITCHEN_GOD_OFFERING = new SimpleEventTrigger("kitchen_god_offering");

	public static void register() {
		CriteriaTriggers.register(SNAP_POP);
		CriteriaTriggers.register(SPARKLER_NIGHT);
		CriteriaTriggers.register(BOW_SHOT);
		CriteriaTriggers.register(BLAST_FISHING);
		CriteriaTriggers.register(SHATTER_FRAGILE);
		CriteriaTriggers.register(CHEST_PRANK);
		CriteriaTriggers.register(SKY_RIDER);
		CriteriaTriggers.register(BASIN_HEAD);
		CriteriaTriggers.register(KITCHEN_GOD_OFFERING);
	}
}
