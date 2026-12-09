package io.github.ctnstudio.ringingoodfortune.registry;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ModItemTags {
    public static final TagKey<Item> FIRECRACKERS = create("firecrackers");
    public static final TagKey<Item> FIREWORKS = create("fireworks");
    public static final TagKey<Item> WAXABLE = create("waxable");
    public static final TagKey<Item> UNWAXABLE = create("unwaxable");

    private ModItemTags() {}

    private static TagKey<Item> create(String name) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, name));
    }
}
