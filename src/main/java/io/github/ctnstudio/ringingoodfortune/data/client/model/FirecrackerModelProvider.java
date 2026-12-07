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
        registerExistingBlockOnly(ModBlocks.FIRECRACKER);
        var waterFirecrackerModel = models().getExistingFile(modLoc("block/" + ModBlocks.FIRECRACKER.getId().getPath()));
        simpleBlock(ModBlocks.WATER_FIRECRACKER.get(), waterFirecrackerModel);
        simpleBlockItem(ModBlocks.WATER_FIRECRACKER.get(), waterFirecrackerModel);
        registerExistingBlockOnly(ModBlocks.FESTIVAL_FIREWORK);
        registerExistingBlockOnly(ModBlocks.TWO_STAGE_FIRECRACKER);
        registerExistingBlockOnly(ModBlocks.BIG_FIREWORK);
        registerExistingBlockOnly(ModBlocks.IRON_BASIN);

        registerGeoPropBlock(ModBlocks.MATCH_CRACKER);
        registerGeoPropBlock(ModBlocks.LIGHTER);
        registerGeoPropBlock(ModBlocks.FIRECRACKER_STRING);
        registerGeoPropBlock(ModBlocks.EXPLOSIVE_BAMBOO);

        registerItemModels();
    }

    private void registerExistingBlockOnly(DeferredBlock<? extends Block> block) {
        var model = models().getExistingFile(modLoc("block/" + block.getId().getPath()));
        simpleBlock(block.get(), model);
    }

    private void registerGeoPropBlock(DeferredBlock<? extends Block> block) {
        String path = block.getId().getPath();
        var model = models().getBuilder("block/" + path)
                .texture("particle", modLoc("geo/" + path));
        simpleBlock(block.get(), model);
    }

    private void registerItemModels() {
        itemModels().basicItem(ModItems.FIRECRACKER.get());
        itemModels().basicItem(ModItems.MATCH_CRACKER.get());
        itemModels().basicItem(ModItems.TWO_STAGE_FIRECRACKER.get());
        itemModels().basicItem(ModItems.SNAP_CRACKER.get());
        itemModels().basicItem(ModItems.FESTIVAL_FIREWORK.get());
        itemModels().basicItem(ModItems.BIG_FIREWORK.get());
        itemModels().basicItem(ModItems.IRON_BASIN.get());
        itemModels().basicItem(ModItems.LIGHTER.get());
        itemModels().basicItem(ModItems.FIRECRACKER_STRING.get());
        itemModels().basicItem(ModItems.EXPLOSIVE_BAMBOO.get());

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
