package top.ctnstudio.yearecho.data.server.advancement;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.critereon.ConsumeItemTrigger;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.RecipeCraftedTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.advancement.SimpleEventTrigger;
import top.ctnstudio.yearecho.common.gameplay.festival.FestivalProgress;
import top.ctnstudio.yearecho.registry.YearEchoCriteriaTriggers;
import top.ctnstudio.yearecho.registry.YearEchoItems;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public final class ModAdvancementProvider extends AdvancementProvider {
	public ModAdvancementProvider(
			PackOutput output,
			CompletableFuture<HolderLookup.Provider> registries,
			ExistingFileHelper existingFiles) {
		super(output, registries, existingFiles, List.of(new ModAdvancements()));
	}

	public static String titleKey(String id) {
		return "advancements." + YearEcho.MOD_ID + "." + id + ".title";
	}

	public static String descriptionKey(String id) {
		return "advancements." + YearEcho.MOD_ID + "." + id + ".description";
	}

	private static final class ModAdvancements implements AdvancementGenerator {
		private static void generateFestivalPrep(
				AdvancementHolder root,
				Consumer<AdvancementHolder> saver,
				ExistingFileHelper existingFiles) {
			String prep = FestivalProgress.LABA_PREP.getPath();
			String blessing = FestivalProgress.KITCHEN_GOD_BLESSING.getPath();
			String craftedPorridge = "crafted_porridge";
			String atePorridge = "ate_porridge";
			String craftedGarlic = "crafted_garlic";
			String ateGarlic = "ate_garlic";

			AdvancementHolder labaPrep = Advancement.Builder.advancement()
					.parent(root)
					.display(YearEchoItems.LABA_PORRIDGE.get(), Component.translatable(titleKey(prep)),
							Component.translatable(descriptionKey(prep)), null, AdvancementType.TASK, true, true, false)
					.addCriterion(craftedPorridge,
							RecipeCraftedTrigger.TriggerInstance.craftedItem(YearEchoItems.LABA_PORRIDGE.getId()))
					.addCriterion(atePorridge, ConsumeItemTrigger.TriggerInstance.usedItem(YearEchoItems.LABA_PORRIDGE.get()))
					.addCriterion(craftedGarlic,
							RecipeCraftedTrigger.TriggerInstance.craftedItem(YearEchoItems.LABA_GARLIC.getId()))
					.addCriterion(ateGarlic, ConsumeItemTrigger.TriggerInstance.usedItem(YearEchoItems.LABA_GARLIC.get()))
					.requirements(new AdvancementRequirements(List.of(
							List.of(craftedPorridge, craftedGarlic),
							List.of(craftedPorridge, ateGarlic),
							List.of(atePorridge, craftedGarlic),
							List.of(atePorridge, ateGarlic))))
					.save(saver, FestivalProgress.LABA_PREP, existingFiles);

			Advancement.Builder.advancement()
					.parent(labaPrep)
					.display(YearEchoItems.KITCHEN_GOD_CANDY.get(), Component.translatable(titleKey(blessing)),
							Component.translatable(descriptionKey(blessing)), null, AdvancementType.GOAL, true, true, false)
					.addCriterion("offered_candy",
							SimpleEventTrigger.createCriterion(YearEchoCriteriaTriggers.KITCHEN_GOD_OFFERING.get()))
					.save(saver, FestivalProgress.KITCHEN_GOD_BLESSING, existingFiles);
		}

		private static ResourceLocation id(String name) {
			return YearEcho.id(name);
		}

		@Override
		public void generate(
				HolderLookup.@NotNull Provider registries,
				@NotNull Consumer<AdvancementHolder> saver,
				@NotNull ExistingFileHelper existingFiles) {
			ResourceLocation background = ResourceLocation.withDefaultNamespace("textures/block/red_terracotta.png");

			AdvancementHolder root = Advancement.Builder.advancement()
					.display(
							YearEchoItems.FIRECRACKER_NORMAL.get(),
							Component.translatable(titleKey("root")),
							Component.translatable(descriptionKey("root")),
							background,
							AdvancementType.TASK,
							true,
							true,
							false)
					.requirements(AdvancementRequirements.Strategy.OR)
					.addCriterion("has_firecracker",
							InventoryChangeTrigger.TriggerInstance.hasItems(YearEchoItems.FIRECRACKER_NORMAL.get()))
					.addCriterion("has_snap_cracker",
							InventoryChangeTrigger.TriggerInstance.hasItems(YearEchoItems.FIRECRACKER_SNAP.get()))
					.addCriterion("has_sparkler",
							InventoryChangeTrigger.TriggerInstance.hasItems(YearEchoItems.FIREWORK_SPARKLER.get()))
					.addCriterion("has_festival_firework",
							InventoryChangeTrigger.TriggerInstance.hasItems(YearEchoItems.FIREWORK_TUBE_NORMAL.get()))
					.addCriterion("has_big_firework",
							InventoryChangeTrigger.TriggerInstance.hasItems(YearEchoItems.FIREWORK_TUBE_LARGE.get()))
					.addCriterion("has_laba_porridge",
							InventoryChangeTrigger.TriggerInstance.hasItems(YearEchoItems.LABA_PORRIDGE.get()))
					.addCriterion("has_laba_garlic",
							InventoryChangeTrigger.TriggerInstance.hasItems(YearEchoItems.LABA_GARLIC.get()))
					.save(saver, id("root"), existingFiles);

			generateFestivalPrep(root, saver, existingFiles);

			Advancement.Builder.advancement()
					.parent(root)
					.display(
							YearEchoItems.FIRECRACKER_SNAP.get(),
							Component.translatable(titleKey("snap_pop")),
							Component.translatable(descriptionKey("snap_pop")),
							null,
							AdvancementType.TASK,
							true,
							true,
							false)
					.addCriterion("snap_pop", SimpleEventTrigger.createCriterion(YearEchoCriteriaTriggers.SNAP_POP.get()))
					.save(saver, id("snap_pop"), existingFiles);

			Advancement.Builder.advancement()
					.parent(root)
					.display(
							YearEchoItems.FIREWORK_SPARKLER.get(),
							Component.translatable(titleKey("sparkler_night")),
							Component.translatable(descriptionKey("sparkler_night")),
							null,
							AdvancementType.TASK,
							true,
							true,
							false)
					.addCriterion("sparkler_night",
							SimpleEventTrigger.createCriterion(YearEchoCriteriaTriggers.SPARKLER_NIGHT.get()))
					.save(saver, id("sparkler_night"), existingFiles);

			Advancement.Builder.advancement()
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
					.addCriterion("bow_shot", SimpleEventTrigger.createCriterion(YearEchoCriteriaTriggers.BOW_SHOT.get()))
					.save(saver, id("bow_shot"), existingFiles);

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
							SimpleEventTrigger.createCriterion(YearEchoCriteriaTriggers.BLAST_FISHING.get()))
					.save(saver, id("blast_fishing"), existingFiles);

			Advancement.Builder.advancement()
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
							SimpleEventTrigger.createCriterion(YearEchoCriteriaTriggers.CHEST_PRANK.get()))
					.save(saver, id("chest_prank"), existingFiles);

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
							SimpleEventTrigger.createCriterion(YearEchoCriteriaTriggers.SHATTER_FRAGILE.get()))
					.addCriterion("chest_prank",
							SimpleEventTrigger.createCriterion(YearEchoCriteriaTriggers.CHEST_PRANK.get()))
					.save(saver, id("mischief"), existingFiles);

			Advancement.Builder.advancement()
					.parent(root)
					.display(
							YearEchoItems.FIREWORK_TUBE_LARGE.get(),
							Component.translatable(titleKey("sky_rider")),
							Component.translatable(descriptionKey("sky_rider")),
							null,
							AdvancementType.CHALLENGE,
							true,
							true,
							false)
					.addCriterion("sky_rider",
							SimpleEventTrigger.createCriterion(YearEchoCriteriaTriggers.SKY_RIDER.get()))
					.save(saver, id("sky_rider"), existingFiles);

			Advancement.Builder.advancement()
					.parent(root)
					.display(
							YearEchoItems.IRON_BASIN.get(),
							Component.translatable(titleKey("basin_head")),
							Component.translatable(descriptionKey("basin_head")),
							null,
							AdvancementType.CHALLENGE,
							true,
							true,
							false)
					.addCriterion("basin_head",
							SimpleEventTrigger.createCriterion(YearEchoCriteriaTriggers.BASIN_HEAD.get()))
					.save(saver, id("basin_head"), existingFiles);
		}
	}
}
