package io.github.ctnstudio.ringingoodfortune.data.server.loot;

import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import java.util.List;
import java.util.Set;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;

public final class ModBlockLoot extends BlockLootSubProvider {
    public ModBlockLoot(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropFirecracker(ModBlocks.FIRECRACKER.get(), ModItems.FIRECRACKER.get());
        dropFirecracker(ModBlocks.WATER_FIRECRACKER.get(), ModItems.WATER_FIRECRACKER.get());
        dropFirecracker(ModBlocks.MATCH_CRACKER.get(), ModItems.MATCH_CRACKER.get());
        dropFirework(ModBlocks.FESTIVAL_FIREWORK.get());
        dropFirework(ModBlocks.TWO_STAGE_FIRECRACKER.get());
        dropFirework(ModBlocks.BIG_FIREWORK.get());
        dropSelf(ModBlocks.LIGHTER.get());
        dropSelf(ModBlocks.FIRECRACKER_STRING.get());
        dropSelf(ModBlocks.EXPLOSIVE_BAMBOO.get());
        dropSelf(ModBlocks.FUSE.get());
        dropSelf(ModBlocks.FAST_FUSE.get());
        dropSelf(ModBlocks.STRONG_FUSE.get());
    }

    private void dropFirecracker(Block block, Item item) {
        add(block, createSingleItemTable(item)
                .apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                        .include(ModDataComponents.FUSE.get())
                        .include(ModDataComponents.HONEYCOMB_WATERPROOF.get())));
    }

    private void dropFirework(Block block) {
        add(block, createSingleItemTable(block)
                .apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                        .include(DataComponents.FIREWORKS))
                .apply(SetComponentsFunction.setComponent(ModDataComponents.HONEYCOMB_WATERPROOF.get(), true)
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                .setProperties(StatePropertiesPredicate.Builder.properties()
                                        .hasProperty(FirecrackerWaterproof.COATED, true)))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return List.of(
                ModBlocks.FIRECRACKER.get(),
                ModBlocks.WATER_FIRECRACKER.get(),
                ModBlocks.MATCH_CRACKER.get(),
                ModBlocks.FESTIVAL_FIREWORK.get(),
                ModBlocks.TWO_STAGE_FIRECRACKER.get(),
                ModBlocks.BIG_FIREWORK.get(),
                ModBlocks.LIGHTER.get(),
                ModBlocks.FIRECRACKER_STRING.get(),
                ModBlocks.EXPLOSIVE_BAMBOO.get(),
                ModBlocks.FUSE.get(),
                ModBlocks.FAST_FUSE.get(),
                ModBlocks.STRONG_FUSE.get());
    }
}
