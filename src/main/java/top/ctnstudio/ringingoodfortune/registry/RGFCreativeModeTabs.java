package top.ctnstudio.ringingoodfortune.registry;

import net.minecraft.world.item.Items;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;

import java.util.LinkedHashMap;
import java.util.Map;

public final class RGFCreativeModeTabs {
	public static final String TITLE_KEY = "itemGroup.ring_in_good_fortune.main";

	private static final DeferredRegister<CreativeModeTab> TABS =
			DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RingInGoodFortune.MOD_ID);

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main", () ->
			CreativeModeTab.builder()
					.title(Component.translatable(TITLE_KEY))
					.icon(() -> RGFItems.FIRECRACKER_NORMAL.get().getDefaultInstance())
					.displayItems((parameters, output) -> Entries.BY_ITEM.keySet().forEach(output::accept))
					.build());

	public static void register(IEventBus bus) {
		TABS.register(bus);
		var layout = CreativeTabLayout.builder().toggleFilters();
		for (Section section : Section.values()) {
			var label = Component.translatable(section.titleKey);
			layout.filter(label, label, stack -> Entries.BY_ITEM.getOrDefault(stack.getItem(), Section.OTHER) == section);
		}
		var fireworks = RingInGoodFortune.id("fireworks");
		layout.group(fireworks, Component.translatable("creative.ring_in_good_fortune.group.fireworks"), 0, null, false,
				stack -> stack.is(RGFItemTags.FIREWORKS));
		layout.childGroup(fireworks, RingInGoodFortune.id("firecrackers"), Component.translatable("creative.ring_in_good_fortune.group.firecrackers"),
				1, false, stack -> stack.is(RGFItemTags.FIRECRACKERS));
		layout.childGroup(fireworks, RingInGoodFortune.id("tubes"), Component.translatable("creative.ring_in_good_fortune.group.tubes"),
				2, false, stack -> stack.is(RGFItemTags.FIREWORK_TUBES));
		layout.group(RingInGoodFortune.id("lanterns"), Component.translatable("creative.ring_in_good_fortune.group.lanterns"), 3, null, false,
				stack -> stack.is(RGFItemTags.LANTERNS));
		CreativeTabLayout.register(MAIN.getKey(), layout.build());
	}

	private enum Section {
		FIREWORKS("creative.ring_in_good_fortune.filter.fireworks"),
		FOOD("creative.ring_in_good_fortune.filter.food"),
		DECORATION("creative.ring_in_good_fortune.filter.decoration"),
		OTHER(CreativeTabLayout.OTHER_TITLE_KEY);

		private final String titleKey;

		Section(String titleKey) {
			this.titleKey = titleKey;
		}
	}

	private static final class Entries {
		private static final Map<Item, Section> BY_ITEM = new LinkedHashMap<>();

		static {
			add(Section.FIREWORKS,
					RGFItems.FIRECRACKER_NORMAL.get(), RGFItems.FIRECRACKER_LARGE.get(), RGFItems.FIRECRACKER_MATCH.get(),
					RGFItems.FIRECRACKER_SNAP.get(), RGFItems.FIRECRACKER_TWO_STAGE.get(), RGFItems.FIRECRACKER_CHAIN.get(),
					RGFItems.FIRECRACKER_BIG_RED.get(), RGFItems.FIREWORK_TUBE_NORMAL.get(), RGFItems.FIREWORK_TUBE_LARGE.get(),
					RGFItems.FIREWORK_TUBE_LONG.get(), RGFItems.FIREWORK_SPARKLER.get(), Items.FIREWORK_ROCKET,
					RGFItems.FIREWORK_RACK.get(), RGFItems.FIREWORK_WORKBENCH.get(), RGFItems.FUSE.get(),
					RGFItems.FAST_FUSE.get(), RGFItems.STRONG_FUSE.get(), RGFItems.LIGHTER.get());
			add(Section.FOOD,
					RGFItems.LABA_PORRIDGE.get(), RGFItems.LABA_GARLIC.get(), RGFItems.KITCHEN_GOD_CANDY.get(),
					RGFItems.DUMPLING.get(), RGFItems.CANDY.get(), RGFItems.RED_DATE.get(), RGFItems.TANGYUAN.get(),
					RGFItems.YUANXIAO.get(), RGFItems.GRANDMAS_PICKLED_GREENS.get(),
					RGFItems.BEIJING_SAUCE_PORK.get(), RGFItems.PINE_NUT_CORN.get(), RGFItems.GINGER_COLA.get(),
					RGFItems.BRAISED_LIONS_HEAD.get(), RGFItems.CANDIED_SWEET_POTATO.get(),
					RGFItems.LANGFANG_PORK_GARLIC_SCAPES.get(), RGFItems.BAODING_BRAISED_CHICKEN.get(),
					RGFItems.CRISPY_PORK.get(), RGFItems.JIANFU_PORK.get(), RGFItems.ROAST_CHICKEN.get(),
					RGFItems.WHOLE_FISH.get(), RGFItems.POON_CHOI.get(), RGFItems.RICE_CAKE.get());
			add(Section.DECORATION,
					RGFItems.INCENSE_BURNER.get(), RGFItems.INCENSE.get(),
					RGFItems.RED_LANTERN.get(), RGFItems.FESTIVAL_LANTERN.get(),
					RGFItems.MEDIUM_RED_LANTERN.get(), RGFItems.LARGE_RED_LANTERN.get(),
					RGFItems.MEDIUM_FESTIVAL_LANTERN.get(), RGFItems.LARGE_FESTIVAL_LANTERN.get(), RGFItems.PAPER_CUT.get(),
					RGFItems.VERTICAL_COUPLET.get(), RGFItems.COUPLET_BANNER.get(),
					RGFItems.FU.get(), RGFItems.DIAMOND_PAINTING.get(), RGFItems.QIN_QIONG_PRINT.get(),
					RGFItems.YUCHI_GONG_PRINT.get(), RGFItems.ZHONG_KUI_PRINT.get(), RGFItems.CAISHEN_PRINT.get(),
					RGFItems.KITCHEN_GOD_ALTAR.get(), RGFItems.CAISHEN_STATUE.get(), RGFItems.GUZHENG_STAND.get());
			add(Section.OTHER,
					RGFItems.IRON_BASIN.get(), RGFItems.BROOM.get(), RGFItems.FESTIVAL_GUIDE.get(), RGFItems.RED_PAPER.get(),
					RGFItems.WRITING_BRUSH.get(), RGFItems.GUZHENG.get(), RGFItems.SHEET_MUSIC.get(),
					RGFItems.RED_ENVELOPE.get(), RGFItems.COPPER_COIN.get(), RGFItems.GOLD_INGOT_SYCEE.get(),
					RGFItems.LUCKY_MONEY.get(), RGFItems.LION_DANCE_TOKEN.get());
		}

		private static void add(Section section, Item... items) {
			for (Item item : items) {
				if (BY_ITEM.putIfAbsent(item, section) != null) {
					throw new IllegalStateException("Duplicate creative item: " + item);
				}
			}
		}
	}
}
