package io.github.ctnstudio.ringingoodfortune.registry;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeModeTabs {
    public static final String TITLE_KEY = "itemGroup.ring_in_good_fortune.main";

    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RingInGoodFortune.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable(TITLE_KEY))
                    .icon(() -> ModItems.FIRECRACKER.get().getDefaultInstance())
                    .displayItems((parameters, output) -> output.accept(ModItems.FIRECRACKER.get()))
                    .build());

    private ModCreativeModeTabs() {}

    public static void register(IEventBus bus) {
        TABS.register(bus);
    }
}
