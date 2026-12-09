package io.github.ctnstudio.ringingoodfortune.data.client.model;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;
import io.github.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public final class FirecrackerModelProvider extends BlockStateProvider {
    public FirecrackerModelProvider(PackOutput output, ExistingFileHelper existingFiles) {
        super(output, RingInGoodFortune.MOD_ID, existingFiles);
    }

    @Override
    protected void registerStatesAndModels() {
        registerGeoPropBlock(ModBlocks.FIRECRACKER);
        registerGeoPropBlock(ModBlocks.WATER_FIRECRACKER);
        registerGeoPropBlock(ModBlocks.FESTIVAL_FIREWORK);
        registerGeoPropBlock(ModBlocks.TWO_STAGE_FIRECRACKER);
        registerGeoPropBlock(ModBlocks.BIG_FIREWORK);
        registerGeoPropBlock(ModBlocks.MATCH_CRACKER);
        registerGeoPropBlock(ModBlocks.LIGHTER);
        registerGeoPropBlock(ModBlocks.FIRECRACKER_STRING);
        registerGeoPropBlock(ModBlocks.EXPLOSIVE_BAMBOO);
        registerFuseWireBlocks();

        registerItemModels();
        registerPlannedModels();
    }

    private void registerPlannedModels() {
        for (var block : ModBlocks.PLANNED_BLOCKS) {
            String path = block.getId().getPath();
            var model = block == ModBlocks.RED_LANTERN
                    ? models().withExistingParent("block/" + path, mcLoc("block/template_lantern"))
                            .texture("lantern", modLoc("block/" + path))
                    : models().getBuilder("block/" + path);
            simpleBlock(block.get(), model);
        }
        for (ModItems.PlannedItem planned : ModItems.PLANNED_ITEMS) {
            if (planned.hasTexture()) {
                itemModels().basicItem(planned.item());
            } else {
                itemModels().getBuilder(BuiltInRegistries.ITEM.getKey(planned.item()).getPath());
            }
        }
    }

    private void registerGeoPropBlock(DeferredBlock<? extends Block> block) {
        String path = block.getId().getPath();
        var model = models().getBuilder("block/" + path)
                .texture("particle", ModGeoResources.textureSprite(block.getId()));
        simpleBlock(block.get(), model);
    }

    private void registerFuseWireBlocks() {
        float inner = 8.0F - FuseWireBlock.MODEL_HALF_WIDTH;
        float outer = 8.0F + FuseWireBlock.MODEL_HALF_WIDTH;
        float base = FuseWireBlock.MODEL_BASE_Y;
        float top = base + FuseWireBlock.MODEL_HEIGHT;
        var center = fuseWireModel("center");
        fuseWireBox(center, inner, base, inner, outer, top, outer);
        var arm = fuseWireModel("arm");
        fuseWireBox(arm, inner, base, 0.0F, outer, top, inner);
        var climb = fuseWireModel("climb");
        fuseWireBox(climb, inner, base, 0.0F, outer, top, inner);
        fuseWireBox(climb, inner, top, 0.0F, outer, top + 16.0F, FuseWireBlock.MODEL_HEIGHT);
        var lit = fuseWireModel("lit");

        for (var block : new FuseWireBlock[]{ModBlocks.FUSE.get(), ModBlocks.FAST_FUSE.get(), ModBlocks.STRONG_FUSE.get()}) {
            var parts = getMultipartBuilder(block);
            parts.part().modelFile(center).addModel().condition(FuseWireBlock.LIT, false).end();
            parts.part().modelFile(lit).addModel().condition(FuseWireBlock.LIT, true).end();
            fuseWireArm(parts, FuseWireBlock.NORTH, 0, arm, climb);
            fuseWireArm(parts, FuseWireBlock.EAST, 90, arm, climb);
            fuseWireArm(parts, FuseWireBlock.SOUTH, 180, arm, climb);
            fuseWireArm(parts, FuseWireBlock.WEST, 270, arm, climb);
        }
    }

    private BlockModelBuilder fuseWireModel(String part) {
        var texture = modLoc("block/fuse_wire");
        return models().getBuilder("block/fuse_wire_" + part).ao(false)
                .texture("particle", texture).texture("wire", texture);
    }

    private static void fuseWireBox(BlockModelBuilder model, float minX, float minY, float minZ,
                                    float maxX, float maxY, float maxZ) {
        model.element().from(minX, minY, minZ).to(maxX, maxY, maxZ)
                .allFaces((direction, face) -> face.texture("#wire").uvs(0, 0, 16, 16).tintindex(0));
    }

    private static void fuseWireArm(MultiPartBlockStateBuilder parts, EnumProperty<RedstoneSide> direction,
                                    int rotation, ModelFile arm, ModelFile climb) {
        parts.part().modelFile(arm).rotationY(rotation).addModel()
                .condition(FuseWireBlock.LIT, false).condition(direction, RedstoneSide.SIDE).end();
        parts.part().modelFile(climb).rotationY(rotation).addModel()
                .condition(FuseWireBlock.LIT, false).condition(direction, RedstoneSide.UP).end();
    }

    private void registerItemModels() {
        itemModels().basicItem(ModItems.FIRECRACKER.get());
        itemModels().basicItem(ModItems.WATER_FIRECRACKER.get());
        itemModels().basicItem(ModItems.MATCH_CRACKER.get());
        itemModels().basicItem(ModItems.TWO_STAGE_FIRECRACKER.get());
        itemModels().basicItem(ModItems.SNAP_CRACKER.get());
        itemModels().basicItem(ModItems.FESTIVAL_FIREWORK.get());
        itemModels().basicItem(ModItems.BIG_FIREWORK.get());
        itemModels().basicItem(ModItems.IRON_BASIN.get());
        itemModels().basicItem(ModItems.LIGHTER.get());
        itemModels().basicItem(ModItems.FIRECRACKER_STRING.get());
        itemModels().basicItem(ModItems.EXPLOSIVE_BAMBOO.get());
        itemModels().basicItem(ModItems.FUSE.get());
        itemModels().basicItem(ModItems.FAST_FUSE.get());
        itemModels().basicItem(ModItems.STRONG_FUSE.get());
        itemModels().basicItem(ModItems.FESTIVAL_GUIDE.get());
        itemModels().basicItem(ModItems.LABA_PORRIDGE.get());
        itemModels().basicItem(ModItems.KITCHEN_GOD_CANDY.get());
        itemModels().getBuilder(ModItems.LABA_GARLIC.getId().getPath());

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
