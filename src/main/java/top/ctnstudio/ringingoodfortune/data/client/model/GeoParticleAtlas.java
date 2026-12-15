package top.ctnstudio.ringingoodfortune.data.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import top.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import top.ctnstudio.ringingoodfortune.registry.RGFBlocks;
import top.ctnstudio.ringingoodfortune.registry.RGFItems;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class GeoParticleAtlas implements DataProvider {
	static final List<DeferredBlock<? extends Block>> BLOCKS = List.of(
			RGFBlocks.FIRECRACKER_NORMAL, RGFBlocks.FIREWORK_TUBE_NORMAL, RGFBlocks.FIRECRACKER_TWO_STAGE,
			RGFBlocks.FIREWORK_TUBE_LARGE, RGFBlocks.FIRECRACKER_MATCH, RGFBlocks.FIRECRACKER_CHAIN);
	private final Path atlas;

	public GeoParticleAtlas(PackOutput output) {
		atlas = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK).resolve("minecraft/atlases/blocks.json");
	}

	@Override
	public CompletableFuture<?> run(CachedOutput cache) {
		JsonArray sources = new JsonArray();
		for (var block : BLOCKS) {
			sources.add(sprite(ModGeoResources.textureSprite(block.getId()).toString()));
		}
		var held = sprite(ModGeoResources.textureSprite(RGFItems.FIRECRACKER_LARGE.getId()).toString());
		sources.add(held);
		return save(cache, atlas, sources);
	}

	private static JsonObject sprite(String texture) {
		JsonObject sprite = new JsonObject();
		sprite.addProperty("type", "minecraft:single");
		sprite.addProperty("resource", texture);
		return sprite;
	}

	private static CompletableFuture<?> save(CachedOutput cache, Path path, JsonArray sources) {
		JsonObject definition = new JsonObject();
		definition.add("sources", sources);
		return DataProvider.saveStable(cache, definition, path);
	}

	@Override
	public String getName() {
		return "Festival model sprites";
	}
}
