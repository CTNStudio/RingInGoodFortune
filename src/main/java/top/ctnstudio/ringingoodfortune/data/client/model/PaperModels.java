package top.ctnstudio.ringingoodfortune.data.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.Direction;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class PaperModels implements DataProvider {
	private static final String BLOCK = RingInGoodFortune.MOD_ID + ":block/";
	private final Path assets;

	public PaperModels(PackOutput output) {
		assets = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK).resolve(RingInGoodFortune.MOD_ID);
	}

	@Override
	public String getName() {
		return "Festival paper faces";
	}

	@Override
	public CompletableFuture<?> run(CachedOutput cache) {
		List<CompletableFuture<?>> tasks = new ArrayList<>();
		for (String name : List.of("fu", "diamond_painting", "vertical_couplet", "couplet_banner")) {
			boolean strip = name.contains("couplet");
			JsonObject variants = new JsonObject();
			JsonObject special = new JsonObject();
			special.addProperty("model", BLOCK + name + "_special");
			variants.add("special=true", special);
			JsonObject invisible = new JsonObject();
			JsonObject particles = new JsonObject();
			particles.addProperty("particle", BLOCK + name + (strip ? "_1" : ""));
			invisible.add("textures", particles);
			tasks.add(DataProvider.saveStable(cache, invisible, assets.resolve("models/block/" + name + "_special.json")));
			for (int index = 0; index < (strip ? 3 : 4); index++) {
				String model = name + "_" + index;
				JsonObject paper = faceModel(BLOCK + (strip ? model : name), strip ? 0 : index * 90);
				tasks.add(DataProvider.saveStable(cache, paper, assets.resolve("models/block/" + model + ".json")));
				for (Direction face : Direction.values()) {
					if (strip && face.getAxis().isVertical()) continue;
					JsonObject variant = new JsonObject();
					variant.addProperty("model", BLOCK + model);
					switch (face) {
						case NORTH -> variant.addProperty("y", 180);
						case EAST -> variant.addProperty("y", 270);
						case WEST -> variant.addProperty("y", 90);
						case UP -> variant.addProperty("x", 90);
						case DOWN -> variant.addProperty("x", 270);
						case SOUTH -> {}
					}
					variants.add("special=false,facing=" + face.getSerializedName() + (strip ? ",part=" : ",turn=") + index, variant);
				}
			}
			JsonObject states = new JsonObject();
			states.add("variants", variants);
			tasks.add(DataProvider.saveStable(cache, states, assets.resolve("blockstates/" + name + ".json")));
		}
		return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
	}

	private static JsonObject faceModel(String texture, int turn) {
		JsonObject model = JsonParser.parseString("""
				{"render_type":"minecraft:cutout", "ambientocclusion":false,
				 "elements":[{"from":[0,0,0],"to":[16,16,0.05],"faces":{
				 "south":{"uv":[0,0,16,16],"texture":"#particle"}}}]}
				""").getAsJsonObject();
		JsonObject textures = new JsonObject();
		textures.addProperty("particle", texture);
		model.add("textures", textures);
		JsonArray elements = model.getAsJsonArray("elements");
		elements.get(0).getAsJsonObject().getAsJsonObject("faces").getAsJsonObject("south").addProperty("rotation", turn);
		return model;
	}
}
