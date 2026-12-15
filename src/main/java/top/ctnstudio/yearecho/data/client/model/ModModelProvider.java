package top.ctnstudio.yearecho.data.client.model;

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
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.block.firecracker.FuseWireBlock;
import top.ctnstudio.yearecho.common.resource.ModGeoResources;
import top.ctnstudio.yearecho.registry.YearEchoBlocks;
import top.ctnstudio.yearecho.registry.YearEchoItems;

public final class ModModelProvider extends BlockStateProvider {
	private static final String PLACEHOLDER = "block/unfinished";

	public ModModelProvider(PackOutput output, ExistingFileHelper existingFiles) {
		super(output, YearEcho.MOD_ID, existingFiles);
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
		simpleBlock(YearEchoBlocks.FIREWORK_RACK.get(), models().getExistingFile(modLoc("block/firework_rack")));
		simpleBlock(YearEchoBlocks.FIREWORK_WORKBENCH.get(), models().getExistingFile(modLoc("block/firework_workbench")));
		GeoParticleAtlas.BLOCKS.forEach(this::registerGeoPropBlock);
		registerFuseWireBlocks();

		registerItemModels();
		registerPlannedBlocks();
	}

	private void registerPlannedBlocks() {
		registerPlannedBlock(YearEchoBlocks.FIRECRACKER_BIG_RED);
		registerFixture(YearEchoBlocks.RED_LANTERN, "lantern_round");
		registerFixture(YearEchoBlocks.MEDIUM_RED_LANTERN, "lantern_round");
		registerFixture(YearEchoBlocks.LARGE_RED_LANTERN, "lantern_round");
		registerFixture(YearEchoBlocks.MEDIUM_FESTIVAL_LANTERN, "festival_lantern");
		registerFixture(YearEchoBlocks.LARGE_FESTIVAL_LANTERN, "festival_lantern");
		registerPlannedBlock(YearEchoBlocks.PAPER_CUT);
		registerPlannedBlock(YearEchoBlocks.ZHONG_KUI_PRINT);
		registerPlannedBlock(YearEchoBlocks.CAISHEN_PRINT);
		registerPlannedBlock(YearEchoBlocks.WHOLE_FISH);
		registerPlannedBlock(YearEchoBlocks.POON_CHOI);
		registerPlannedBlock(YearEchoBlocks.RICE_CAKE);
		registerPlannedBlock(YearEchoBlocks.KITCHEN_GOD_ALTAR);
		registerPlannedBlock(YearEchoBlocks.CAISHEN_STATUE);
		registerPlannedBlock(YearEchoBlocks.GUZHENG_STAND);
		registerFixture(YearEchoBlocks.FESTIVAL_LANTERN, "festival_lantern");
		registerFixture(YearEchoBlocks.INCENSE_BURNER, "incense_burner");
		registerFixture(YearEchoBlocks.INCENSE, "incense");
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

		for (var block : new FuseWireBlock[]{YearEchoBlocks.FUSE.get(), YearEchoBlocks.FAST_FUSE.get(), YearEchoBlocks.STRONG_FUSE.get()}) {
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
		for (var item : YearEchoItems.ITEMS.getEntries()) {
			if (item == YearEchoItems.FIREWORK_SPARKLER) {
				continue;
			}
			String path = item.getId().getPath();
			if (item == YearEchoItems.WRITING_BRUSH) {
				itemModels().withExistingParent(path, modLoc("festival/brush_handheld")).texture("layer0", modLoc("item/" + path));
			} else if (item == YearEchoItems.BROOM || item == YearEchoItems.FIRECRACKER_LARGE || item == YearEchoItems.INCENSE) {
				heldModel(path);
			} else if (item == YearEchoItems.MEDIUM_RED_LANTERN || item == YearEchoItems.LARGE_RED_LANTERN) {
				itemModels().withExistingParent(path, modLoc("festival/red_lantern"));
			} else if (item == YearEchoItems.MEDIUM_FESTIVAL_LANTERN || item == YearEchoItems.LARGE_FESTIVAL_LANTERN) {
				itemModels().withExistingParent(path, modLoc("festival/festival_lantern"));
			} else if (item == YearEchoItems.RED_LANTERN || item == YearEchoItems.FESTIVAL_LANTERN || item == YearEchoItems.INCENSE_BURNER) {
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
		heldModel(YearEchoItems.FIREWORK_SPARKLER.getId().getPath())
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
