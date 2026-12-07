package io.github.ctnstudio.ringingoodfortune.util.data;

import java.util.Map;
import net.minecraft.resources.ResourceLocation;

public final class ParticleDefinitionUtil {
    private ParticleDefinitionUtil() {
    }

    public static Map<String, Object> blendedDefinition(ResourceLocation id, ResourceLocation texture,
                                                         Map<String, ?> components) {
        var description = Map.of(
                "identifier", id.toString(),
                "basic_render_parameters", Map.of("material", "particles_blend", "texture", texture.toString()));
        return Map.of("format_version", "1.10.0",
                "particle_effect", Map.of("description", description, "components", components));
    }
}
