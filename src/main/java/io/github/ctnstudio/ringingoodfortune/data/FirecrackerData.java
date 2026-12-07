package io.github.ctnstudio.ringingoodfortune.data;

import java.util.List;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.common.data.LanguageProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.firecracker.FirecrackerContent;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class FirecrackerData {
    @SubscribeEvent
    public static void gather(GatherDataEvent event) {
        var generator = event.getGenerator();
        var output = generator.getPackOutput();
        var registries = event.getLookupProvider();
        generator.addProvider(event.includeClient(), new BlockStateProvider(
                output, RingInGoodFortune.MOD_ID, event.getExistingFileHelper()) {
            @Override
            protected void registerStatesAndModels() {
                var block = FirecrackerContent.BLOCK.get();
                var model = models().withExistingParent(FirecrackerContent.BLOCK.getId().getPath(), mcLoc("block/block"))
                        .texture("particle", mcLoc("block/red_concrete"))
                        .texture("paper", mcLoc("block/red_concrete"))
                        .texture("cap", mcLoc("block/bamboo_block_top"))
                        .texture("fuse", mcLoc("block/brown_terracotta"));
                model.element().from(6, 0, 2).to(10, 4, 14)
                        .allFaces((direction, face) -> face.texture(switch (direction) {
                            case NORTH, SOUTH -> "#cap";
                            default -> "#paper";
                        })).end();
                model.element().from(7.5F, 2, 1).to(8.5F, 3, 2).texture("#fuse").end();
                simpleBlock(block, model);
                simpleBlockItem(block, model);
            }
        });
        generator.addProvider(event.includeClient(), language(output, "en_us", "Small Firecracker"));
        generator.addProvider(event.includeClient(), language(output, "zh_cn", "小鞭炮"));
        generator.addProvider(event.includeClient(), new FirecrackerParticleProvider(output));
        generator.addProvider(event.includeServer(), new EntityTypeTagsProvider(
                output, registries, RingInGoodFortune.MOD_ID, event.getExistingFileHelper()) {
            @Override
            protected void addTags(HolderLookup.Provider lookup) {
                tag(FirecrackerContent.FRIGHTENED_BY_FIRECRACKERS)
                        .addTag(EntityTypeTags.SKELETONS)
                        .addTag(EntityTypeTags.ZOMBIES)
                        .add(EntityType.CREEPER);
            }
        });
        generator.addProvider(event.includeServer(), new RecipeProvider(output, registries) {
            @Override
            protected void buildRecipes(RecipeOutput recipeOutput) {
                ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, FirecrackerContent.ITEM.get())
                        .requires(Items.PAPER)
                        .requires(Items.RED_DYE)
                        .requires(Items.BAMBOO)
                        .requires(Items.GUNPOWDER)
                        .unlockedBy("has_gunpowder", has(Items.GUNPOWDER))
                        .save(recipeOutput);
            }
        });
        generator.addProvider(event.includeServer(), new LootTableProvider(output, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(FirecrackerLoot::new, LootContextParamSets.BLOCK)),
                registries));
    }

    private static LanguageProvider language(PackOutput output, String locale, String name) {
        return new LanguageProvider(output, RingInGoodFortune.MOD_ID, locale) {
            @Override
            protected void addTranslations() {
                add(FirecrackerContent.BLOCK.get(), name);
                add(FirecrackerContent.PROJECTILE.get(), name);
                String itemKey = FirecrackerContent.ITEM.get().getDescriptionId();
                if (!itemKey.equals(FirecrackerContent.BLOCK.get().getDescriptionId())) {
                    add(itemKey, name);
                }
            }
        };
    }

    private static final class FirecrackerLoot extends BlockLootSubProvider {
        private FirecrackerLoot(HolderLookup.Provider registries) {
            super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
        }

        @Override
        protected void generate() {
            add(FirecrackerContent.BLOCK.get(), createSingleItemTable(FirecrackerContent.ITEM.get())
                    .apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                            .include(FirecrackerContent.FUSE.get())));
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            return List.of(FirecrackerContent.BLOCK.get());
        }
    }
}
