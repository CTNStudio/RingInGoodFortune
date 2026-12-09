package io.github.ctnstudio.ringingoodfortune.data.server.advancement;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.advancement.SimpleEventTrigger;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.festival.FestivalProgress;
import io.github.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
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

public final class ModAdvancementProvider extends AdvancementProvider {
    public ModAdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                  ExistingFileHelper existingFiles) {
        super(output, registries, existingFiles, List.of(new ModAdvancements()));
    }

    public static String titleKey(String id) {
        return "advancements." + RingInGoodFortune.MOD_ID + "." + id + ".title";
    }

    public static String descriptionKey(String id) {
        return "advancements." + RingInGoodFortune.MOD_ID + "." + id + ".description";
    }

    private static final class ModAdvancements implements AdvancementGenerator {
        @Override
        public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver,
                             ExistingFileHelper existingFiles) {
            ResourceLocation background = ResourceLocation.withDefaultNamespace("textures/block/red_terracotta.png");

            AdvancementHolder root = Advancement.Builder.advancement()
                    .display(
                            ModItems.FIRECRACKER.get(),
                            Component.translatable(titleKey("root")),
                            Component.translatable(descriptionKey("root")),
                            background,
                            AdvancementType.TASK,
                            true,
                            true,
                            false)
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .addCriterion("has_firecracker",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.FIRECRACKER.get()))
                    .addCriterion("has_snap_cracker",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SNAP_CRACKER.get()))
                    .addCriterion("has_sparkler",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SPARKLER.get()))
                    .addCriterion("has_festival_firework",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.FESTIVAL_FIREWORK.get()))
                    .addCriterion("has_big_firework",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.BIG_FIREWORK.get()))
                    .addCriterion("has_laba_porridge",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.LABA_PORRIDGE.get()))
                    .addCriterion("has_laba_garlic",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.LABA_GARLIC.get()))
                    .save(saver, id("root"), existingFiles);

            generateFestivalPrep(root, saver, existingFiles);

            Advancement.Builder.advancement()
                    .parent(root)
                    .display(
                            ModItems.SNAP_CRACKER.get(),
                            Component.translatable(titleKey("snap_pop")),
                            Component.translatable(descriptionKey("snap_pop")),
                            null,
                            AdvancementType.TASK,
                            true,
                            true,
                            false)
                    .addCriterion("snap_pop", SimpleEventTrigger.createCriterion(ModCriteriaTriggers.SNAP_POP.get()))
                    .save(saver, id("snap_pop"), existingFiles);

            Advancement.Builder.advancement()
                    .parent(root)
                    .display(
                            ModItems.SPARKLER.get(),
                            Component.translatable(titleKey("sparkler_night")),
                            Component.translatable(descriptionKey("sparkler_night")),
                            null,
                            AdvancementType.TASK,
                            true,
                            true,
                            false)
                    .addCriterion("sparkler_night",
                            SimpleEventTrigger.createCriterion(ModCriteriaTriggers.SPARKLER_NIGHT.get()))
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
                    .addCriterion("bow_shot", SimpleEventTrigger.createCriterion(ModCriteriaTriggers.BOW_SHOT.get()))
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
                            SimpleEventTrigger.createCriterion(ModCriteriaTriggers.BLAST_FISHING.get()))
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
                            SimpleEventTrigger.createCriterion(ModCriteriaTriggers.CHEST_PRANK.get()))
                    .save(saver, id("chest_prank"), existingFiles);

            Advancement.Builder.advancement()
                    .parent(root)
                    .display(
                            ModItems.BIG_FIREWORK.get(),
                            Component.translatable(titleKey("sky_rider")),
                            Component.translatable(descriptionKey("sky_rider")),
                            null,
                            AdvancementType.CHALLENGE,
                            true,
                            true,
                            false)
                    .addCriterion("sky_rider",
                            SimpleEventTrigger.createCriterion(ModCriteriaTriggers.SKY_RIDER.get()))
                    .save(saver, id("sky_rider"), existingFiles);

            Advancement.Builder.advancement()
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
                    .save(saver, id("basin_head"), existingFiles);
        }

        private static void generateFestivalPrep(AdvancementHolder root, Consumer<AdvancementHolder> saver,
                                                 ExistingFileHelper existingFiles) {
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
                    .addCriterion(craftedPorridge,
                            RecipeCraftedTrigger.TriggerInstance.craftedItem(ModItems.LABA_PORRIDGE.getId()))
                    .addCriterion(atePorridge, ConsumeItemTrigger.TriggerInstance.usedItem(ModItems.LABA_PORRIDGE.get()))
                    .addCriterion(craftedGarlic,
                            RecipeCraftedTrigger.TriggerInstance.craftedItem(ModItems.LABA_GARLIC.getId()))
                    .addCriterion(ateGarlic, ConsumeItemTrigger.TriggerInstance.usedItem(ModItems.LABA_GARLIC.get()))
                    .requirements(new AdvancementRequirements(List.of(
                            List.of(craftedPorridge, craftedGarlic),
                            List.of(craftedPorridge, ateGarlic),
                            List.of(atePorridge, craftedGarlic),
                            List.of(atePorridge, ateGarlic))))
                    .save(saver, FestivalProgress.LABA_PREP, existingFiles);

            Advancement.Builder.advancement()
                    .parent(labaPrep)
                    .display(ModItems.KITCHEN_GOD_CANDY.get(), Component.translatable(titleKey(blessing)),
                            Component.translatable(descriptionKey(blessing)), null, AdvancementType.GOAL, true, true, false)
                    .addCriterion("offered_candy",
                            SimpleEventTrigger.createCriterion(ModCriteriaTriggers.KITCHEN_GOD_OFFERING.get()))
                    .save(saver, FestivalProgress.KITCHEN_GOD_BLESSING, existingFiles);
        }

        private static ResourceLocation id(String name) {
            return ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, name);
        }
    }
}
