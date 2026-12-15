package top.ctnstudio.ringingoodfortune.common.resource;

import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import net.minecraft.resources.Identifier;

public final class ModGeoResources {
	private static final String MODEL_FOLDER = "entity/";
	private static final String TEXTURE_FOLDER = "geo/entity/";

	public static Identifier model(String name) {
		return model(RingInGoodFortune.identifier(name));
	}

	public static Identifier model(Identifier name) {
		return name.withPath(MODEL_FOLDER + path(name.getPath().equals("firecracker_match") ? "firecracker_normal" : name.getPath()));
	}

	public static Identifier texture(String name) {
		return texture(RingInGoodFortune.identifier(name));
	}

	public static Identifier texture(Identifier name) {
		return textureSprite(name).withPath(path -> "textures/" + path + ".png");
	}

	public static Identifier textureSprite(Identifier name) {
		return name.withPath(TEXTURE_FOLDER + path(name.getPath()));
	}

	public static String path(String id) {
		return switch (id) {
			case "firecracker_normal" -> "firecracker/normal";
			case "firecracker_large" -> "firecracker/large";
			case "firecracker_match" -> "firecracker/match";
			case "firecracker_snap" -> "firecracker/snap";
			case "firecracker_chain" -> "firecracker/chain";
			case "firecracker_two_stage" -> "firecracker/two_stage";
			case "firecracker_big_red" -> "firecracker/big_red";
			case "firework_tube_normal" -> "firework/tube/normal";
			case "firework_tube_large" -> "firework/tube/large";
			case "firework_tube_long" -> "firework/tube/long";
			case "firework_sparkler" -> "firework/sparkler";
			case "firework_rocket" -> "firework/rocket";
			case "firework_sparkler_lit" -> "firework/sparkler_lit";
			default -> id;
		};
	}
}
