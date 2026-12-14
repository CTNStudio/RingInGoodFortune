package top.ctnstudio.ringingoodfortune.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ModCommonItemTags {
	public static final TagKey<Item> GUNPOWDERS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "gunpowders"));
	public static final TagKey<Item> SLIME_BALLS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "slime_balls"));
}
