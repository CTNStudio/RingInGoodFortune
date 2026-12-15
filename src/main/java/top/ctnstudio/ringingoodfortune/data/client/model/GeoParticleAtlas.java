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
import top.ctnstudio.ringingoodfortune.registry.ModItems;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class GeoParticleAtlas implements DataProvider {
	static final List<DeferredBlock<? extends Block>> BLOCKS = List.of(
			ModBlocks.FIRECRACKER_NORMAL, ModBlocks.FIREWORK_TUBE_NORMAL, ModBlocks.FIRECRACKER_TWO_STAGE,
			ModBlocks.FIREWORK_TUBE_LARGE, ModBlocks.FIRECRACKER_MATCH, ModBlocks.FIRECRACKER_CHAIN);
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
		var held = sprite(ModGeoResources.textureSprite(ModItems.FIRECRACKER_LARGE.getId()).toString());
		JsonArray items = new JsonArray();
		items.add(held);
		return CompletableFuture.allOf(save(cache, atlas, sources), save(cache, atlas.resolveSibling("items.json"), items));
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
