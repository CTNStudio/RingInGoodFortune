package top.ctnstudio.ringingoodfortune.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;

public final class RGFEntityTypeTags {
	public static final TagKey<EntityType<?>> FRIGHTENED_BY_FIRECRACKERS = TagKey.create(
			Registries.ENTITY_TYPE, RingInGoodFortune.id("frightened_by_firecrackers"));
}
