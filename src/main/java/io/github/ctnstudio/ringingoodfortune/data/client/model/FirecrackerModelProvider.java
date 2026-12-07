package io.github.ctnstudio.ringingoodfortune.data.client.model;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public final class FirecrackerModelProvider extends BlockStateProvider {
    public FirecrackerModelProvider(PackOutput output, ExistingFileHelper existingFiles) {
        super(output, RingInGoodFortune.MOD_ID, existingFiles);
    }

    @Override
    protected void registerStatesAndModels() {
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
}
