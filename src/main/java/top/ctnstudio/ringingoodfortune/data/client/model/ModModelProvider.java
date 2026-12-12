package top.ctnstudio.ringingoodfortune.data.client.model;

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
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;
import top.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import top.ctnstudio.ringingoodfortune.registry.RGFBlocks;
import top.ctnstudio.ringingoodfortune.registry.RGFItems;

public final class ModModelProvider extends BlockStateProvider {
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
		registerGeoPropBlock(RGFBlocks.FIRECRACKER);
		registerGeoPropBlock(RGFBlocks.WATER_FIRECRACKER);
		registerGeoPropBlock(RGFBlocks.FESTIVAL_FIREWORK);
		registerGeoPropBlock(RGFBlocks.TWO_STAGE_FIRECRACKER);
		registerGeoPropBlock(RGFBlocks.BIG_FIREWORK);
		registerGeoPropBlock(RGFBlocks.MATCH_CRACKER);
		registerGeoPropBlock(RGFBlocks.LIGHTER);
		registerGeoPropBlock(RGFBlocks.FIRECRACKER_STRING);
		registerGeoPropBlock(RGFBlocks.EXPLOSIVE_BAMBOO);
		registerFuseWireBlocks();

		registerItemModels();
		registerPlannedModels();
	}

	private void registerPlannedModels() {
		registerPlannedBlock(RGFBlocks.BIG_RED_CRACKER);
		registerPlannedBlock(RGFBlocks.RED_LANTERN);
		registerPlannedBlock(RGFBlocks.PAPER_CUT);
		registerPlannedBlock(RGFBlocks.COUPLET_UPPER);
		registerPlannedBlock(RGFBlocks.COUPLET_LOWER);
		registerPlannedBlock(RGFBlocks.COUPLET_BANNER);
		registerPlannedBlock(RGFBlocks.FU);
		registerPlannedBlock(RGFBlocks.INVERTED_FU);
		registerPlannedBlock(RGFBlocks.QIN_QIONG_PRINT);
		registerPlannedBlock(RGFBlocks.YUCHI_GONG_PRINT);
		registerPlannedBlock(RGFBlocks.ZHONG_KUI_PRINT);
		registerPlannedBlock(RGFBlocks.CAISHEN_PRINT);
		registerPlannedBlock(RGFBlocks.WHOLE_FISH);
		registerPlannedBlock(RGFBlocks.POON_CHOI);
		registerPlannedBlock(RGFBlocks.RICE_CAKE);
		registerPlannedBlock(RGFBlocks.KITCHEN_GOD_ALTAR);
		registerPlannedBlock(RGFBlocks.CAISHEN_STATUE);
		registerPlannedBlock(RGFBlocks.GUZHENG_STAND);
		registerPlannedBlock(RGFBlocks.FESTIVAL_LANTERN);
		itemModels().basicItem(RGFItems.RED_PAPER.get());
		itemModels().basicItem(RGFItems.WRITING_BRUSH.get());
		itemModels().getBuilder(RGFItems.GUZHENG.getId().getPath());
		itemModels().basicItem(RGFItems.SHEET_MUSIC.get());
		itemModels().getBuilder(RGFItems.DUMPLING.getId().getPath());
		itemModels().getBuilder(RGFItems.CANDY.getId().getPath());
		itemModels().getBuilder(RGFItems.RED_DATE.getId().getPath());
		itemModels().getBuilder(RGFItems.TANGYUAN.getId().getPath());
		itemModels().getBuilder(RGFItems.YUANXIAO.getId().getPath());
		itemModels().getBuilder(RGFItems.RED_ENVELOPE.getId().getPath());
		itemModels().getBuilder(RGFItems.COPPER_COIN.getId().getPath());
		itemModels().getBuilder(RGFItems.GOLD_INGOT_SYCEE.getId().getPath());
		itemModels().getBuilder(RGFItems.LUCKY_MONEY.getId().getPath());
		itemModels().getBuilder(RGFItems.LION_DANCE_TOKEN.getId().getPath());
		itemModels().getBuilder(RGFItems.GRANDMAS_PICKLED_GREENS.getId().getPath());
		itemModels().getBuilder(RGFItems.BEIJING_SAUCE_PORK.getId().getPath());
		itemModels().getBuilder(RGFItems.PINE_NUT_CORN.getId().getPath());
		itemModels().getBuilder(RGFItems.GINGER_COLA.getId().getPath());
		itemModels().getBuilder(RGFItems.BRAISED_LIONS_HEAD.getId().getPath());
		itemModels().getBuilder(RGFItems.CANDIED_SWEET_POTATO.getId().getPath());
		itemModels().getBuilder(RGFItems.LANGFANG_PORK_GARLIC_SCAPES.getId().getPath());
		itemModels().getBuilder(RGFItems.BAODING_BRAISED_CHICKEN.getId().getPath());
		itemModels().getBuilder(RGFItems.CRISPY_PORK.getId().getPath());
		itemModels().getBuilder(RGFItems.JIANFU_PORK.getId().getPath());
		itemModels().basicItem(RGFItems.ROAST_CHICKEN.get());
		itemModels().getBuilder(RGFItems.BIG_RED_CRACKER.getId().getPath());
		itemModels().basicItem(RGFItems.RED_LANTERN.get());
		itemModels().getBuilder(RGFItems.PAPER_CUT.getId().getPath());
		itemModels().getBuilder(RGFItems.COUPLET_UPPER.getId().getPath());
		itemModels().getBuilder(RGFItems.COUPLET_LOWER.getId().getPath());
		itemModels().getBuilder(RGFItems.COUPLET_BANNER.getId().getPath());
		itemModels().getBuilder(RGFItems.FU.getId().getPath());
		itemModels().getBuilder(RGFItems.INVERTED_FU.getId().getPath());
		itemModels().getBuilder(RGFItems.QIN_QIONG_PRINT.getId().getPath());
		itemModels().getBuilder(RGFItems.YUCHI_GONG_PRINT.getId().getPath());
		itemModels().getBuilder(RGFItems.ZHONG_KUI_PRINT.getId().getPath());
		itemModels().getBuilder(RGFItems.CAISHEN_PRINT.getId().getPath());
		itemModels().getBuilder(RGFItems.WHOLE_FISH.getId().getPath());
		itemModels().getBuilder(RGFItems.POON_CHOI.getId().getPath());
		itemModels().getBuilder(RGFItems.RICE_CAKE.getId().getPath());
		itemModels().getBuilder(RGFItems.KITCHEN_GOD_ALTAR.getId().getPath());
		itemModels().getBuilder(RGFItems.CAISHEN_STATUE.getId().getPath());
		itemModels().getBuilder(RGFItems.GUZHENG_STAND.getId().getPath());
		itemModels().getBuilder(RGFItems.FESTIVAL_LANTERN.getId().getPath());
	}

	private void registerPlannedBlock(DeferredBlock<? extends Block> block) {
		String path = block.getId().getPath();
		var model = block == RGFBlocks.RED_LANTERN
				? models().withExistingParent("block/" + path, mcLoc("block/template_lantern"))
				.texture("lantern", modLoc("block/" + path))
				: models().getBuilder("block/" + path);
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
		itemModels().basicItem(RGFItems.FIRECRACKER.get());
		itemModels().basicItem(RGFItems.WATER_FIRECRACKER.get());
		itemModels().basicItem(RGFItems.MATCH_CRACKER.get());
		itemModels().basicItem(RGFItems.TWO_STAGE_FIRECRACKER.get());
		itemModels().basicItem(RGFItems.SNAP_CRACKER.get());
		itemModels().basicItem(RGFItems.FESTIVAL_FIREWORK.get());
		itemModels().basicItem(RGFItems.BIG_FIREWORK.get());
		itemModels().basicItem(RGFItems.IRON_BASIN.get());
		itemModels().basicItem(RGFItems.LIGHTER.get());
		itemModels().basicItem(RGFItems.FIRECRACKER_STRING.get());
		itemModels().basicItem(RGFItems.EXPLOSIVE_BAMBOO.get());
		itemModels().basicItem(RGFItems.FUSE.get());
		itemModels().basicItem(RGFItems.FAST_FUSE.get());
		itemModels().basicItem(RGFItems.STRONG_FUSE.get());
		itemModels().basicItem(RGFItems.FESTIVAL_GUIDE.get());
		itemModels().basicItem(RGFItems.LABA_PORRIDGE.get());
		itemModels().basicItem(RGFItems.KITCHEN_GOD_CANDY.get());
		itemModels().getBuilder(RGFItems.LABA_GARLIC.getId().getPath());

		var sparklerLit = itemModels().withExistingParent("sparkler_lit", mcLoc("item/generated"))
				.texture("layer0", modLoc("item/sparkler_lit"));
		itemModels().withExistingParent(RGFItems.SPARKLER.getId().getPath(), mcLoc("item/generated"))
				.texture("layer0", modLoc("item/sparkler"))
				.override()
				.predicate(modLoc("lit"), 1.0F)
				.model(sparklerLit)
				.end();
	}
}
