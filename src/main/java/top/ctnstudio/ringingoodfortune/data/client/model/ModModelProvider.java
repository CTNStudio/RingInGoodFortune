package top.ctnstudio.ringingoodfortune.data.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.math.Quadrant;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.ConditionBuilder;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.client.render.item.SparklerLitProperty;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;
import top.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import top.ctnstudio.ringingoodfortune.registry.RGFBlocks;
import top.ctnstudio.ringingoodfortune.registry.RGFItems;

import java.util.List;

public final class ModModelProvider extends ModelProvider {
	private static final String[] FACE_DIRECTIONS = {"down", "up", "north", "south", "east", "west"};

	public ModModelProvider(PackOutput output) {
		super(output, RingInGoodFortune.MOD_ID);
	}

	@Override
	protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
		registerGeoPropBlocks(blockModels);
		registerPlannedBlocks(blockModels);
		registerFuseWireBlocks(blockModels);
		registerFlatItems(itemModels);
		registerSparkler(blockModels, itemModels);
	}

	private void registerGeoPropBlocks(BlockModelGenerators blockModels) {
		for (var block : List.of(
				RGFBlocks.FIRECRACKER,
				RGFBlocks.WATER_FIRECRACKER,
				RGFBlocks.FESTIVAL_FIREWORK,
				RGFBlocks.TWO_STAGE_FIRECRACKER,
				RGFBlocks.BIG_FIREWORK,
				RGFBlocks.MATCH_CRACKER,
				RGFBlocks.LIGHTER,
				RGFBlocks.FIRECRACKER_STRING,
				RGFBlocks.EXPLOSIVE_BAMBOO)) {
			Identifier model = blockModel(block);
			blockModels.modelOutput.accept(model, particleOnlyModel(ModGeoResources.textureSprite(block.getId())));
			simpleBlock(blockModels, block.get(), model);
		}
	}

	private void registerPlannedBlocks(BlockModelGenerators blockModels) {
		for (var block : List.of(
				RGFBlocks.BIG_RED_CRACKER,
				RGFBlocks.RED_LANTERN,
				RGFBlocks.PAPER_CUT,
				RGFBlocks.COUPLET_UPPER,
				RGFBlocks.COUPLET_LOWER,
				RGFBlocks.COUPLET_BANNER,
				RGFBlocks.FU,
				RGFBlocks.INVERTED_FU,
				RGFBlocks.QIN_QIONG_PRINT,
				RGFBlocks.YUCHI_GONG_PRINT,
				RGFBlocks.ZHONG_KUI_PRINT,
				RGFBlocks.CAISHEN_PRINT,
				RGFBlocks.WHOLE_FISH,
				RGFBlocks.POON_CHOI,
				RGFBlocks.RICE_CAKE,
				RGFBlocks.KITCHEN_GOD_ALTAR,
				RGFBlocks.CAISHEN_STATUE,
				RGFBlocks.GUZHENG_STAND,
				RGFBlocks.FESTIVAL_LANTERN)) {
			Identifier model = blockModel(block);
			blockModels.modelOutput.accept(model,
					block == RGFBlocks.RED_LANTERN ? lanternModel(model) : emptyModel());
			simpleBlock(blockModels, block.get(), model);
		}
	}

	private void registerFuseWireBlocks(BlockModelGenerators blockModels) {
		float inner = 8.0F - FuseWireBlock.MODEL_HALF_WIDTH;
		float outer = 8.0F + FuseWireBlock.MODEL_HALF_WIDTH;
		float base = FuseWireBlock.MODEL_BASE_Y;
		float top = base + FuseWireBlock.MODEL_HEIGHT;
		float climbTop = top + 16.0F;
		float climbDepth = FuseWireBlock.MODEL_HEIGHT;

		Identifier texture = RingInGoodFortune.id("block/fuse_wire");
		Identifier center = RingInGoodFortune.id("block/fuse_wire_center");
		Identifier arm = RingInGoodFortune.id("block/fuse_wire_arm");
		Identifier climb = RingInGoodFortune.id("block/fuse_wire_climb");
		Identifier lit = RingInGoodFortune.id("block/fuse_wire_lit");

		blockModels.modelOutput.accept(center,
				wireModel(texture, new float[][]{{inner, base, inner, outer, top, outer}}));
		blockModels.modelOutput.accept(arm,
				wireModel(texture, new float[][]{{inner, base, 0.0F, outer, top, inner}}));
		blockModels.modelOutput.accept(climb,
				wireModel(texture, new float[][]{
						{inner, base, 0.0F, outer, top, inner},
						{inner, top, 0.0F, outer, climbTop, climbDepth}}));
		blockModels.modelOutput.accept(lit, wireModel(texture, new float[0][]));

		for (var block : List.of(RGFBlocks.FUSE, RGFBlocks.FAST_FUSE, RGFBlocks.STRONG_FUSE)) {
			MultiPartGenerator parts = MultiPartGenerator.multiPart(block.get());
			parts.with(new ConditionBuilder().term(FuseWireBlock.LIT, false).build(),
					BlockModelGenerators.plainVariant(center));
			parts.with(new ConditionBuilder().term(FuseWireBlock.LIT, true).build(),
					BlockModelGenerators.plainVariant(lit));
			fuseWireArm(parts, FuseWireBlock.NORTH, Quadrant.R0, arm, climb);
			fuseWireArm(parts, FuseWireBlock.EAST, Quadrant.R90, arm, climb);
			fuseWireArm(parts, FuseWireBlock.SOUTH, Quadrant.R180, arm, climb);
			fuseWireArm(parts, FuseWireBlock.WEST, Quadrant.R270, arm, climb);
			blockModels.blockStateOutput.accept(parts);
		}
	}

	private void fuseWireArm(MultiPartGenerator parts, EnumProperty<RedstoneSide> side, Quadrant rotation,
	                         Identifier arm, Identifier climb) {
		MultiVariant sideModel = BlockModelGenerators.plainVariant(arm)
				.with(VariantMutator.Y_ROT.withValue(rotation));
		MultiVariant climbModel = BlockModelGenerators.plainVariant(climb)
				.with(VariantMutator.Y_ROT.withValue(rotation));
		parts.with(new ConditionBuilder().term(FuseWireBlock.LIT, false)
				.term(side, RedstoneSide.SIDE).build(), sideModel);
		parts.with(new ConditionBuilder().term(FuseWireBlock.LIT, false)
				.term(side, RedstoneSide.UP).build(), climbModel);
	}

	private void registerFlatItems(ItemModelGenerators itemModels) {
		for (DeferredItem<? extends Item> item : List.<DeferredItem<? extends Item>>of(
				RGFItems.FIRECRACKER,
				RGFItems.WATER_FIRECRACKER,
				RGFItems.MATCH_CRACKER,
				RGFItems.TWO_STAGE_FIRECRACKER,
				RGFItems.SNAP_CRACKER,
				RGFItems.FESTIVAL_FIREWORK,
				RGFItems.BIG_FIREWORK,
				RGFItems.IRON_BASIN,
				RGFItems.LIGHTER,
				RGFItems.FIRECRACKER_STRING,
				RGFItems.EXPLOSIVE_BAMBOO,
				RGFItems.FUSE,
				RGFItems.FAST_FUSE,
				RGFItems.STRONG_FUSE,
				RGFItems.FESTIVAL_GUIDE,
				RGFItems.LABA_PORRIDGE,
				RGFItems.KITCHEN_GOD_CANDY,
				RGFItems.LABA_GARLIC,
				RGFItems.RED_PAPER,
				RGFItems.WRITING_BRUSH,
				RGFItems.GUZHENG,
				RGFItems.SHEET_MUSIC,
				RGFItems.DUMPLING,
				RGFItems.CANDY,
				RGFItems.RED_DATE,
				RGFItems.TANGYUAN,
				RGFItems.YUANXIAO,
				RGFItems.RED_ENVELOPE,
				RGFItems.COPPER_COIN,
				RGFItems.GOLD_INGOT_SYCEE,
				RGFItems.LUCKY_MONEY,
				RGFItems.LION_DANCE_TOKEN,
				RGFItems.GRANDMAS_PICKLED_GREENS,
				RGFItems.BEIJING_SAUCE_PORK,
				RGFItems.PINE_NUT_CORN,
				RGFItems.GINGER_COLA,
				RGFItems.BRAISED_LIONS_HEAD,
				RGFItems.CANDIED_SWEET_POTATO,
				RGFItems.LANGFANG_PORK_GARLIC_SCAPES,
				RGFItems.BAODING_BRAISED_CHICKEN,
				RGFItems.CRISPY_PORK,
				RGFItems.JIANFU_PORK,
				RGFItems.ROAST_CHICKEN,
				RGFItems.BIG_RED_CRACKER,
				RGFItems.RED_LANTERN,
				RGFItems.PAPER_CUT,
				RGFItems.COUPLET_UPPER,
				RGFItems.COUPLET_LOWER,
				RGFItems.COUPLET_BANNER,
				RGFItems.FU,
				RGFItems.INVERTED_FU,
				RGFItems.QIN_QIONG_PRINT,
				RGFItems.YUCHI_GONG_PRINT,
				RGFItems.ZHONG_KUI_PRINT,
				RGFItems.CAISHEN_PRINT,
				RGFItems.WHOLE_FISH,
				RGFItems.POON_CHOI,
				RGFItems.RICE_CAKE,
				RGFItems.KITCHEN_GOD_ALTAR,
				RGFItems.CAISHEN_STATUE,
				RGFItems.GUZHENG_STAND,
				RGFItems.FESTIVAL_LANTERN)) {
			itemModels.generateFlatItem(item.get(), ModelTemplates.FLAT_ITEM);
		}
	}

	private void registerSparkler(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
		Item sparkler = RGFItems.SPARKLER.get();
		Identifier plain = ModelTemplates.FLAT_ITEM.create(sparkler,
				TextureMapping.layer0(sparkler), blockModels.modelOutput);
		Identifier lit = RingInGoodFortune.id("item/sparkler_lit");
		blockModels.modelOutput.accept(lit, flatItemModel(lit));

		itemModels.itemModelOutput.accept(sparkler, ItemModelUtils.rangeSelect(
				new SparklerLitProperty(),
				ItemModelUtils.plainModel(plain),
				ItemModelUtils.override(ItemModelUtils.plainModel(lit), 1.0F)));
	}

	private static void simpleBlock(BlockModelGenerators blockModels, Block block, Identifier model) {
		blockModels.blockStateOutput.accept(
				MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(model)));
	}

	private static Identifier blockModel(DeferredBlock<? extends Block> block) {
		return RingInGoodFortune.id("block/" + block.getId().getPath());
	}

	private static ModelInstance emptyModel() {
		return JsonObject::new;
	}

	private static ModelInstance particleOnlyModel(Identifier sprite) {
		return () -> {
			JsonObject model = new JsonObject();
			JsonObject textures = new JsonObject();
			textures.addProperty("particle", sprite.toString());
			model.add("textures", textures);
			return model;
		};
	}

	private static ModelInstance lanternModel(Identifier texture) {
		return () -> {
			JsonObject model = new JsonObject();
			model.addProperty("parent", "minecraft:block/template_lantern");
			JsonObject textures = new JsonObject();
			textures.addProperty("lantern", texture.toString());
			model.add("textures", textures);
			return model;
		};
	}

	private static ModelInstance flatItemModel(Identifier texture) {
		return () -> {
			JsonObject model = new JsonObject();
			model.addProperty("parent", "minecraft:item/generated");
			JsonObject textures = new JsonObject();
			textures.addProperty("layer0", texture.toString());
			model.add("textures", textures);
			return model;
		};
	}

	private static ModelInstance wireModel(Identifier texture, float[][] boxes) {
		return () -> {
			JsonObject model = new JsonObject();
			model.addProperty("ambientocclusion", false);
			JsonArray elements = new JsonArray();
			for (float[] box : boxes) {
				elements.add(wireElement(box));
			}
			model.add("elements", elements);
			JsonObject textures = new JsonObject();
			textures.addProperty("particle", texture.toString());
			textures.addProperty("wire", texture.toString());
			model.add("textures", textures);
			return model;
		};
	}

	private static JsonObject wireElement(float[] box) {
		JsonObject element = new JsonObject();
		JsonArray from = new JsonArray();
		from.add(box[0]);
		from.add(box[1]);
		from.add(box[2]);
		element.add("from", from);
		JsonArray to = new JsonArray();
		to.add(box[3]);
		to.add(box[4]);
		to.add(box[5]);
		element.add("to", to);
		JsonObject faces = new JsonObject();
		for (String direction : FACE_DIRECTIONS) {
			JsonObject face = new JsonObject();
			face.addProperty("texture", "#wire");
			face.addProperty("tintindex", 0);
			JsonArray uv = new JsonArray();
			uv.add(0);
			uv.add(0);
			uv.add(16);
			uv.add(16);
			face.add("uv", uv);
			faces.add(direction, face);
		}
		element.add("faces", faces);
		return element;
	}
}
