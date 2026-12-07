package io.github.ctnstudio.ringingoodfortune.data.client.model;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public final class FirecrackerModelProvider extends BlockStateProvider {
    public FirecrackerModelProvider(PackOutput output, ExistingFileHelper existingFiles) {
        super(output, RingInGoodFortune.MOD_ID, existingFiles);
    }

    @Override
    protected void registerStatesAndModels() {
        registerExistingBlockModel(ModBlocks.FIRECRACKER);
        var waterFirecrackerModel = models().getExistingFile(modLoc("block/" + ModBlocks.FIRECRACKER.getId().getPath()));
        simpleBlock(ModBlocks.WATER_FIRECRACKER.get(), waterFirecrackerModel);
        simpleBlockItem(ModBlocks.WATER_FIRECRACKER.get(), waterFirecrackerModel);
        registerExistingBlockModel(ModBlocks.FESTIVAL_FIREWORK);
        simpleBlock(ModBlocks.TWO_STAGE_FIRECRACKER.get(),
                models().getExistingFile(modLoc("block/" + ModBlocks.TWO_STAGE_FIRECRACKER.getId().getPath())));
        registerExistingBlockModel(ModBlocks.BIG_FIREWORK);
        registerExistingBlockModel(ModBlocks.IRON_BASIN);
        registerItemModels();
    }

    private void registerExistingBlockModel(DeferredBlock<? extends Block> block) {
        var model = models().getExistingFile(modLoc("block/" + block.getId().getPath()));
        simpleBlock(block.get(), model);
        simpleBlockItem(block.get(), model);
    }

    private void registerItemModels() {
        itemModels().basicItem(ModItems.SNAP_CRACKER.get());
        itemModels().basicItem(ModItems.TWO_STAGE_FIRECRACKER.get());
        var sparklerLit = itemModels().withExistingParent("sparkler_lit", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/sparkler_lit"));
        itemModels().withExistingParent(ModItems.SPARKLER.getId().getPath(), mcLoc("item/generated"))
                .texture("layer0", modLoc("item/sparkler"))
                .override()
                .predicate(modLoc("lit"), 1.0F)
                .model(sparklerLit)
                .end();
    }
}
