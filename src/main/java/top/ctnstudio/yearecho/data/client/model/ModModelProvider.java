package top.ctnstudio.yearecho.data.client.model;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import top.ctnstudio.yearecho.common.block.firecracker.BigRedCrackerBlock;
import top.ctnstudio.yearecho.common.block.festival.FeastBlock;
import top.ctnstudio.yearecho.common.block.festival.GuzhengStandBlock;
import top.ctnstudio.yearecho.common.decoration.FestivalFixture;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import top.ctnstudio.yearecho.common.decoration.PaperBlock;
import top.ctnstudio.yearecho.common.decoration.WindowCutout;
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
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.properties.select.DisplayContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.neoforged.neoforge.registries.DeferredBlock;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.block.firecracker.FuseWireBlock;
import top.ctnstudio.yearecho.common.resource.ModGeoResources;
import top.ctnstudio.yearecho.registry.ModBlocks;
import top.ctnstudio.yearecho.registry.ModDataComponents;
import top.ctnstudio.yearecho.registry.ModItems;

import java.util.List;

public final class ModModelProvider extends ModelProvider {
	private static final Identifier PLACEHOLDER = YearEcho.identifier("block/unfinished");
	private static final String[] FACE_DIRECTIONS = {"down", "up", "north", "south", "east", "west"};

	public ModModelProvider(PackOutput output) {
		super(output, YearEcho.MOD_ID);
	}

	@Override
	protected Stream<? extends Holder<Block>> getKnownBlocks() {
		return super.getKnownBlocks().filter(holder -> !(holder.value() instanceof PaperBlock)
				&& !(holder.value() instanceof WindowCutout));
	}

	@Override
	protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
		for (var block : List.of(ModBlocks.FIREWORK_RACK, ModBlocks.FIREWORK_WORKBENCH)) {
			simpleBlock(blockModels, block.get(), blockModel(block));
		}
		registerGeoPropBlocks(blockModels);
		registerFestivalBlocks(blockModels);
		registerFuseWireBlocks(blockModels);
		registerFlatItems(blockModels, itemModels);
		registerSparkler(blockModels, itemModels);
	}

	private void registerGeoPropBlocks(BlockModelGenerators blockModels) {
		for (var block : GeoParticleAtlas.BLOCKS) {
			Identifier model = blockModel(block);
			blockModels.modelOutput.accept(model, particleOnlyModel(ModGeoResources.textureSprite(block.getId())));
			simpleBlock(blockModels, block.get(), model);
		}
	}

	private static Identifier festival(String name) {
		return YearEcho.identifier("block/festival/" + name);
	}

	private void registerFestivalBlocks(BlockModelGenerators blockModels) {
		for (var dish : List.of(ModBlocks.WHOLE_FISH, ModBlocks.POON_CHOI, ModBlocks.RICE_CAKE)) {
			MultiPartGenerator servings = MultiPartGenerator.multiPart(dish.get());
			for (int n = 1; n <= 4; n++) {
				servings.with(new ConditionBuilder().term(FeastBlock.SERVINGS, n).build(),
						BlockModelGenerators.plainVariant(festival(dish.getId().getPath() + "_" + n)));
			}
			blockModels.blockStateOutput.accept(servings);
		}
		MultiPartGenerator red = MultiPartGenerator.multiPart(ModBlocks.FIRECRACKER_BIG_RED.get());
		for (int n = 1; n <= 4; n++) {
			for (boolean hanging : List.of(false, true)) {
				String kind = hanging ? "hanging" : "floor";
				red.with(new ConditionBuilder().term(BigRedCrackerBlock.HANGING, hanging)
						.term(BigRedCrackerBlock.SEGMENTS, n).build(),
						BlockModelGenerators.plainVariant(festival("firecracker_big_red_" + kind + "_" + n)));
			}
		}
		blockModels.blockStateOutput.accept(red);
		simpleBlock(blockModels, ModBlocks.KITCHEN_GOD_ALTAR.get(), festival("kitchen_god_altar"));
		simpleBlock(blockModels, ModBlocks.TRASH_BIN.get(), YearEcho.identifier("block/trash_bin"));
		MultiPartGenerator pan = MultiPartGenerator.multiPart(ModBlocks.DUSTPAN.get());
		MultiPartGenerator statue = MultiPartGenerator.multiPart(ModBlocks.CAISHEN_STATUE.get());
		MultiPartGenerator stand = MultiPartGenerator.multiPart(ModBlocks.GUZHENG_STAND.get());
		for (Direction facing : Direction.Plane.HORIZONTAL) {
			Quadrant rotation = switch (facing) {
				case EAST -> Quadrant.R90;
				case SOUTH -> Quadrant.R180;
				case WEST -> Quadrant.R270;
				default -> Quadrant.R0;
			};
			pan.with(new ConditionBuilder().term(BlockStateProperties.HORIZONTAL_FACING, facing).build(),
					BlockModelGenerators.plainVariant(YearEcho.identifier("block/dustpan")).with(VariantMutator.Y_ROT.withValue(rotation)));
			statue.with(new ConditionBuilder().term(BlockStateProperties.HORIZONTAL_FACING, facing).build(),
					BlockModelGenerators.plainVariant(festival("caishen_statue")).with(VariantMutator.Y_ROT.withValue(rotation)));
			for (boolean installed : List.of(false, true)) {
				String model = installed ? "guzheng_playing" : "guzheng_stand";
				stand.with(new ConditionBuilder().term(BlockStateProperties.HORIZONTAL_FACING, facing)
						.term(GuzhengStandBlock.HAS_GUZHENG, installed).build(),
						BlockModelGenerators.plainVariant(festival(model)).with(VariantMutator.Y_ROT.withValue(rotation)));
			}
		}
		blockModels.blockStateOutput.accept(pan);
		blockModels.blockStateOutput.accept(statue);
		blockModels.blockStateOutput.accept(stand);
		for (var block : List.of(
				ModBlocks.RED_LANTERN,
				ModBlocks.MEDIUM_RED_LANTERN, ModBlocks.LARGE_RED_LANTERN,
				ModBlocks.MEDIUM_FESTIVAL_LANTERN, ModBlocks.LARGE_FESTIVAL_LANTERN,
				ModBlocks.FESTIVAL_LANTERN, ModBlocks.INCENSE_BURNER, ModBlocks.INCENSE)) {
			Identifier model = blockModel(block);
			if (block.get() instanceof FestivalFixture) {
				Identifier particle = switch (block.getId().getPath()) {
					case "red_lantern", "medium_red_lantern", "large_red_lantern" -> YearEcho.identifier("block/lantern_round");
					case "medium_festival_lantern", "large_festival_lantern" -> YearEcho.identifier("block/festival_lantern");
					default -> model;
				};
				blockModels.modelOutput.accept(model, particleOnlyModel(particle));
			} else {
				blockModels.modelOutput.accept(model, texturedModel("minecraft:block/cube_all", "all", model));
			}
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

		Identifier texture = YearEcho.identifier("block/fuse_wire");
		Identifier center = YearEcho.identifier("block/fuse_wire_center");
		Identifier arm = YearEcho.identifier("block/fuse_wire_arm");
		Identifier climb = YearEcho.identifier("block/fuse_wire_climb");
		Identifier lit = YearEcho.identifier("block/fuse_wire_lit");

		blockModels.modelOutput.accept(center,
				wireModel(texture, new float[][]{{inner, base, inner, outer, top, outer}}));
		blockModels.modelOutput.accept(arm,
				wireModel(texture, new float[][]{{inner, base, 0.0F, outer, top, inner}}));
		blockModels.modelOutput.accept(climb,
				wireModel(texture, new float[][]{
						{inner, base, 0.0F, outer, top, inner},
						{inner, top, 0.0F, outer, climbTop, climbDepth}}));
		blockModels.modelOutput.accept(lit, wireModel(texture, new float[0][]));

		for (var block : List.of(ModBlocks.GREEN_FUSE, ModBlocks.YELLOW_FUSE, ModBlocks.RED_FUSE, ModBlocks.WHITE_FUSE)) {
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
			if (item == ModItems.FIREWORK_SPARKLER) {
				continue;
			}
			Identifier model = YearEcho.identifier("item/" + item.getId().getPath());
			if (item == ModItems.DUSTPAN || item == ModItems.TRASH_BIN || item == ModItems.GRAIN_SHOVEL) {
				String folder = item == ModItems.GRAIN_SHOVEL ? "festival/" : "block/";
				blockModels.modelOutput.accept(model, parentModel(YearEcho.identifier(folder + item.getId().getPath())));
				itemModels.itemModelOutput.accept(item.get(), ItemModelUtils.plainModel(model));
				continue;
			}
			if (item == ModItems.WHOLE_FISH) {
				blockModels.modelOutput.accept(model, parentModel(festival(item.getId().getPath() + "_4")));
				itemModels.itemModelOutput.accept(item.get(), ItemModelUtils.plainModel(model));
				continue;
			}

			if (item == ModItems.MEDIUM_RED_LANTERN || item == ModItems.LARGE_RED_LANTERN
					|| item == ModItems.MEDIUM_FESTIVAL_LANTERN || item == ModItems.LARGE_FESTIVAL_LANTERN) {
				blockModels.modelOutput.accept(model, fixtureItem(item.getId().getPath().replaceFirst("^(medium|large)_", "")));
				itemModels.itemModelOutput.accept(item.get(), ItemModelUtils.plainModel(model));
				continue;
			}
			if (item == ModItems.BROOM || item == ModItems.FIRECRACKER_LARGE || item == ModItems.RED_LANTERN || item == ModItems.FESTIVAL_LANTERN
					|| item == ModItems.INCENSE_BURNER || item == ModItems.INCENSE) {
				blockModels.modelOutput.accept(model, fixtureItem(item.getId().getPath()));
				itemModels.itemModelOutput.accept(item.get(), item == ModItems.BROOM || item == ModItems.FIRECRACKER_LARGE || item == ModItems.INCENSE
						? heldModel(model) : ItemModelUtils.plainModel(model));
				continue;
			}
			if (item == ModItems.RED_ENVELOPE) {
				Identifier sealed = YearEcho.identifier("item/red_envelope_sealed");
				blockModels.modelOutput.accept(sealed, texturedModel("minecraft:item/generated", "layer0", sealed));
				blockModels.modelOutput.accept(model, texturedModel("minecraft:item/generated", "layer0",
						YearEcho.identifier("item/red_envelope_open")));
				itemModels.itemModelOutput.accept(item.get(), ItemModelUtils.conditional(
						ItemModelUtils.hasComponent(DataComponents.CONTAINER),
						ItemModelUtils.plainModel(sealed), ItemModelUtils.plainModel(model)));
				continue;
			}
			Identifier icon = model.withPath("item/" + ModGeoResources.path(item.getId().getPath()));
			String texture = "/assets/" + model.getNamespace() + "/textures/" + icon.getPath() + ".png";
			Identifier sprite = ModModelProvider.class.getResource(texture) == null ? PLACEHOLDER : icon;
			String parent = item == ModItems.WRITING_BRUSH
					? YearEcho.identifier("festival/brush_handheld").toString() : "minecraft:item/generated";
			blockModels.modelOutput.accept(model, texturedModel(parent, "layer0", sprite));
			itemModels.itemModelOutput.accept(item.get(), ItemModelUtils.plainModel(model));
		}
	}

	private void registerSparkler(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
		Item sparkler = ModItems.FIREWORK_SPARKLER.get();
		Identifier plain = YearEcho.identifier("item/firework_sparkler");
		Identifier lit = YearEcho.identifier("item/firework_sparkler_lit");
		blockModels.modelOutput.accept(plain, fixtureItem("firework_sparkler"));
		blockModels.modelOutput.accept(lit, fixtureItem("firework_sparkler_lit"));
		itemModels.itemModelOutput.accept(sparkler, ItemModelUtils.conditional(
				ItemModelUtils.hasComponent(ModDataComponents.FUSE.get()),
				heldModel(lit), heldModel(plain)));
	}

	private static ItemModel.Unbaked heldModel(Identifier model) {
		Identifier icon = model.withPath(path -> "festival/gui/" + ModGeoResources.path(path.substring(5)));
		return ItemModelUtils.select(new DisplayContext(), ItemModelUtils.plainModel(model),
				ItemModelUtils.when(ItemDisplayContext.GUI, ItemModelUtils.plainModel(icon)));
	}

	private static ModelInstance fixtureItem(String name) {
		return parentModel(YearEcho.identifier("festival/" + ModGeoResources.path(name)));
	}

	private static ModelInstance parentModel(Identifier parent) {
		return () -> {
			JsonObject model = new JsonObject();
			model.addProperty("parent", parent.toString());
			return model;
		};
	}

	private static void simpleBlock(BlockModelGenerators blockModels, Block block, Identifier model) {
		blockModels.blockStateOutput.accept(
				MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(model)));
	}

	private static Identifier blockModel(DeferredBlock<? extends Block> block) {
		return YearEcho.identifier("block/" + block.getId().getPath());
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
