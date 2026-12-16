package top.ctnstudio.yearecho.registry;

import net.minecraft.advancements.CriteriaTriggers;
import top.ctnstudio.yearecho.common.advancement.SimpleEventTrigger;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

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
		FESTIVAL.values().forEach(trigger -> CriteriaTriggers.register(trigger.get()));
	}

	private static final Map<String, Supplier<SimpleEventTrigger>> FESTIVAL = new LinkedHashMap<>();

	static {
		registerFestival("hang_lantern");
		registerFestival("decorate_home");
		registerFestival("door_god_ward");
		registerFestival("share_feast");
		registerFestival("dumpling_luck");
		registerFestival("string_and_bamboo");
		registerFestival("fuse_chain");
		registerFestival("red_envelope_visit");
		registerFestival("nian_boss_clear");
		registerFestival("watch_lantern");
		registerFestival("solve_riddle");
		registerFestival("eat_yuanxiao");
		registerFestival("five_in_one_tick");
		registerFestival("chain_25_bursts");
		registerFestival("long_fuse_32");
		registerFestival("triple_two_stage");
		registerFestival("waxed_underwater_firework");
		registerFestival("incense_ignite_firecracker");
		registerFestival("three_incense_lit");
		registerFestival("basin_sky_high");
		registerFestival("basin_rider_launch");
		registerFestival("basin_impact_kill");
		registerFestival("lava_basin_float");
		registerFestival("basin_helmet_combat");
		registerFestival("slime_glue_mob_detonate");
		registerFestival("slime_glue_wall_ceiling");
		registerFestival("last_moment_throw");
		registerFestival("hopper_or_gui_chest_prank");
		registerFestival("chain_container_blast");
		registerFestival("rain_snow_dud");
		registerFestival("sparkler_relight");
		registerFestival("flame_bow_auto_ignite");
		registerFestival("long_range_snap_hit");
		registerFestival("safe_viewing_distance");
		registerFestival("open_air_safe_launch");
		registerFestival("splash_water_extinguish");
		registerFestival("hand_blast_warning");
		registerFestival("basin_self_hazard_warning");
		registerFestival("no_harm_villager_pet");
		registerFestival("green_new_year");
		registerFestival("civilized_firework_time");
		registerFestival("bamboo_scare_mobs");
		registerFestival("upside_down_fu");
		registerFestival("brush_write_couplet");
	}

	private static void registerFestival(String name) {
		SimpleEventTrigger trigger = new SimpleEventTrigger(name);
		FESTIVAL.put(name, () -> trigger);
	}

	public static SimpleEventTrigger festival(String name) {
		return FESTIVAL.get(name).get();
	}
}
