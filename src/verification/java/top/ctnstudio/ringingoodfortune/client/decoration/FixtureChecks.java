package top.ctnstudio.ringingoodfortune.client.decoration;

import javax.imageio.ImageIO;
import net.minecraft.client.CameraType;
import top.ctnstudio.ringingoodfortune.client.render.hud.BasinOverlay;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Vector3f;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class FixtureChecks {
	private static final String ROOT = "/assets/" + RingInGoodFortune.MOD_ID + "/";

	public static void run() throws IOException {
		checkHeadwear();
		checkSparkler();
		for (var camera : CameraType.values()) {
			boolean first = camera == CameraType.FIRST_PERSON;
			if (!HeldEffects.matchesView(camera, true, first) || HeldEffects.matchesView(camera, true, !first)
					|| HeldEffects.matchesView(camera, false, true) || !HeldEffects.matchesView(camera, false, false)) {
				throw new AssertionError("Hand particle pass mismatch: " + camera);
			}
		}
		for (String block : List.of("fu", "diamond_painting")) {
			var variants = read("blockstates/" + block).getAsJsonObject("variants");
			for (int turn = 0; turn < 4; turn++) {
				var up = variants.getAsJsonObject("special=false,facing=up,turn=" + turn);
				var down = variants.getAsJsonObject("special=false,facing=down,turn=" + turn);
				if (up.get("x").getAsInt() != 90 || down.get("x").getAsInt() != 270) {
					throw new AssertionError("Inverted horizontal face: " + block);
				}
			}
		}
		for (String name : List.of("red_lantern", "festival_lantern", "incense_burner")) {
			var geometry = read("fixtures/" + name + ".geo").getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
			for (var element : geometry.getAsJsonArray("bones")) {
				var bone = element.getAsJsonObject();
				if (!bone.has("cubes")) continue;
				String group = bone.get("name").getAsString();
				String texture = group.matches("xiang[012]?") ? "incense" : name.equals("red_lantern") ? "lantern_round" : name;
				if (FixtureChecks.class.getResource(ROOT + "textures/block/" + texture + ".png") == null) {
					throw new AssertionError("Missing fixture texture: " + texture);
				}
				new FixtureMesh(texture).bake(geometry, group, 0);
			}
		}
		if (read("geckolib/models/entity/match_cracker").getAsJsonArray("minecraft:geometry").isEmpty()) {
			throw new AssertionError("Empty match cracker preview model");
		}
		checkBrush();
		var flat = read("models/festival/gui/flat");
		var planes = flat.getAsJsonArray("elements");
		if (!flat.get("gui_light").getAsString().equals("front") || planes.size() != 1) {
			throw new AssertionError("Expected one front-lit GUI plane");
		}
		var plane = planes.get(0).getAsJsonObject();
		if (!plane.getAsJsonArray("from").get(2).equals(plane.getAsJsonArray("to").get(2))
				|| !plane.getAsJsonObject("faces").getAsJsonObject("south").get("texture").getAsString().equals("#layer0")) {
			throw new AssertionError("GUI plane must use the item sprite");
		}
		for (String name : List.of("incense", "big_firecrackers", "sparkler", "sparkler_lit")) {
			String model = RingInGoodFortune.MOD_ID + ":festival/gui/" + name;
			var selection = read("items/" + (name.startsWith("sparkler") ? "sparkler" : name)).getAsJsonObject("model");
			if (name.startsWith("sparkler")) selection = selection.getAsJsonObject(name.endsWith("_lit") ? "on_true" : "on_false");
			var gui = selection.getAsJsonArray("cases").get(0).getAsJsonObject();
			if (!gui.get("when").getAsString().equals("gui") || !selection.has("fallback")
					|| !gui.getAsJsonObject("model").get("model").getAsString().equals(model)) {
				throw new AssertionError("Missing GUI transform: " + name);
			}
			var icon = read("models/festival/gui/" + name);
			if (!icon.get("parent").getAsString().equals(RingInGoodFortune.MOD_ID + ":festival/gui/flat")
					|| !icon.getAsJsonObject("textures").get("layer0").getAsString().equals(RingInGoodFortune.MOD_ID + ":item/" + name)) {
				throw new AssertionError("Expected an independent GUI sprite: " + name);
			}
			try (var input = FixtureChecks.class.getResourceAsStream(ROOT + "textures/item/" + name + ".png")) {
				if (input == null) throw new AssertionError("Missing item texture: " + name);
				var image = ImageIO.read(input);
				if (image == null || image.getWidth() != 16 || image.getHeight() != 16 || !image.getColorModel().hasAlpha()) {
					throw new AssertionError("Expected 16x16 transparent icon: " + name);
				}
			}
		}
		if (FixtureChecks.class.getResource(ROOT + "blockstates/lighter.json") != null) {
			throw new AssertionError("Removed lighter block still present");
		}
	}

	private static void checkBrush() throws IOException {
		var item = read("models/item/writing_brush");
		var tool = read("models/festival/brush_handheld");
		var display = tool.getAsJsonObject("display");
		if (!item.get("parent").getAsString().equals(RingInGoodFortune.MOD_ID + ":festival/brush_handheld")
				|| !tool.get("parent").getAsString().equals("minecraft:item/handheld") || display.has("gui")) {
			throw new AssertionError("Brush must use tool transforms only in hand");
		}
		for (String hand : List.of("righthand", "lefthand")) {
			int sign = hand.equals("righthand") ? 1 : -1;
			if (display.getAsJsonObject("firstperson_" + hand).getAsJsonArray("rotation").get(2).getAsInt() != sign * 115
					|| display.getAsJsonObject("thirdperson_" + hand).getAsJsonArray("rotation").get(2).getAsInt() != sign * 145) {
				throw new AssertionError("Incorrect quarter turn for brush: " + hand);
			}
		}
	}

	private static void checkSparkler() throws IOException {
		for (String name : List.of("sparkler", "sparkler_lit")) {
			var parts = read("models/festival/" + name).getAsJsonArray("elements");
			if (parts.size() != (name.equals("sparkler_lit") ? 3 : 2)) throw new AssertionError("Missing part: " + name);
			var texture = RingInGoodFortune.identifier("textures/item/" + name + ".png");
			for (var part : parts) FixtureMesh.itemPart(texture, part.getAsJsonObject());
			var grip = parts.get(0).getAsJsonObject();
			var rod = parts.get(1).getAsJsonObject();
			float base = (grip.getAsJsonArray("to").get(1).getAsFloat() - 8) / 16;
			float top = (rod.getAsJsonArray("to").get(1).getAsFloat() - 8) / 16;
			float radius = (rod.getAsJsonArray("to").get(0).getAsFloat() - 8) / 16;
			float previous = base;
			for (int ticks = 1; ticks <= 300; ticks++) {
				var poses = new PoseStack();
				SparklerModel.shorten(poses, ticks);
				var matrix = poses.last().pose();
				var joint = matrix.transformPosition(new Vector3f(radius, base, radius));
				var end = matrix.transformPosition(new Vector3f(radius, top, radius));
				if (joint.distance(radius, base, radius) > 0.00001F || end.y <= previous
						|| end.distance(radius, SparklerModel.tip(ticks), radius) > 0.00001F) {
					throw new AssertionError("Sparkler grip, width or tip mismatch at " + ticks);
				}
				previous = end.y;
			}
		}
	}

	private static void checkHeadwear() throws IOException {
		if (BasinOverlay.maskHeight(BasinHeadwear.BASIN, 267) != 107 || BasinOverlay.maskHeight(BasinHeadwear.BASIN, 1080) != 432) {
			throw new AssertionError("Basin mask must cover the top 40% only");
		}
		if (BasinOverlay.maskHeight(BasinHeadwear.BUCKET, 267) != 120 || BasinOverlay.maskHeight(BasinHeadwear.BUCKET, 1080) != 486) {
			throw new AssertionError("Bucket mask must cover the top 45% only");
		}
		for (var headwear : BasinHeadwear.values()) {
			boolean bucket = headwear == BasinHeadwear.BUCKET;
			String name = bucket ? "iron_bucket" : "iron_basin";
			var model = read("geckolib/models/entity/" + name).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
			if (FixtureChecks.class.getResource(ROOT + "textures/geo/entity/" + name + ".png") == null) {
				throw new AssertionError("Missing headwear texture: " + name);
			}
			var poses = new PoseStack();
			headwear.alignRim(poses);
			float rim = 0;
			boolean handle = false;
			for (var element : model.getAsJsonArray("bones")) {
				var bone = element.getAsJsonObject();
				String group = bone.get("name").getAsString();
				new FixtureMesh(name).bake(model, group, 0);
				if (group.equals("handle")) handle = !bone.getAsJsonArray("cubes").isEmpty();
				if (!group.equals("root")) continue;
				for (var cube : bone.getAsJsonArray("cubes")) {
					var part = cube.getAsJsonObject();
					rim = Math.max(rim, part.getAsJsonArray("origin").get(1).getAsFloat()
							+ part.getAsJsonArray("size").get(1).getAsFloat());
				}
			}
			var edge = poses.last().pose().transformPosition(new Vector3f(0, rim / 16, 0));
			if (Math.abs(edge.y + 5.0F / 16) > 0.0001F || handle != bucket) {
				throw new AssertionError("Headwear does not fit the player head: " + name);
			}
			if (bucket) {
				BasinHeadwear.foldHandle(poses);
				var grip = poses.last().pose().transformPosition(new Vector3f(0, 4.5F / 16, 0));
				if (grip.z <= 4.5F / 16) throw new AssertionError("Bucket handle must clear the back of the head");
			}
		}
	}

	private static JsonObject read(String path) throws IOException {
		try (var input = FixtureChecks.class.getResourceAsStream(ROOT + path + ".json")) {
			if (input == null) throw new AssertionError("Missing model: " + path);
			return JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
		}
	}
}
