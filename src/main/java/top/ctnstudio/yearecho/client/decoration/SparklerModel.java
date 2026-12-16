package top.ctnstudio.yearecho.client.decoration;

import top.ctnstudio.yearecho.common.resource.ModGeoResources;
import com.google.gson.JsonObject;
import org.joml.Vector3f;
import top.ctnstudio.yearecho.common.decoration.IncenseItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;

import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemStack;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.item.firecracker.SparklerItem;

public final class SparklerModel {
	static FixtureMesh shoulderTube;
	private static Vector3f tubeMouth;
	private static SparklerModel incense;
	private static SparklerModel unlit;
	private static SparklerModel burning;

	private final FixtureMesh grip;
	private final FixtureMesh coating;
	private final FixtureMesh ember;
	private final Vector3f pivot;
	private final Vector3f spark;

	public static void reload(ResourceManager resources) {
		shoulderTube = new FixtureMesh(ModGeoResources.texture("firework_tube_long"));
		var tube = FixtureMesh.geometry(resources, YearEcho.identifier("geckolib/models/entity/firework/tube/long.json"));
		shoulderTube.bake(tube, "tube", 0);
		tubeMouth = FixtureMesh.locator(tube, "launch_points", "launch_01");
		var rod = FixtureMesh.geometry(resources, "held_sparkler");
		unlit = new SparklerModel(rod, "firework_sparkler");
		burning = new SparklerModel(rod, "firework_sparkler_lit");
		incense = new SparklerModel(FixtureMesh.geometry(resources, "held_incense"), "incense");
	}

	static Vector3f tubeMouth(PoseStack poses) {
		return poses.last().pose().transformPosition(new Vector3f(tubeMouth));
	}

	SparklerModel(JsonObject geometry, String name) {
		boolean stick = name.equals("incense");
		var texture = YearEcho.identifier("textures/" + (stick ? "block/" : "item/") + ModGeoResources.path(name) + ".png");
		grip = new FixtureMesh(texture);
		grip.bake(geometry, stick ? "stick" : "grip", 0);
		coating = stick ? null : new FixtureMesh(texture);
		if (coating != null) coating.bake(geometry, "coating", 0);
		ember = name.equals("firework_sparkler_lit") ? new FixtureMesh(texture) : null;
		if (ember != null) ember.bake(geometry, "ember", 0);
		String group = stick ? "stick" : "coating";
		pivot = FixtureMesh.pivot(geometry, group);
		spark = FixtureMesh.locator(geometry, group, "spark");
	}

	void shorten(PoseStack poses, int remaining) {
		poses.translate(pivot.x, pivot.y, pivot.z);
		poses.scale(1, (float) remaining / SparklerItem.BURN_DURATION, 1);
		poses.translate(-pivot.x, -pivot.y, -pivot.z);
	}

	Vector3f locate(PoseStack poses) {
		return poses.last().pose().transformPosition(new Vector3f(spark));
	}

	static Vector3f render(ItemStack stack, long now, PoseStack poses, SubmitNodeCollector buffers, int light) {
		if (stack.getItem() instanceof IncenseItem) {
			incense.grip.draw(poses, buffers, light);
			return incense.locate(poses);
		}
		var model = SparklerItem.isLit(stack) ? burning : unlit;
		int remaining = SparklerItem.remaining(stack, now);
		model.grip.draw(poses, buffers, light);
		poses.pushPose();
		model.shorten(poses, remaining);
		if (remaining > 0) model.coating.draw(poses, buffers, light);
		Vector3f tip = model.locate(poses);
		poses.popPose();
		if (model.ember != null) {
			poses.pushPose();
			poses.last().pose().setTranslation(tip);
			poses.translate(-model.spark.x, -model.spark.y, -model.spark.z);
			model.ember.draw(poses, buffers, 0xF000F0);
			poses.popPose();
		}
		return tip;
	}
}
