package top.ctnstudio.ringingoodfortune.common.resource;

import net.minecraft.resources.ResourceLocation;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;

public final class ModGeoResources {
	private static final String MODEL_FOLDER = "geo/entity/";
	private static final String TEXTURE_FOLDER = "geo/entity/";


	public static ResourceLocation model(String name) {
		return model(RingInGoodFortune.identifier(name));
	}

	public static ResourceLocation model(ResourceLocation name) {
		return name.withPath(MODEL_FOLDER + name.getPath() + ".geo.json");
	}

	public static ResourceLocation texture(String name) {
		return texture(RingInGoodFortune.identifier(name));
	}

	public static ResourceLocation texture(ResourceLocation name) {
		return textureSprite(name).withPath(path -> "textures/" + path + ".png");
	}

	public static ResourceLocation textureSprite(ResourceLocation name) {
		return name.withPath(TEXTURE_FOLDER + name.getPath());
	}
}
