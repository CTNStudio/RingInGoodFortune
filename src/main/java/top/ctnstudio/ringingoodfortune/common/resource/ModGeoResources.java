package top.ctnstudio.ringingoodfortune.common.resource;

import net.minecraft.resources.Identifier;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;

public final class ModGeoResources {
	private static final String MODEL_FOLDER = "geo/entity/";
	private static final String TEXTURE_FOLDER = "geo/entity/";


	public static Identifier model(String name) {
		return model(RingInGoodFortune.id(name));
	}

	public static Identifier model(Identifier name) {
		return name.withPath(MODEL_FOLDER + name.getPath());
	}

	public static Identifier texture(String name) {
		return texture(RingInGoodFortune.id(name));
	}

	public static Identifier texture(Identifier name) {
		return textureSprite(name).withPath(path -> "textures/" + path + ".png");
	}

	public static Identifier textureSprite(Identifier name) {
		return name.withPath(TEXTURE_FOLDER + name.getPath());
	}
}
