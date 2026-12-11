package io.github.ctnstudio.ringingoodfortune.registry;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;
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
						output.accept(ModItems.RED_PAPER.get());
						output.accept(ModItems.WRITING_BRUSH.get());
						output.accept(ModItems.GUZHENG.get());
						output.accept(ModItems.SHEET_MUSIC.get());
						output.accept(ModItems.DUMPLING.get());
						output.accept(ModItems.CANDY.get());
						output.accept(ModItems.RED_DATE.get());
						output.accept(ModItems.TANGYUAN.get());
						output.accept(ModItems.YUANXIAO.get());
						output.accept(ModItems.RED_ENVELOPE.get());
						output.accept(ModItems.COPPER_COIN.get());
						output.accept(ModItems.GOLD_INGOT_SYCEE.get());
						output.accept(ModItems.LUCKY_MONEY.get());
						output.accept(ModItems.LION_DANCE_TOKEN.get());
						output.accept(ModItems.GRANDMAS_PICKLED_GREENS.get());
						output.accept(ModItems.BEIJING_SAUCE_PORK.get());
						output.accept(ModItems.PINE_NUT_CORN.get());
						output.accept(ModItems.GINGER_COLA.get());
						output.accept(ModItems.BRAISED_LIONS_HEAD.get());
						output.accept(ModItems.CANDIED_SWEET_POTATO.get());
						output.accept(ModItems.LANGFANG_PORK_GARLIC_SCAPES.get());
						output.accept(ModItems.BAODING_BRAISED_CHICKEN.get());
						output.accept(ModItems.CRISPY_PORK.get());
						output.accept(ModItems.JIANFU_PORK.get());
						output.accept(ModItems.ROAST_CHICKEN.get());
						output.accept(ModItems.BIG_RED_CRACKER.get());
						output.accept(ModItems.RED_LANTERN.get());
						output.accept(ModItems.PAPER_CUT.get());
						output.accept(ModItems.COUPLET_UPPER.get());
						output.accept(ModItems.COUPLET_LOWER.get());
						output.accept(ModItems.COUPLET_BANNER.get());
						output.accept(ModItems.FU.get());
						output.accept(ModItems.INVERTED_FU.get());
						output.accept(ModItems.QIN_QIONG_PRINT.get());
						output.accept(ModItems.YUCHI_GONG_PRINT.get());
						output.accept(ModItems.ZHONG_KUI_PRINT.get());
						output.accept(ModItems.CAISHEN_PRINT.get());
						output.accept(ModItems.WHOLE_FISH.get());
						output.accept(ModItems.POON_CHOI.get());
						output.accept(ModItems.RICE_CAKE.get());
						output.accept(ModItems.KITCHEN_GOD_ALTAR.get());
						output.accept(ModItems.CAISHEN_STATUE.get());
						output.accept(ModItems.GUZHENG_STAND.get());
						output.accept(ModItems.FESTIVAL_LANTERN.get());
					})
					.build());

	private ModCreativeModeTabs() {
	}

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
