package top.ctnstudio.yearecho.data.server.advancement;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.criterion.ConsumeItemTrigger;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.advancements.criterion.RecipeCraftedTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.advancement.SimpleEventTrigger;
import top.ctnstudio.yearecho.common.gameplay.festival.FestivalProgress;
import top.ctnstudio.yearecho.registry.ModCriteriaTriggers;
import top.ctnstudio.yearecho.registry.ModItems;

import java.util.List;
import java.util.function.Consumer;

public final class ModAdvancementProvider implements AdvancementSubProvider {
	public static String titleKey(String id) {
		return "advancements." + YearEcho.MOD_ID + "." + id + ".title";
	}

	public static String descriptionKey(String id) {
		return "advancements." + YearEcho.MOD_ID + "." + id + ".description";
	}

	private static Identifier id(String name) {
		return YearEcho.identifier(name);
	}

	@Override
	public void generate(HolderLookup.@NotNull Provider registries, @NotNull Consumer<AdvancementHolder> saver) {
		Identifier background = Identifier.withDefaultNamespace("block/red_terracotta");

		AdvancementHolder root = Advancement.Builder.advancement()
				.display(
						ModItems.FIRECRACKER_NORMAL.get(),
						Component.translatable(titleKey("root")),
						Component.translatable(descriptionKey("root")),
						background,
						AdvancementType.TASK,
						true,
						true,
						false)
				.requirements(AdvancementRequirements.Strategy.OR)
				.addCriterion("has_firecracker",
						InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.FIRECRACKER_NORMAL.get()))
				.addCriterion("has_snap_cracker",
						InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.FIRECRACKER_SNAP.get()))
				.addCriterion("has_sparkler",
						InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.FIREWORK_SPARKLER.get()))
				.addCriterion("has_festival_firework",
						InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.FIREWORK_TUBE_NORMAL.get()))
				.addCriterion("has_big_firework",
						InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.FIREWORK_TUBE_LARGE.get()))
				.addCriterion("has_laba_porridge",
						InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.LABA_PORRIDGE.get()))
				.addCriterion("has_laba_garlic",
						InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.LABA_GARLIC.get()))
				.save(saver, id("root").toString());

		AdvancementHolder kitchenGodBlessing = generateFestivalPrep(root, saver, registries);

		AdvancementHolder snapPop = Advancement.Builder.advancement()
				.parent(root)
				.display(
						ModItems.FIRECRACKER_SNAP.get(),
						Component.translatable(titleKey("snap_pop")),
						Component.translatable(descriptionKey("snap_pop")),
						null,
						AdvancementType.TASK,
						true,
						true,
						false)
				.addCriterion("snap_pop", SimpleEventTrigger.createCriterion(ModCriteriaTriggers.SNAP_POP.get()))
				.save(saver, id("snap_pop").toString());

		AdvancementHolder sparklerNight = Advancement.Builder.advancement()
				.parent(root)
				.display(
						ModItems.FIREWORK_SPARKLER.get(),
						Component.translatable(titleKey("sparkler_night")),
						Component.translatable(descriptionKey("sparkler_night")),
						null,
						AdvancementType.TASK,
						true,
						true,
						false)
				.addCriterion("sparkler_night",
						SimpleEventTrigger.createCriterion(ModCriteriaTriggers.SPARKLER_NIGHT.get()))
				.save(saver, id("sparkler_night").toString());

		AdvancementHolder bowShot = Advancement.Builder.advancement()
				.parent(root)
				.display(
						Items.BOW,
						Component.translatable(titleKey("bow_shot")),
						Component.translatable(descriptionKey("bow_shot")),
						null,
						AdvancementType.GOAL,
						true,
						true,
						false)
				.addCriterion("bow_shot", SimpleEventTrigger.createCriterion(ModCriteriaTriggers.BOW_SHOT.get()))
				.save(saver, id("bow_shot").toString());

		Advancement.Builder.advancement()
				.parent(root)
				.display(
						Items.COD,
						Component.translatable(titleKey("blast_fishing")),
						Component.translatable(descriptionKey("blast_fishing")),
						null,
						AdvancementType.GOAL,
						true,
						true,
						false)
				.addCriterion("blast_fishing",
						SimpleEventTrigger.createCriterion(ModCriteriaTriggers.BLAST_FISHING.get()))
				.save(saver, id("blast_fishing").toString());

		AdvancementHolder chestPrank = Advancement.Builder.advancement()
				.parent(root)
				.display(
						Items.CHEST,
						Component.translatable(titleKey("chest_prank")),
						Component.translatable(descriptionKey("chest_prank")),
						null,
						AdvancementType.GOAL,
						true,
						true,
						false)
				.addCriterion("chest_prank",
						SimpleEventTrigger.createCriterion(ModCriteriaTriggers.CHEST_PRANK.get()))
				.save(saver, id("chest_prank").toString());

		Advancement.Builder.advancement()
				.parent(root)
				.display(
						Items.DECORATED_POT,
						Component.translatable(titleKey("mischief")),
						Component.translatable(descriptionKey("mischief")),
						null,
						AdvancementType.GOAL,
						true,
						true,
						false)
				.requirements(AdvancementRequirements.Strategy.OR)
				.addCriterion("shatter_fragile",
						SimpleEventTrigger.createCriterion(ModCriteriaTriggers.SHATTER_FRAGILE.get()))
				.addCriterion("chest_prank",
						SimpleEventTrigger.createCriterion(ModCriteriaTriggers.CHEST_PRANK.get()))
				.save(saver, id("mischief").toString());

		Advancement.Builder.advancement()
				.parent(root)
				.display(
						ModItems.FIREWORK_TUBE_LARGE.get(),
						Component.translatable(titleKey("sky_rider")),
						Component.translatable(descriptionKey("sky_rider")),
						null,
						AdvancementType.CHALLENGE,
						true,
						true,
						false)
				.addCriterion("sky_rider",
						SimpleEventTrigger.createCriterion(ModCriteriaTriggers.SKY_RIDER.get()))
				.save(saver, id("sky_rider").toString());

		AdvancementHolder basinHead = Advancement.Builder.advancement()
				.parent(root)
				.display(
						ModItems.IRON_BASIN.get(),
						Component.translatable(titleKey("basin_head")),
						Component.translatable(descriptionKey("basin_head")),
						null,
						AdvancementType.CHALLENGE,
						true,
						true,
						false)
				.addCriterion("basin_head",
						SimpleEventTrigger.createCriterion(ModCriteriaTriggers.BASIN_HEAD.get()))
				.save(saver, id("basin_head").toString());

		AdvancementHolder lanternAndCouplet = event(saver, kitchenGodBlessing, "lantern_and_couplet",
				ModItems.RED_LANTERN.get(), AdvancementType.TASK, false, "hang_lantern", "decorate_home");
		event(saver, lanternAndCouplet, "door_god_ward",
				ModItems.QIN_QIONG_PRINT.get(), AdvancementType.GOAL, false);
		AdvancementHolder reunionDumplingLuck = event(saver, lanternAndCouplet, "reunion_dumpling_luck",
				ModItems.DUMPLING.get(), AdvancementType.GOAL, false, "share_feast", "dumpling_luck");
		AdvancementHolder stringAndBamboo = event(saver, root, "string_and_bamboo",
				ModItems.FIRECRACKER_CHAIN.get(), AdvancementType.TASK, false);
		AdvancementHolder fuseChain = event(saver, root, "fuse_chain",
				ModItems.GREEN_FUSE.get(), AdvancementType.GOAL, false);
		AdvancementHolder redEnvelopeVisit = event(saver, reunionDumplingLuck, "red_envelope_visit",
				ModItems.RED_ENVELOPE.get(), AdvancementType.TASK, false);
		event(saver, stringAndBamboo, "nian_boss_clear",
				ModItems.LION_DANCE_TOKEN.get(), AdvancementType.CHALLENGE, false);
		event(saver, redEnvelopeVisit, "lantern_festival_finale",
				ModItems.YUANXIAO.get(), AdvancementType.CHALLENGE, false, "watch_lantern", "solve_riddle", "eat_yuanxiao");
		event(saver, root, "five_in_one_tick",
				ModItems.GREEN_FUSE.get(), AdvancementType.CHALLENGE, false);
		event(saver, fuseChain, "chain_25_bursts",
				ModItems.YELLOW_FUSE.get(), AdvancementType.CHALLENGE, false);
		event(saver, fuseChain, "long_fuse_32",
				ModItems.RED_FUSE.get(), AdvancementType.GOAL, false);
		event(saver, root, "triple_two_stage",
				ModItems.FIRECRACKER_TWO_STAGE.get(), AdvancementType.GOAL, false);
		event(saver, root, "waxed_underwater_firework",
				Items.HONEYCOMB, AdvancementType.GOAL, false);
		event(saver, root, "incense_ignite_firecracker",
				ModItems.INCENSE.get(), AdvancementType.TASK, false);
		event(saver, lanternAndCouplet, "three_incense_lit",
				ModItems.INCENSE_BURNER.get(), AdvancementType.TASK, false);
		AdvancementHolder basinSkyHigh = event(saver, root, "basin_sky_high",
				ModItems.IRON_BASIN.get(), AdvancementType.GOAL, false);
		event(saver, basinSkyHigh, "basin_rider_launch",
				ModItems.IRON_BASIN.get(), AdvancementType.CHALLENGE, false);
		event(saver, basinSkyHigh, "basin_impact_kill",
				ModItems.IRON_BASIN.get(), AdvancementType.GOAL, false);
		event(saver, basinSkyHigh, "lava_basin_float",
				Items.LAVA_BUCKET, AdvancementType.CHALLENGE, true);
		event(saver, basinHead, "basin_helmet_combat",
				ModItems.IRON_BASIN.get(), AdvancementType.TASK, true);
		event(saver, root, "slime_glue_mob_detonate",
				Items.SLIME_BALL, AdvancementType.GOAL, false);
		event(saver, root, "slime_glue_wall_ceiling",
				ModItems.FIRECRACKER_CHAIN.get(), AdvancementType.TASK, false);
		event(saver, root, "last_moment_throw",
				ModItems.FIRECRACKER_MATCH.get(), AdvancementType.CHALLENGE, false);
		event(saver, chestPrank, "hopper_or_gui_chest_prank",
				Items.HOPPER, AdvancementType.GOAL, true);
		event(saver, chestPrank, "chain_container_blast",
				Items.CHEST, AdvancementType.CHALLENGE, true);
		event(saver, root, "rain_snow_dud",
				ModItems.FIRECRACKER_NORMAL.get(), AdvancementType.TASK, true);
		event(saver, sparklerNight, "sparkler_relight",
				ModItems.FIREWORK_SPARKLER.get(), AdvancementType.TASK, false);
		event(saver, bowShot, "flame_bow_auto_ignite",
				Items.ENCHANTED_BOOK, AdvancementType.GOAL, false);
		event(saver, snapPop, "long_range_snap_hit",
				ModItems.FIRECRACKER_SNAP.get(), AdvancementType.CHALLENGE, false);
		AdvancementHolder safeViewingDistance = event(saver, root, "safe_viewing_distance",
				ModItems.FIREWORK_TUBE_NORMAL.get(), AdvancementType.TASK, false);
		event(saver, safeViewingDistance, "open_air_safe_launch",
				ModItems.FIREWORK_TUBE_LARGE.get(), AdvancementType.GOAL, false);
		event(saver, safeViewingDistance, "splash_water_extinguish",
				Items.SPLASH_POTION, AdvancementType.TASK, false);
		event(saver, safeViewingDistance, "hand_blast_warning",
				ModItems.FIRECRACKER_NORMAL.get(), AdvancementType.TASK, true);
		event(saver, safeViewingDistance, "basin_self_hazard_warning",
				ModItems.IRON_BASIN.get(), AdvancementType.GOAL, true);
		event(saver, safeViewingDistance, "no_harm_villager_pet",
				ModItems.FIRECRACKER_SNAP.get(), AdvancementType.TASK, true);
		event(saver, lanternAndCouplet, "green_new_year",
				ModItems.RED_LANTERN.get(), AdvancementType.GOAL, false);
		event(saver, safeViewingDistance, "civilized_firework_time",
				Items.CLOCK, AdvancementType.GOAL, false);
		event(saver, stringAndBamboo, "bamboo_scare_mobs",
				ModItems.FIRECRACKER_BIG_RED.get(), AdvancementType.TASK, false);
		event(saver, lanternAndCouplet, "upside_down_fu",
				ModItems.FU.get(), AdvancementType.TASK, false);
		event(saver, lanternAndCouplet, "brush_write_couplet",
				ModItems.WRITING_BRUSH.get(), AdvancementType.TASK, false);
	}

	private static AdvancementHolder event(Consumer<AdvancementHolder> saver,
			AdvancementHolder parent, String name, Item icon, AdvancementType type, boolean hidden, String... criteria) {
		Advancement.Builder builder = Advancement.Builder.advancement().parent(parent)
				.display(icon, Component.translatable(titleKey(name)), Component.translatable(descriptionKey(name)),
						null, type, true, true, hidden);
		if (name.equals("lantern_festival_finale")) builder.requirements(AdvancementRequirements.Strategy.OR);
		for (String criterion : criteria.length == 0 ? new String[]{name} : criteria) {
			builder.addCriterion(criterion, SimpleEventTrigger.createCriterion(ModCriteriaTriggers.festival(criterion)));
		}
		return builder.save(saver, id(name).toString());
	}

	private static AdvancementHolder generateFestivalPrep(AdvancementHolder root, Consumer<AdvancementHolder> saver,
	                                         HolderLookup.Provider registries) {
		String prep = FestivalProgress.LABA_PREP.getPath();
		String blessing = FestivalProgress.KITCHEN_GOD_BLESSING.getPath();
		String craftedPorridge = "crafted_porridge";
		String atePorridge = "ate_porridge";
		String craftedGarlic = "crafted_garlic";
		String ateGarlic = "ate_garlic";

		AdvancementHolder labaPrep = Advancement.Builder.advancement()
				.parent(root)
				.display(ModItems.LABA_PORRIDGE.get(), Component.translatable(titleKey(prep)),
						Component.translatable(descriptionKey(prep)), null, AdvancementType.TASK, true, true, false)
				.addCriterion(craftedPorridge, RecipeCraftedTrigger.TriggerInstance.craftedItem(
						ResourceKey.create(Registries.RECIPE, ModItems.LABA_PORRIDGE.getId())))
				.addCriterion(atePorridge, ConsumeItemTrigger.TriggerInstance.usedItem(
						registries.lookupOrThrow(Registries.ITEM), ModItems.LABA_PORRIDGE.get()))
				.addCriterion(craftedGarlic, RecipeCraftedTrigger.TriggerInstance.craftedItem(
						ResourceKey.create(Registries.RECIPE, ModItems.LABA_GARLIC.getId())))
				.addCriterion(ateGarlic, ConsumeItemTrigger.TriggerInstance.usedItem(
						registries.lookupOrThrow(Registries.ITEM), ModItems.LABA_GARLIC.get()))
				.requirements(new AdvancementRequirements(List.of(
						List.of(craftedPorridge, craftedGarlic),
						List.of(craftedPorridge, ateGarlic),
						List.of(atePorridge, craftedGarlic),
						List.of(atePorridge, ateGarlic))))
				.save(saver, FestivalProgress.LABA_PREP.toString());

		AdvancementHolder kitchenGodBlessing = Advancement.Builder.advancement()
				.parent(labaPrep)
				.display(ModItems.KITCHEN_GOD_CANDY.get(), Component.translatable(titleKey(blessing)),
						Component.translatable(descriptionKey(blessing)), null, AdvancementType.GOAL, true, true, false)
				.addCriterion("offered_candy",
						SimpleEventTrigger.createCriterion(ModCriteriaTriggers.KITCHEN_GOD_OFFERING.get()))
				.save(saver, FestivalProgress.KITCHEN_GOD_BLESSING.toString());
		return kitchenGodBlessing;
	}
}
