package top.ctnstudio.ringingoodfortune.data.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import top.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import top.ctnstudio.ringingoodfortune.registry.ModBlocks;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class GeoParticleAtlas implements DataProvider {
	static final List<DeferredBlock<? extends Block>> BLOCKS = List.of(
			ModBlocks.FIRECRACKER, ModBlocks.FESTIVAL_FIREWORK, ModBlocks.TWO_STAGE_FIRECRACKER,
			ModBlocks.BIG_FIREWORK, ModBlocks.MATCH_CRACKER, ModBlocks.FIRECRACKER_STRING, ModBlocks.EXPLOSIVE_BAMBOO);
	private final Path atlas;

	public GeoParticleAtlas(PackOutput output) {
		atlas = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK).resolve("minecraft/atlases/blocks.json");
	}

	@Override
	public CompletableFuture<?> run(CachedOutput cache) {
		JsonArray sources = new JsonArray();
		for (var block : BLOCKS) {
			JsonObject sprite = new JsonObject();
			sprite.addProperty("type", "minecraft:single");
			sprite.addProperty("resource", ModGeoResources.textureSprite(block.getId()).toString());
			sources.add(sprite);
		}
		JsonObject definition = new JsonObject();
		definition.add("sources", sources);
		return DataProvider.saveStable(cache, definition, atlas);
	}

	@Override
	public String getName() {
		return "Festival block particle sprites";
	}
}
