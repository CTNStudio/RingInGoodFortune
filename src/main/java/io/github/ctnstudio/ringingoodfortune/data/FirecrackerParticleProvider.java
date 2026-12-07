package io.github.ctnstudio.ringingoodfortune.data;

import com.google.gson.Gson;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;

final class FirecrackerParticleProvider implements DataProvider {
    private static final Gson GSON = new Gson();
    private static final ResourceLocation BURST =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "firecracker_burst");
    private final PackOutput.PathProvider paths;

    FirecrackerParticleProvider(PackOutput output) {
        paths = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "particle_definitions");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        var description = Map.of(
                "identifier", BURST.toString(),
                "basic_render_parameters", Map.of("material", "particles_blend", "texture", "minecraft:generic_0"));
        var components = Map.of(
                "minecraft:emitter_rate_instant", Map.of("num_particles", 18),
                "minecraft:emitter_lifetime_once", Map.of("active_time", 0.1),
                "minecraft:emitter_shape_point", Map.of("direction",
                        List.of("math.random(-1, 1)", "math.random(0.15, 1)", "math.random(-1, 1)")),
                "minecraft:particle_initial_speed", "math.random(1.1, 3.1)",
                "minecraft:particle_initial_spin", Map.of("rotation", "math.random(0, 360)",
                        "rotation_rate", "math.random(-320, 320)"),
                "minecraft:particle_lifetime_expression", Map.of("max_lifetime", "math.random(0.32, 0.62)"),
                "minecraft:particle_motion_dynamic", Map.of("linear_acceleration", List.of(0, -6, 0),
                        "linear_drag_coefficient", 2),
                "minecraft:particle_appearance_billboard", Map.of("size", List.of(0.048, 0.028),
                        "facing_camera_mode", "rotate_xyz", "uv", Map.of("texture_width", 1,
                                "texture_height", 1, "uv", List.of(0, 0), "uv_size", List.of(1, 1))),
                "minecraft:particle_appearance_tinting", Map.of("color", Map.of(
                        "interpolant", "v.particle_age / v.particle_lifetime",
                        "gradient", Map.of("0.0", "#FFFF5040", "0.65", "#FFD62425", "1.0", "#00B51216"))));
        var root = Map.of("format_version", "1.10.0",
                "particle_effect", Map.of("description", description, "components", components));
        return DataProvider.saveStable(output, GSON.toJsonTree(root), paths.json(BURST));
    }

    @Override
    public String getName() {
        return "Firecracker particle definitions";
    }
}
