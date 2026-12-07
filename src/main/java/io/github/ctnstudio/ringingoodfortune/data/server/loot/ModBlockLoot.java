package io.github.ctnstudio.ringingoodfortune.data.server.loot;

import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import java.util.List;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;

public final class ModBlockLoot extends BlockLootSubProvider {
    public ModBlockLoot(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        add(ModBlocks.FIRECRACKER.get(), createSingleItemTable(ModItems.FIRECRACKER.get())
                .apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                        .include(ModDataComponents.FUSE.get())));
        dropSelf(ModBlocks.FESTIVAL_FIREWORK.get());
        dropSelf(ModBlocks.BIG_FIREWORK.get());
        dropSelf(ModBlocks.IRON_BASIN.get());
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return List.of(
                ModBlocks.FIRECRACKER.get(),
                ModBlocks.FESTIVAL_FIREWORK.get(),
                ModBlocks.BIG_FIREWORK.get(),
                ModBlocks.IRON_BASIN.get());
    }
}
