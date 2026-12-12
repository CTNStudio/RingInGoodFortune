package top.ctnstudio.ringingoodfortune.client.decoration;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;

import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemStack;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;

public final class SparklerModel {
	private static final float BASE = (6.0F - 8) / 16;
	private static final float LENGTH = 9.0F / 16;
	private static SparklerModel unlit;
	private static SparklerModel burning;

	private final FixtureMesh grip;
	private final FixtureMesh coating;
	private final FixtureMesh ember;

	public static void reload(ResourceManager resources) {
		unlit = new SparklerModel(resources, "sparkler");
		burning = new SparklerModel(resources, "sparkler_lit");
	}

	private SparklerModel(ResourceManager resources, String name) {
		var texture = RingInGoodFortune.identifier("textures/item/" + name + ".png");
		var location = RingInGoodFortune.identifier("models/festival/" + name + ".json");
		var parts = FixtureMesh.readModel(resources, location).getAsJsonArray("elements");
		grip = FixtureMesh.itemPart(texture, parts.get(0).getAsJsonObject());
		coating = FixtureMesh.itemPart(texture, parts.get(1).getAsJsonObject());
		ember = parts.size() > 2 ? FixtureMesh.itemPart(texture, parts.get(2).getAsJsonObject()) : null;
	}

	static float tip(int remaining) {
		return BASE + LENGTH * remaining / SparklerItem.BURN_DURATION;
	}

	static void shorten(PoseStack poses, int remaining) {
		poses.translate(0, BASE, 0);
		poses.scale(1, (float) remaining / SparklerItem.BURN_DURATION, 1);
		poses.translate(0, -BASE, 0);
	}

	static float render(ItemStack stack, long now, PoseStack poses, SubmitNodeCollector buffers, int light) {
		var model = SparklerItem.isLit(stack) ? burning : unlit;
		int remaining = SparklerItem.remaining(stack, now);
		float tip = tip(remaining);
		model.grip.draw(poses, buffers, light);
		if (remaining > 0) {
			poses.pushPose();
			shorten(poses, remaining);
			model.coating.draw(poses, buffers, light);
			poses.popPose();
		}
		if (model.ember != null) {
			poses.pushPose();
			poses.translate(0, tip - (BASE + LENGTH), 0);
			model.ember.draw(poses, buffers, 0xF000F0);
			poses.popPose();
		}
		return tip;
	}
}
