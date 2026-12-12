package top.ctnstudio.ringingoodfortune.registry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;

public final class RGFCreativeModeTabs {
	public static final String TITLE_KEY = "itemGroup.ring_in_good_fortune.main";
	public static final String FESTIVITIES_TITLE_KEY = "creative.ring_in_good_fortune.category.festivities";
	public static final String FIRECRACKERS_TITLE_KEY = "creative.ring_in_good_fortune.group.firecrackers";

	private static final ResourceKey<Item> SNAP_CRACKER_KEY = ResourceKey.create(Registries.ITEM,
			RingInGoodFortune.id("snap_cracker"));

	private static final DeferredRegister<CreativeModeTab> TABS =
			DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RingInGoodFortune.MOD_ID);

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main", () ->
			CreativeModeTab.builder()
					.title(Component.translatable(TITLE_KEY))
					.icon(() -> RGFItems.FIRECRACKER.get().getDefaultInstance())
					.displayItems((parameters, output) -> {
						output.accept(RGFItems.FIRECRACKER.get());
						output.accept(RGFItems.WATER_FIRECRACKER.get());
						output.accept(RGFItems.MATCH_CRACKER.get());
						output.accept(RGFItems.TWO_STAGE_FIRECRACKER.get());
						output.accept(RGFItems.SNAP_CRACKER.get());
						output.accept(RGFItems.SPARKLER.get());
						output.accept(RGFItems.FESTIVAL_FIREWORK.get());
						output.accept(RGFItems.BIG_FIREWORK.get());
						output.accept(RGFItems.IRON_BASIN.get());
						output.accept(RGFItems.LIGHTER.get());
						output.accept(RGFItems.FIRECRACKER_STRING.get());
						output.accept(RGFItems.EXPLOSIVE_BAMBOO.get());
						output.accept(RGFItems.FUSE.get());
						output.accept(RGFItems.FAST_FUSE.get());
						output.accept(RGFItems.STRONG_FUSE.get());
						output.accept(RGFItems.FESTIVAL_GUIDE.get());
						output.accept(RGFItems.LABA_PORRIDGE.get());
						output.accept(RGFItems.LABA_GARLIC.get());
						output.accept(RGFItems.KITCHEN_GOD_CANDY.get());
						output.accept(RGFItems.RED_PAPER.get());
						output.accept(RGFItems.WRITING_BRUSH.get());
						output.accept(RGFItems.GUZHENG.get());
						output.accept(RGFItems.SHEET_MUSIC.get());
						output.accept(RGFItems.DUMPLING.get());
						output.accept(RGFItems.CANDY.get());
						output.accept(RGFItems.RED_DATE.get());
						output.accept(RGFItems.TANGYUAN.get());
						output.accept(RGFItems.YUANXIAO.get());
						output.accept(RGFItems.RED_ENVELOPE.get());
						output.accept(RGFItems.COPPER_COIN.get());
						output.accept(RGFItems.GOLD_INGOT_SYCEE.get());
						output.accept(RGFItems.LUCKY_MONEY.get());
						output.accept(RGFItems.LION_DANCE_TOKEN.get());
						output.accept(RGFItems.GRANDMAS_PICKLED_GREENS.get());
						output.accept(RGFItems.BEIJING_SAUCE_PORK.get());
						output.accept(RGFItems.PINE_NUT_CORN.get());
						output.accept(RGFItems.GINGER_COLA.get());
						output.accept(RGFItems.BRAISED_LIONS_HEAD.get());
						output.accept(RGFItems.CANDIED_SWEET_POTATO.get());
						output.accept(RGFItems.LANGFANG_PORK_GARLIC_SCAPES.get());
						output.accept(RGFItems.BAODING_BRAISED_CHICKEN.get());
						output.accept(RGFItems.CRISPY_PORK.get());
						output.accept(RGFItems.JIANFU_PORK.get());
						output.accept(RGFItems.ROAST_CHICKEN.get());
						output.accept(RGFItems.BIG_RED_CRACKER.get());
						output.accept(RGFItems.RED_LANTERN.get());
						output.accept(RGFItems.PAPER_CUT.get());
						output.accept(RGFItems.COUPLET_UPPER.get());
						output.accept(RGFItems.COUPLET_LOWER.get());
						output.accept(RGFItems.COUPLET_BANNER.get());
						output.accept(RGFItems.FU.get());
						output.accept(RGFItems.INVERTED_FU.get());
						output.accept(RGFItems.QIN_QIONG_PRINT.get());
						output.accept(RGFItems.YUCHI_GONG_PRINT.get());
						output.accept(RGFItems.ZHONG_KUI_PRINT.get());
						output.accept(RGFItems.CAISHEN_PRINT.get());
						output.accept(RGFItems.WHOLE_FISH.get());
						output.accept(RGFItems.POON_CHOI.get());
						output.accept(RGFItems.RICE_CAKE.get());
						output.accept(RGFItems.KITCHEN_GOD_ALTAR.get());
						output.accept(RGFItems.CAISHEN_STATUE.get());
						output.accept(RGFItems.GUZHENG_STAND.get());
						output.accept(RGFItems.FESTIVAL_LANTERN.get());
					})
					.build());

	public static void register(IEventBus bus) {
		TABS.register(bus);
		CreativeTabLayout.register(MAIN.getKey(), CreativeTabLayout.builder()
				.category(RingInGoodFortune.id("festivities"),
						Component.translatable(FESTIVITIES_TITLE_KEY),
						stack -> BuiltInRegistries.ITEM.getResourceKey(stack.getItem())
								.map(key -> RingInGoodFortune.MOD_ID.equals(key.identifier().getNamespace())).orElse(false))
				.filter(Component.translatable("creative.ring_in_good_fortune.filter.firecrackers.short"),
						Component.translatable("creative.ring_in_good_fortune.filter.firecrackers"),
						CreativeTabLayout.tag(RGFItemTags.FIRECRACKERS))
				.filter(Component.translatable("creative.ring_in_good_fortune.filter.fireworks.short"),
						Component.translatable("creative.ring_in_good_fortune.filter.fireworks"),
						CreativeTabLayout.tag(RGFItemTags.FIREWORKS))
				.filter(Component.translatable("creative.ring_in_good_fortune.filter.waxable.short"),
						Component.translatable("creative.ring_in_good_fortune.filter.waxable"),
						CreativeTabLayout.tag(RGFItemTags.WAXABLE))
				.filter(Component.translatable("creative.ring_in_good_fortune.filter.unwaxable.short"),
						Component.translatable("creative.ring_in_good_fortune.filter.unwaxable"),
						CreativeTabLayout.tag(RGFItemTags.UNWAXABLE))
				.group(RingInGoodFortune.id("firecrackers"),
						Component.translatable(FIRECRACKERS_TITLE_KEY), 0, null, true,
						CreativeTabLayout.item(RGFItems.FIRECRACKER), CreativeTabLayout.item(RGFItems.WATER_FIRECRACKER),
						CreativeTabLayout.item(RGFItems.MATCH_CRACKER),
						CreativeTabLayout.item(RGFItems.TWO_STAGE_FIRECRACKER),
						stack -> stack.getItem().getDefaultInstance().is(SNAP_CRACKER_KEY))
				.build());
	}
}
