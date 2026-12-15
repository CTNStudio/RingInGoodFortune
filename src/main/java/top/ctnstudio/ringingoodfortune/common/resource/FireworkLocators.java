package top.ctnstudio.ringingoodfortune.common.resource;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;

/** Model-local positions in blocks, shared by server physics and client effects. */
public final class FireworkLocators {
	private static final JsonObject MODELS = readModels();
	public static final List<Vec3> BURSTS = positions("firecracker_chain", "burst");
	public static final Vec3 CHAIN_SPARK = spark("firecracker_chain");

	private FireworkLocators() {}

	private static JsonObject readModels() {
		var stream = FireworkLocators.class.getResourceAsStream("/assets/ring_in_good_fortune/firework_locators.json");
		try (var reader = new InputStreamReader(Objects.requireNonNull(stream), StandardCharsets.UTF_8)) {
			return JsonParser.parseReader(reader).getAsJsonObject();
		} catch (IOException error) {
			throw new ExceptionInInitializerError(error);
		}
	}

	private static Vec3 point(JsonArray xyz) {
		// GeckoLib reflects the model X axis when baking vertices.
		return new Vec3(-xyz.get(0).getAsDouble(), xyz.get(1).getAsDouble(), xyz.get(2).getAsDouble());
	}

	public static Vec3 spark(String model) {
		return point(MODELS.getAsJsonObject(model).getAsJsonArray("spark"));
	}

	private static List<Vec3> positions(String model, String group) {
		var positions = new ArrayList<Vec3>();
		for (var xyz : MODELS.getAsJsonObject(model).getAsJsonArray(group)) {
			positions.add(point(xyz.getAsJsonArray()));
		}
		return List.copyOf(positions);
	}

	public static String segment(int index) {
		return "cracker_" + (index < 9 ? "0" : "") + (index + 1);
	}

	public static Vec3 launch(String model, UUID id, int fired) {
		var ports = new ArrayList<>(positions(model, "launch"));
		// A stable permutation keeps the next port reproducible after reloading a salvo.
		Collections.shuffle(ports, new Random(id.getMostSignificantBits() ^ id.getLeastSignificantBits()));
		if (ports.size() == 1) {
			double angle = fired * 2.3999632297;
			return ports.get(0).add(Math.cos(angle) / 32, 0, Math.sin(angle) / 32);
		}
		return ports.get(fired % ports.size());
	}
}
