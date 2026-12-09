package io.github.ctnstudio.ringingoodfortune.registry;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;
import io.github.ctnstudio.ringingoodfortune.registry.ModItemTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeModeTabs {
    public static final String TITLE_KEY = "itemGroup.ring_in_good_fortune.main";
    public static final String FESTIVITIES_TITLE_KEY = "creative.ring_in_good_fortune.category.festivities";
    public static final String FIRECRACKERS_TITLE_KEY = "creative.ring_in_good_fortune.group.firecrackers";

    private static final ResourceKey<Item> SNAP_CRACKER_KEY = ResourceKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "snap_cracker"));

    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RingInGoodFortune.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable(TITLE_KEY))
                    .icon(() -> ModItems.FIRECRACKER.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.FIRECRACKER.get());
                        output.accept(ModItems.WATER_FIRECRACKER.get());
                        output.accept(ModItems.MATCH_CRACKER.get());
                        output.accept(ModItems.TWO_STAGE_FIRECRACKER.get());
                        output.accept(ModItems.SNAP_CRACKER.get());
                        output.accept(ModItems.SPARKLER.get());
                        output.accept(ModItems.FESTIVAL_FIREWORK.get());
                        output.accept(ModItems.BIG_FIREWORK.get());
                        output.accept(ModItems.IRON_BASIN.get());
                        output.accept(ModItems.LIGHTER.get());
                        output.accept(ModItems.FIRECRACKER_STRING.get());
                        output.accept(ModItems.EXPLOSIVE_BAMBOO.get());
                        output.accept(ModItems.FUSE.get());
                        output.accept(ModItems.FAST_FUSE.get());
                        output.accept(ModItems.STRONG_FUSE.get());
                        output.accept(ModItems.FESTIVAL_GUIDE.get());
                        output.accept(ModItems.LABA_PORRIDGE.get());
                        output.accept(ModItems.LABA_GARLIC.get());
                        output.accept(ModItems.KITCHEN_GOD_CANDY.get());
                        ModItems.PLANNED_ITEMS.forEach(item -> output.accept(item.item()));
                    })
                    .build());

    private ModCreativeModeTabs() {}

    public static void register(IEventBus bus) {
        TABS.register(bus);
        CreativeTabLayout.register(MAIN.getKey(), CreativeTabLayout.builder()
                .category(ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "festivities"),
                        Component.translatable(FESTIVITIES_TITLE_KEY), stack -> stack.getItemHolder().unwrapKey()
                                .map(key -> RingInGoodFortune.MOD_ID.equals(key.location().getNamespace())).orElse(false))
                .filter(Component.translatable("creative.ring_in_good_fortune.filter.firecrackers.short"),
                        Component.translatable("creative.ring_in_good_fortune.filter.firecrackers"),
                        CreativeTabLayout.tag(ModItemTags.FIRECRACKERS))
                .filter(Component.translatable("creative.ring_in_good_fortune.filter.fireworks.short"),
                        Component.translatable("creative.ring_in_good_fortune.filter.fireworks"),
                        CreativeTabLayout.tag(ModItemTags.FIREWORKS))
                .filter(Component.translatable("creative.ring_in_good_fortune.filter.waxable.short"),
                        Component.translatable("creative.ring_in_good_fortune.filter.waxable"),
                        CreativeTabLayout.tag(ModItemTags.WAXABLE))
                .filter(Component.translatable("creative.ring_in_good_fortune.filter.unwaxable.short"),
                        Component.translatable("creative.ring_in_good_fortune.filter.unwaxable"),
                        CreativeTabLayout.tag(ModItemTags.UNWAXABLE))
                .group(ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "firecrackers"),
                        Component.translatable(FIRECRACKERS_TITLE_KEY), 0, null, true,
                        CreativeTabLayout.item(ModItems.FIRECRACKER), CreativeTabLayout.item(ModItems.WATER_FIRECRACKER),
                        CreativeTabLayout.item(ModItems.MATCH_CRACKER),
                        CreativeTabLayout.item(ModItems.TWO_STAGE_FIRECRACKER),
                        stack -> stack.getItemHolder().is(SNAP_CRACKER_KEY))
                .build());
    }
}
