package top.ctnstudio.yearecho.registry;

import net.minecraft.world.item.Items;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.api.creative.CreativeTabLayout;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ModCreativeModeTabs {
	public static final String TITLE_KEY = "itemGroup.yearecho.main";

	private static final DeferredRegister<CreativeModeTab> TABS =
			DeferredRegister.create(Registries.CREATIVE_MODE_TAB, YearEcho.MOD_ID);

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main", () ->
			CreativeModeTab.builder()
					.title(Component.translatable(TITLE_KEY))
					.icon(() -> ModItems.FIRECRACKER_NORMAL.get().getDefaultInstance())
					.displayItems((parameters, output) -> Entries.BY_ITEM.keySet().forEach(output::accept))
					.build());

	public static void register(IEventBus bus) {
		TABS.register(bus);
		var layout = CreativeTabLayout.builder().toggleFilters();
		for (Section section : Section.values()) {
			var label = Component.translatable(section.titleKey);
			layout.filter(label, label, stack -> Entries.BY_ITEM.getOrDefault(stack.getItem(), Section.OTHER) == section);
		}
		var fireworks = YearEcho.identifier("fireworks");
		layout.group(fireworks, Component.translatable("creative.yearecho.group.fireworks"), 0, null, false,
				stack -> stack.is(ModItemTags.FIREWORKS));
		layout.childGroup(fireworks, YearEcho.identifier("firecrackers"), Component.translatable("creative.yearecho.group.firecrackers"),
				1, false, stack -> stack.is(ModItemTags.FIRECRACKERS));
		layout.childGroup(fireworks, YearEcho.identifier("tubes"), Component.translatable("creative.yearecho.group.tubes"),
				2, false, stack -> stack.is(ModItemTags.FIREWORK_TUBES));
		layout.group(YearEcho.identifier("lanterns"), Component.translatable("creative.yearecho.group.lanterns"), 3, null, false,
				stack -> stack.is(ModItemTags.LANTERNS));
		CreativeTabLayout.register(MAIN.getKey(), layout.build());
	}

	private enum Section {
		FIREWORKS("creative.yearecho.filter.fireworks"),
		FOOD("creative.yearecho.filter.food"),
		DECORATION("creative.yearecho.filter.decoration"),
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
					ModItems.FIRECRACKER_NORMAL.get(), ModItems.FIRECRACKER_LARGE.get(), ModItems.FIRECRACKER_MATCH.get(),
					ModItems.FIRECRACKER_SNAP.get(), ModItems.FIRECRACKER_TWO_STAGE.get(), ModItems.FIRECRACKER_CHAIN.get(),
					ModItems.FIRECRACKER_BIG_RED.get(), ModItems.FIREWORK_TUBE_NORMAL.get(), ModItems.FIREWORK_TUBE_LARGE.get(),
					ModItems.FIREWORK_TUBE_LONG.get(), ModItems.FIREWORK_SPARKLER.get(), Items.FIREWORK_ROCKET,
					ModItems.FIREWORK_RACK.get(), ModItems.FIREWORK_WORKBENCH.get(), ModItems.GREEN_FUSE.get(),
					ModItems.YELLOW_FUSE.get(), ModItems.RED_FUSE.get(), ModItems.WHITE_FUSE.get(), ModItems.LIGHTER.get());
			add(Section.FOOD,
					ModItems.LABA_PORRIDGE.get(), ModItems.LABA_GARLIC.get(), ModItems.KITCHEN_GOD_CANDY.get(),
					ModItems.DUMPLING.get(), ModItems.CANDY.get(), ModItems.RED_DATE.get(), ModItems.TANGYUAN.get(),
					ModItems.YUANXIAO.get(), ModItems.GRANDMAS_PICKLED_GREENS.get(),
					ModItems.BEIJING_SAUCE_PORK.get(), ModItems.PINE_NUT_CORN.get(), ModItems.GINGER_COLA.get(),
					ModItems.BRAISED_LIONS_HEAD.get(), ModItems.CANDIED_SWEET_POTATO.get(),
					ModItems.LANGFANG_PORK_GARLIC_SCAPES.get(), ModItems.BAODING_BRAISED_CHICKEN.get(),
					ModItems.CRISPY_PORK.get(), ModItems.JIANFU_PORK.get(), ModItems.ROAST_CHICKEN.get(),
					ModItems.WHOLE_FISH.get(), ModItems.POON_CHOI.get(), ModItems.RICE_CAKE.get());
			add(Section.DECORATION,
					ModItems.INCENSE_BURNER.get(), ModItems.INCENSE.get(),
					ModItems.RED_LANTERN.get(), ModItems.FESTIVAL_LANTERN.get(),
					ModItems.MEDIUM_RED_LANTERN.get(), ModItems.LARGE_RED_LANTERN.get(),
					ModItems.MEDIUM_FESTIVAL_LANTERN.get(), ModItems.LARGE_FESTIVAL_LANTERN.get(), ModItems.PAPER_CUT.get(),
					ModItems.VERTICAL_COUPLET.get(), ModItems.COUPLET_BANNER.get(),
					ModItems.FU.get(), ModItems.DIAMOND_PAINTING.get(), ModItems.QIN_QIONG_PRINT.get(),
					ModItems.YUCHI_GONG_PRINT.get(), ModItems.ZHONG_KUI_PRINT.get(), ModItems.CAISHEN_PRINT.get(),
					ModItems.KITCHEN_GOD_ALTAR.get(), ModItems.CAISHEN_STATUE.get(), ModItems.GUZHENG_STAND.get());
			add(Section.OTHER,
					ModItems.GRAIN_SHOVEL.get(), ModItems.DUSTPAN.get(), ModItems.TRASH_BIN.get(),
					ModItems.IRON_BASIN.get(), ModItems.BROOM.get(), ModItems.FESTIVAL_GUIDE.get(), ModItems.RED_PAPER.get(),
					ModItems.WRITING_BRUSH.get(), ModItems.GUZHENG.get(), ModItems.SHEET_MUSIC.get(),
					ModItems.RED_ENVELOPE.get(), ModItems.COPPER_COIN.get(), ModItems.GOLD_INGOT_SYCEE.get(),
					ModItems.LUCKY_MONEY.get(), ModItems.LION_DANCE_TOKEN.get(),
					ModItems.LANTERN_RIDDLE.get(), ModItems.IRON_FLOWER.get(), ModItems.DRAGON_DANCE.get(),
					ModItems.LION_DANCE.get(), ModItems.SKY_MONKEY.get());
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
