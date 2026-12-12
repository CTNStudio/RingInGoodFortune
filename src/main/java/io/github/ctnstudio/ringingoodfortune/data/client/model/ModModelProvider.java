package io.github.ctnstudio.ringingoodfortune.data.client.model;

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
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;
import io.github.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;

import java.util.List;

public final class ModModelProvider extends ModelProvider {
	private static final Identifier PLACEHOLDER = RingInGoodFortune.identifier("block/unfinished");
	private static final String[] FACE_DIRECTIONS = {"down", "up", "north", "south", "east", "west"};

	public ModModelProvider(PackOutput output) {
		super(output, RingInGoodFortune.MOD_ID);
	}

	@Override
	protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
		registerGeoPropBlocks(blockModels);
		registerPlannedBlocks(blockModels);
		registerFuseWireBlocks(blockModels);
		registerFlatItems(blockModels, itemModels);
		registerSparkler(blockModels, itemModels);
	}

	private void registerGeoPropBlocks(BlockModelGenerators blockModels) {
		for (var block : List.of(
				ModBlocks.FIRECRACKER,
				ModBlocks.WATER_FIRECRACKER,
				ModBlocks.FESTIVAL_FIREWORK,
				ModBlocks.TWO_STAGE_FIRECRACKER,
				ModBlocks.BIG_FIREWORK,
				ModBlocks.MATCH_CRACKER,
				ModBlocks.LIGHTER,
				ModBlocks.FIRECRACKER_STRING,
				ModBlocks.EXPLOSIVE_BAMBOO)) {
			Identifier model = blockModel(block);
			blockModels.modelOutput.accept(model, particleOnlyModel(ModGeoResources.textureSprite(block.getId())));
			simpleBlock(blockModels, block.get(), model);
		}
	}

	private void registerPlannedBlocks(BlockModelGenerators blockModels) {
		for (var block : List.of(
				ModBlocks.BIG_RED_CRACKER,
				ModBlocks.RED_LANTERN,
				ModBlocks.PAPER_CUT,
				ModBlocks.COUPLET_UPPER,
				ModBlocks.COUPLET_LOWER,
				ModBlocks.COUPLET_BANNER,
				ModBlocks.FU,
				ModBlocks.INVERTED_FU,
				ModBlocks.QIN_QIONG_PRINT,
				ModBlocks.YUCHI_GONG_PRINT,
				ModBlocks.ZHONG_KUI_PRINT,
				ModBlocks.CAISHEN_PRINT,
				ModBlocks.WHOLE_FISH,
				ModBlocks.POON_CHOI,
				ModBlocks.RICE_CAKE,
				ModBlocks.KITCHEN_GOD_ALTAR,
				ModBlocks.CAISHEN_STATUE,
				ModBlocks.GUZHENG_STAND,
				ModBlocks.FESTIVAL_LANTERN)) {
			Identifier model = blockModel(block);
			blockModels.modelOutput.accept(model,
					block == ModBlocks.RED_LANTERN ? texturedModel("minecraft:block/template_lantern", "lantern", model)
							: texturedModel("minecraft:block/cube_all", "all", PLACEHOLDER));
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

		Identifier texture = RingInGoodFortune.identifier("block/fuse_wire");
		Identifier center = RingInGoodFortune.identifier("block/fuse_wire_center");
		Identifier arm = RingInGoodFortune.identifier("block/fuse_wire_arm");
		Identifier climb = RingInGoodFortune.identifier("block/fuse_wire_climb");
		Identifier lit = RingInGoodFortune.identifier("block/fuse_wire_lit");

		blockModels.modelOutput.accept(center,
				wireModel(texture, new float[][]{{inner, base, inner, outer, top, outer}}));
		blockModels.modelOutput.accept(arm,
				wireModel(texture, new float[][]{{inner, base, 0.0F, outer, top, inner}}));
		blockModels.modelOutput.accept(climb,
				wireModel(texture, new float[][]{
						{inner, base, 0.0F, outer, top, inner},
						{inner, top, 0.0F, outer, climbTop, climbDepth}}));
		blockModels.modelOutput.accept(lit, wireModel(texture, new float[0][]));

		for (var block : List.of(ModBlocks.FUSE, ModBlocks.FAST_FUSE, ModBlocks.STRONG_FUSE)) {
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

	private void registerFlatItems(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
		for (var item : ModItems.ITEMS.getEntries()) {
			if (item == ModItems.SPARKLER) {
				continue;
			}
			Identifier model = RingInGoodFortune.identifier("item/" + item.getId().getPath());
			String texture = "/assets/" + model.getNamespace() + "/textures/" + model.getPath() + ".png";
			Identifier sprite = ModModelProvider.class.getResource(texture) == null ? PLACEHOLDER : model;
			blockModels.modelOutput.accept(model, texturedModel("minecraft:item/generated", "layer0", sprite));
			itemModels.itemModelOutput.accept(item.get(), ItemModelUtils.plainModel(model));
		}
	}

	private void registerSparkler(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
		Item sparkler = ModItems.SPARKLER.get();
		Identifier plain = ModelTemplates.FLAT_ITEM.create(sparkler,
				TextureMapping.layer0(sparkler), blockModels.modelOutput);
		Identifier lit = RingInGoodFortune.identifier("item/sparkler_lit");
		blockModels.modelOutput.accept(lit, texturedModel("minecraft:item/generated", "layer0", lit));

		itemModels.itemModelOutput.accept(sparkler, ItemModelUtils.conditional(
				ItemModelUtils.hasComponent(ModDataComponents.FUSE.get()),
				ItemModelUtils.plainModel(lit), ItemModelUtils.plainModel(plain)));
	}

	private static void simpleBlock(BlockModelGenerators blockModels, Block block, Identifier model) {
		blockModels.blockStateOutput.accept(
				MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(model)));
	}

	private static Identifier blockModel(DeferredBlock<? extends Block> block) {
		return RingInGoodFortune.identifier("block/" + block.getId().getPath());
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

	private static ModelInstance texturedModel(String parent, String layer, Identifier texture) {
		return () -> {
			JsonObject model = new JsonObject();
			model.addProperty("parent", parent);
			JsonObject textures = new JsonObject();
			textures.addProperty(layer, texture.toString());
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
