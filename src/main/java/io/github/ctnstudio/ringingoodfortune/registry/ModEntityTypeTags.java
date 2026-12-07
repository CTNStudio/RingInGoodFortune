package io.github.ctnstudio.ringingoodfortune.registry;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public final class ModEntityTypeTags {
    public static final TagKey<EntityType<?>> FRIGHTENED_BY_FIRECRACKERS = TagKey.create(
            Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "frightened_by_firecrackers"));

    private ModEntityTypeTags() {}
}
