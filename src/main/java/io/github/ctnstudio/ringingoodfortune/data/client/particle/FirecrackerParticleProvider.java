package io.github.ctnstudio.ringingoodfortune.data.client.particle;

import com.google.gson.Gson;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.resource.ModParticleEffects;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

public final class FirecrackerParticleProvider implements DataProvider {
    private static final Gson GSON = new Gson();
    private static final ResourceLocation CONFETTI_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "firecracker_confetti");
    private static final ResourceLocation SPARK_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "firecracker_spark");
    private static final ResourceLocation SPARKLER_STAR_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "sparkler_star");
    private static final ResourceLocation FIREWORK_STAR_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "firework_star");
    private final PackOutput.PathProvider paths;

    public FirecrackerParticleProvider(PackOutput output) {
        paths = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "particle_definitions");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        return CompletableFuture.allOf(
                saveDefinition(output, ModParticleEffects.FIRECRACKER_BURST, buildBurstEffect()),
                saveDefinition(output, ModParticleEffects.FIRECRACKER_SPARK, buildSparkEffect()),
                saveDefinition(output, ModParticleEffects.SPARKLER_STAR, buildSparklerStarEffect()),
                saveDefinition(output, ModParticleEffects.FIREWORK_BURST, buildFireworkBurstEffect()));
    }

    private CompletableFuture<?> saveDefinition(CachedOutput output, ResourceLocation id, Map<String, Object> root) {
        return DataProvider.saveStable(output, GSON.toJsonTree(root), paths.json(id));
    }

    private Map<String, Object> buildBurstEffect() {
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
                "minecraft:particle_appearance_billboard", Map.of("size", List.of(0.06, 0.06),
                        "facing_camera_mode", "rotate_xyz", "uv", Map.of("texture_width", 1,
                                "texture_height", 1, "uv", List.of(0, 0), "uv_size", List.of(1, 1))),
                "minecraft:particle_appearance_tinting", Map.of("color", Map.of(
                        "interpolant", "v.particle_age / v.particle_lifetime",
                        "gradient", Map.of("0.0", "#FFFFFFFF", "0.7", "#FFFFEAE6", "1.0", "#00FFFFFF"))));
        return definition(ModParticleEffects.FIRECRACKER_BURST, CONFETTI_TEXTURE, components);
    }

    private Map<String, Object> buildSparkEffect() {
        var components = Map.of(
                "minecraft:emitter_rate_instant", Map.of("num_particles", 3),
                "minecraft:emitter_lifetime_once", Map.of("active_time", 0.05),
                "minecraft:emitter_shape_point", Map.of("direction",
                        List.of("math.random(-0.6, 0.6)", "math.random(0.3, 1.0)", "math.random(-0.6, 0.6)")),
                "minecraft:particle_initial_speed", "math.random(0.45, 1.05)",
                "minecraft:particle_lifetime_expression", Map.of("max_lifetime", "math.random(0.14, 0.28)"),
                "minecraft:particle_motion_dynamic", Map.of("linear_acceleration", List.of(0, -2.5, 0),
                        "linear_drag_coefficient", 2.5),
                "minecraft:particle_appearance_billboard", Map.of("size", List.of(0.045, 0.045),
                        "facing_camera_mode", "rotate_xyz", "uv", Map.of("texture_width", 1,
                                "texture_height", 1, "uv", List.of(0, 0), "uv_size", List.of(1, 1))),
                "minecraft:particle_appearance_tinting", Map.of("color", Map.of(
                        "interpolant", "v.particle_age / v.particle_lifetime",
                        "gradient", Map.of("0.0", "#FFFFFFFF", "0.6", "#FFFFD89B", "1.0", "#00FF6B2B"))));
        return definition(ModParticleEffects.FIRECRACKER_SPARK, SPARK_TEXTURE, components);
    }

    private Map<String, Object> buildSparklerStarEffect() {
        var components = Map.of(
                "minecraft:emitter_rate_instant", Map.of("num_particles", 3),
                "minecraft:emitter_lifetime_once", Map.of("active_time", 0.05),
                "minecraft:emitter_shape_point", Map.of("direction",
                        List.of("math.random(-0.8, 0.8)", "math.random(-0.1, 0.9)", "math.random(-0.8, 0.8)")),
                "minecraft:particle_initial_speed", "math.random(0.35, 0.95)",
                "minecraft:particle_initial_spin", Map.of("rotation", "math.random(0, 360)",
                        "rotation_rate", "math.random(-240, 240)"),
                "minecraft:particle_lifetime_expression", Map.of("max_lifetime", "math.random(0.18, 0.36)"),
                "minecraft:particle_motion_dynamic", Map.of("linear_acceleration", List.of(0, -2.8, 0),
                        "linear_drag_coefficient", 2.2),
                "minecraft:particle_appearance_billboard", Map.of("size", List.of(0.055, 0.055),
                        "facing_camera_mode", "rotate_xyz", "uv", Map.of("texture_width", 1,
                                "texture_height", 1, "uv", List.of(0, 0), "uv_size", List.of(1, 1))),
                "minecraft:particle_appearance_tinting", Map.of("color", Map.of(
                        "interpolant", "v.particle_age / v.particle_lifetime",
                        "gradient", Map.of("0.0", "#FFFFFFFF", "0.55", "#FFFFE694", "1.0", "#00FFA030"))));
        return definition(ModParticleEffects.SPARKLER_STAR, SPARKLER_STAR_TEXTURE, components);
    }

    private Map<String, Object> buildFireworkBurstEffect() {
        var components = Map.of(
                "minecraft:emitter_rate_instant", Map.of("num_particles", 36),
                "minecraft:emitter_lifetime_once", Map.of("active_time", 0.1),
                "minecraft:emitter_shape_sphere", Map.of("radius", 0.15, "direction", "outwards"),
                "minecraft:particle_initial_speed", "math.random(2.4, 4.8)",
                "minecraft:particle_initial_spin", Map.of("rotation", "math.random(0, 360)",
                        "rotation_rate", "math.random(-260, 260)"),
                "minecraft:particle_lifetime_expression", Map.of("max_lifetime", "math.random(0.65, 1.15)"),
                "minecraft:particle_motion_dynamic", Map.of("linear_acceleration", List.of(0, -3.2, 0),
                        "linear_drag_coefficient", 1.8),
                "minecraft:particle_appearance_billboard", Map.of("size", List.of(0.11, 0.11),
                        "facing_camera_mode", "rotate_xyz", "uv", Map.of("texture_width", 1,
                                "texture_height", 1, "uv", List.of(0, 0), "uv_size", List.of(1, 1))),
                "minecraft:particle_appearance_tinting", Map.of("color", Map.of(
                        "interpolant", "v.particle_age / v.particle_lifetime",
                        "gradient", Map.of("0.0", "#FFFFF0B8", "0.35", "#FFFF4A3D", "0.75", "#FFFFB830", "1.0", "#00D92626"))));
        return definition(ModParticleEffects.FIREWORK_BURST, FIREWORK_STAR_TEXTURE, components);
    }

    private static Map<String, Object> definition(ResourceLocation id, ResourceLocation texture,
                                                    Map<String, ?> components) {
        var description = Map.of(
                "identifier", id.toString(),
                "basic_render_parameters", Map.of("material", "particles_blend", "texture", texture.toString()));
        return Map.of("format_version", "1.10.0",
                "particle_effect", Map.of("description", description, "components", components));
    }

    @Override
    public String getName() {
        return "Firecracker particle definitions";
    }
}
