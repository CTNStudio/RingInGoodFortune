package top.ctnstudio.ringingoodfortune.data.client.model;

import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.loaders.SeparateTransformsModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.ModelProvider;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;
import top.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import top.ctnstudio.ringingoodfortune.registry.RGFBlocks;
import top.ctnstudio.ringingoodfortune.registry.RGFItems;

public final class ModModelProvider extends BlockStateProvider {
	private static final String PLACEHOLDER = "block/unfinished";

	public ModModelProvider(PackOutput output, ExistingFileHelper existingFiles) {
		super(output, RingInGoodFortune.MOD_ID, existingFiles);
	}

	private static void fuseWireBox(
			BlockModelBuilder model,
			float minX, float minY, float minZ,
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

	@Override
	protected void registerStatesAndModels() {
		simpleBlock(RGFBlocks.FIREWORK_RACK.get(), models().getExistingFile(modLoc("block/firework_rack")));
		simpleBlock(RGFBlocks.FIREWORK_WORKBENCH.get(), models().getExistingFile(modLoc("block/firework_workbench")));
		GeoParticleAtlas.BLOCKS.forEach(this::registerGeoPropBlock);
		registerFuseWireBlocks();

		registerItemModels();
		registerPlannedBlocks();
	}

	private void registerPlannedBlocks() {
		registerPlannedBlock(RGFBlocks.FIRECRACKER_BIG_RED);
		registerFixture(RGFBlocks.RED_LANTERN, "lantern_round");
		registerFixture(RGFBlocks.MEDIUM_RED_LANTERN, "lantern_round");
		registerFixture(RGFBlocks.LARGE_RED_LANTERN, "lantern_round");
		registerFixture(RGFBlocks.MEDIUM_FESTIVAL_LANTERN, "festival_lantern");
		registerFixture(RGFBlocks.LARGE_FESTIVAL_LANTERN, "festival_lantern");
		registerPlannedBlock(RGFBlocks.PAPER_CUT);
		registerPlannedBlock(RGFBlocks.ZHONG_KUI_PRINT);
		registerPlannedBlock(RGFBlocks.CAISHEN_PRINT);
		registerPlannedBlock(RGFBlocks.WHOLE_FISH);
		registerPlannedBlock(RGFBlocks.POON_CHOI);
		registerPlannedBlock(RGFBlocks.RICE_CAKE);
		registerPlannedBlock(RGFBlocks.KITCHEN_GOD_ALTAR);
		registerPlannedBlock(RGFBlocks.CAISHEN_STATUE);
		registerPlannedBlock(RGFBlocks.GUZHENG_STAND);
		registerFixture(RGFBlocks.FESTIVAL_LANTERN, "festival_lantern");
		registerFixture(RGFBlocks.INCENSE_BURNER, "incense_burner");
		registerFixture(RGFBlocks.INCENSE, "incense");
	}

	private void registerPlannedBlock(DeferredBlock<? extends Block> block) {
		String path = block.getId().getPath();
		simpleBlock(block.get(), models().cubeAll("block/" + path, modLoc(PLACEHOLDER)));
	}

	private void registerFixture(DeferredBlock<? extends Block> block, String particle) {
		var model = models().getBuilder("block/" + block.getId().getPath()).texture("particle", modLoc("block/" + particle));
		simpleBlock(block.get(), model);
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

		for (var block : new FuseWireBlock[]{RGFBlocks.FUSE.get(), RGFBlocks.FAST_FUSE.get(), RGFBlocks.STRONG_FUSE.get()}) {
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

	private void registerItemModels() {
		for (var item : RGFItems.ITEMS.getEntries()) {
			if (item == RGFItems.FIREWORK_SPARKLER) {
				continue;
			}
			String path = item.getId().getPath();
			if (item == RGFItems.WRITING_BRUSH) {
				itemModels().withExistingParent(path, modLoc("festival/brush_handheld")).texture("layer0", modLoc("item/" + path));
			} else if (item == RGFItems.BROOM || item == RGFItems.FIRECRACKER_LARGE || item == RGFItems.INCENSE) {
				heldModel(path);
			} else if (item == RGFItems.MEDIUM_RED_LANTERN || item == RGFItems.LARGE_RED_LANTERN) {
				itemModels().withExistingParent(path, modLoc("festival/red_lantern"));
			} else if (item == RGFItems.MEDIUM_FESTIVAL_LANTERN || item == RGFItems.LARGE_FESTIVAL_LANTERN) {
				itemModels().withExistingParent(path, modLoc("festival/festival_lantern"));
			} else if (item == RGFItems.RED_LANTERN || item == RGFItems.FESTIVAL_LANTERN || item == RGFItems.INCENSE_BURNER) {
				itemModels().withExistingParent(path, modLoc("festival/" + path));
			} else if (!ModGeoResources.path(path).equals(path) && itemModels().existingFileHelper.exists(
					modLoc("item/" + ModGeoResources.path(path)), ModelProvider.TEXTURE)) {
				itemModels().withExistingParent(path, mcLoc("item/generated"))
						.texture("layer0", modLoc("item/" + ModGeoResources.path(path)));
			} else if (itemModels().existingFileHelper.exists(modLoc("item/" + path), ModelProvider.TEXTURE)) {
				itemModels().basicItem(item.get());
			} else {
				itemModels().withExistingParent(path, mcLoc("item/generated")).texture("layer0", modLoc(PLACEHOLDER));
			}
		}

		var sparklerLit = heldModel("firework_sparkler_lit");
		heldModel(RGFItems.FIREWORK_SPARKLER.getId().getPath())
				.override()
				.predicate(modLoc("lit"), 1.0F)
				.model(sparklerLit)
				.end();
	}

	private ItemModelBuilder heldModel(String name) {
		var models = itemModels();
		return models.getBuilder(name).guiLight(BlockModel.GuiLight.FRONT)
				.texture("particle", modLoc("item/" + ModGeoResources.path(name)))
				.customLoader(SeparateTransformsModelBuilder::begin)
				.base(models.nested().parent(models.getExistingFile(modLoc("festival/" + ModGeoResources.path(name)))))
				.perspective(ItemDisplayContext.GUI, models.nested().parent(models.getExistingFile(modLoc("festival/gui/" + ModGeoResources.path(name)))))
				.end();
	}
}
