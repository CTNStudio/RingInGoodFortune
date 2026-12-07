package io.github.ctnstudio.ringingoodfortune.data.client.model;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public final class FirecrackerModelProvider extends BlockStateProvider {
    public FirecrackerModelProvider(PackOutput output, ExistingFileHelper existingFiles) {
        super(output, RingInGoodFortune.MOD_ID, existingFiles);
    }

    @Override
    protected void registerStatesAndModels() {
        registerFirecrackerBlock();
        registerFestivalFireworkBlock();
        registerBigFireworkBlock();
        registerIronBasinBlock();
        registerItemModels();
    }

    private void registerFirecrackerBlock() {
        var block = ModBlocks.FIRECRACKER.get();
        var model = models().withExistingParent(ModBlocks.FIRECRACKER.getId().getPath(), mcLoc("block/block"))
                .texture("particle", modLoc("block/firecracker_body"))
                .texture("paper", modLoc("block/firecracker_body"))
                .texture("cap", modLoc("block/firecracker_end"))
                .texture("fuse", modLoc("block/firecracker_fuse"));
        model.element().from(6, 0, 2).to(10, 4, 14)
                .allFaces((direction, face) -> face.texture(switch (direction) {
                    case NORTH, SOUTH -> "#cap";
                    default -> "#paper";
                })).end();
        model.element().from(7.5F, 2, 1).to(8.5F, 3, 2)
                .allFaces((direction, face) -> face.texture("#fuse")).end();
        simpleBlock(block, model);
        simpleBlockItem(block, model);
    }

    private void registerFestivalFireworkBlock() {
        var block = ModBlocks.FESTIVAL_FIREWORK.get();
        var model = models().withExistingParent(ModBlocks.FESTIVAL_FIREWORK.getId().getPath(), mcLoc("block/block"))
                .texture("particle", modLoc("block/festival_firework_body"))
                .texture("body", modLoc("block/festival_firework_body"))
                .texture("top", modLoc("block/festival_firework_top"));
        model.element().from(5, 0, 5).to(11, 10, 11)
                .allFaces((direction, face) -> face.texture(switch (direction) {
                    case UP, DOWN -> "#top";
                    default -> "#body";
                })).end();
        simpleBlock(block, model);
        simpleBlockItem(block, model);
    }

    private void registerBigFireworkBlock() {
        var block = ModBlocks.BIG_FIREWORK.get();
        var model = models().withExistingParent(ModBlocks.BIG_FIREWORK.getId().getPath(), mcLoc("block/block"))
                .texture("particle", modLoc("block/big_firework_body"))
                .texture("body", modLoc("block/big_firework_body"))
                .texture("top", modLoc("block/big_firework_top"));
        model.element().from(3, 0, 3).to(13, 15, 13)
                .allFaces((direction, face) -> face.texture(switch (direction) {
                    case UP, DOWN -> "#top";
                    default -> "#body";
                })).end();
        simpleBlock(block, model);
        simpleBlockItem(block, model);
    }

    private void registerIronBasinBlock() {
        var block = ModBlocks.IRON_BASIN.get();
        var model = models().withExistingParent(ModBlocks.IRON_BASIN.getId().getPath(), mcLoc("block/block"))
                .texture("particle", modLoc("block/iron_basin_side"))
                .texture("side", modLoc("block/iron_basin_side"))
                .texture("bottom", modLoc("block/iron_basin_bottom"));
        model.element().from(2, 0, 2).to(14, 1, 14)
                .allFaces((direction, face) -> face.texture(switch (direction) {
                    case UP, DOWN -> "#bottom";
                    default -> "#side";
                })).end();
        model.element().from(2, 1, 2).to(14, 6, 3)
                .allFaces((direction, face) -> face.texture("#side")).end();
        model.element().from(2, 1, 13).to(14, 6, 14)
                .allFaces((direction, face) -> face.texture("#side")).end();
        model.element().from(2, 1, 3).to(3, 6, 13)
                .allFaces((direction, face) -> face.texture("#side")).end();
        model.element().from(13, 1, 3).to(14, 6, 13)
                .allFaces((direction, face) -> face.texture("#side")).end();
        simpleBlock(block, model);
        simpleBlockItem(block, model);
    }

    private void registerItemModels() {
        itemModels().basicItem(ModItems.SNAP_CRACKER.get());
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
