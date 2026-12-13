package top.ctnstudio.ringingoodfortune.data.client.lang;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;
import top.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import top.ctnstudio.ringingoodfortune.data.server.advancement.ModAdvancementProvider;
import top.ctnstudio.ringingoodfortune.registry.RGFBlocks;
import top.ctnstudio.ringingoodfortune.registry.RGFCreativeModeTabs;
import top.ctnstudio.ringingoodfortune.registry.RGFEntityTypes;
import top.ctnstudio.ringingoodfortune.registry.RGFItems;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;

public final class EnUsLanguageProvider extends LanguageProvider {
	public EnUsLanguageProvider(PackOutput output) {
		super(output, RingInGoodFortune.MOD_ID, "en_us");
	}

	@Override
	protected void addTranslations() {
		add(RGFBlocks.BIG_FIREWORK.get(), "Big Firework");
		add(RGFBlocks.BIG_RED_CRACKER.get(), "Big Red Firecrackers");
		add(RGFBlocks.CAISHEN_PRINT.get(), "Caishen Door Print");
		add(RGFBlocks.CAISHEN_STATUE.get(), "Caishen Statue");
		add(RGFBlocks.COUPLET_BANNER.get(), "Horizontal Couplet");
		add(RGFBlocks.VERTICAL_COUPLET.get(), "Vertical Couplet");
		add(RGFBlocks.EXPLOSIVE_BAMBOO.get(), "Bamboo Firecracker");
		add(RGFBlocks.FAST_FUSE.get(), "Fast Fuse");
		add(RGFBlocks.FESTIVAL_FIREWORK.get(), "Firework");
		add(RGFBlocks.FESTIVAL_LANTERN.get(), "Lantern");
		add(RGFBlocks.MEDIUM_RED_LANTERN.get(), "Medium Lantern");
		add(RGFBlocks.LARGE_RED_LANTERN.get(), "Large Lantern");
		add(RGFBlocks.MEDIUM_FESTIVAL_LANTERN.get(), "Medium Lantern");
		add(RGFBlocks.LARGE_FESTIVAL_LANTERN.get(), "Large Lantern");
		add(RGFBlocks.FIRECRACKER.get(), "Firecracker");
		add(RGFBlocks.FIRECRACKER_STRING.get(), "Hanging Firecrackers");
		add(RGFBlocks.FU.get(), "Fu");
		add(RGFBlocks.FUSE.get(), "Fuse");
		add(RGFBlocks.GUZHENG_STAND.get(), "Guzheng Stand");
		add(RGFBlocks.DIAMOND_PAINTING.get(), "Diamond Painting");
		add(RGFBlocks.KITCHEN_GOD_ALTAR.get(), "Kitchen God Altar");
		add(RGFItems.LIGHTER.get(), "Lighter");
		add(RGFBlocks.MATCH_CRACKER.get(), "Match Cracker");
		add(RGFBlocks.PAPER_CUT.get(), "Paper Window Cutout");
		add(RGFBlocks.POON_CHOI.get(), "Poon Choi");
		add(RGFBlocks.QIN_QIONG_PRINT.get(), "Qin Qiong Door Print");
		add(RGFBlocks.RED_LANTERN.get(), "Lantern");
		add(RGFBlocks.RICE_CAKE.get(), "Rice Cake");
		add(RGFBlocks.STRONG_FUSE.get(), "Strong Fuse");
		add(RGFBlocks.TWO_STAGE_FIRECRACKER.get(), "Two-Stage Firecracker");
		add(RGFBlocks.WHOLE_FISH.get(), "Whole Fish");
		add(RGFBlocks.YUCHI_GONG_PRINT.get(), "Yuchi Gong Door Print");
		add(RGFBlocks.ZHONG_KUI_PRINT.get(), "Zhong Kui Door Print");

		add(RGFItems.BAODING_BRAISED_CHICKEN.get(), "Baoding Braised Chicken");
		add(RGFItems.BEIJING_SAUCE_PORK.get(), "Beijing-Style Shredded Pork");
		add(RGFItems.BRAISED_LIONS_HEAD.get(), "Braised Lion's Head Meatballs");
		add(RGFItems.CANDIED_SWEET_POTATO.get(), "Candied Sweet Potatoes");
		add(RGFItems.CANDY.get(), "Candy");
		add(RGFItems.COPPER_COIN.get(), "Copper Coin");
		add(RGFItems.CRISPY_PORK.get(), "Crispy Pork");
		add(RGFItems.DUMPLING.get(), "Dumpling");
		add(RGFItems.FESTIVAL_GUIDE.get(), "Festival Guide");
		add(RGFItems.GINGER_COLA.get(), "Ginger Cola");
		add(RGFItems.GOLD_INGOT_SYCEE.get(), "Gold Sycee");
		add(RGFItems.GRANDMAS_PICKLED_GREENS.get(), "Grandma's Pickled Greens");
		add(RGFItems.GUZHENG.get(), "Guzheng");
		add(RGFItems.IRON_BASIN.get(), "Iron Basin");
		add(RGFItems.JIANFU_PORK.get(), "Jianfu Pork");
		add(RGFItems.KITCHEN_GOD_CANDY.get(), "Kitchen God Candy");
		add(RGFItems.LABA_GARLIC.get(), "Laba Garlic");
		add(RGFItems.LABA_PORRIDGE.get(), "Laba Porridge");
		add(RGFItems.LANGFANG_PORK_GARLIC_SCAPES.get(), "Langfang Pork with Garlic Scapes");
		add(RGFItems.LION_DANCE_TOKEN.get(), "Lion Dance Token");
		add(RGFItems.LUCKY_MONEY.get(), "Lucky Money");
		add(RGFItems.PINE_NUT_CORN.get(), "Corn with Pine Nuts");
		add(RGFItems.RED_DATE.get(), "Red Date");
		add(RGFItems.RED_ENVELOPE.get(), "New Year Red Envelope");
		add(RGFItems.RED_PAPER.get(), "Red Paper");
		add(RGFItems.ROAST_CHICKEN.get(), "Roast Chicken");
		add(RGFItems.SHEET_MUSIC.get(), "Sheet Music");
		add(RGFItems.SNAP_CRACKER.get(), "Snap Cracker");
		add(RGFItems.SPARKLER.get(), "Sparkler");
		add(RGFItems.TANGYUAN.get(), "Tangyuan");
		add(RGFItems.WRITING_BRUSH.get(), "Writing Brush");
		add(RGFItems.YUANXIAO.get(), "Yuanxiao");

		add(RGFEntityTypes.EXPLOSIVE_BAMBOO.get(), "Bamboo Firecracker");
		add(RGFEntityTypes.FESTIVAL_FIREWORK.get(), "Firework");
		add(RGFEntityTypes.THROWN_FIRECRACKER.get(), "Firecracker");
		add(RGFEntityTypes.FIRECRACKER_STRING.get(), "Hanging Firecrackers");
		add(RGFEntityTypes.FLYING_BASIN.get(), "Iron Basin");
		add(FlyingBasinEntity.BUCKET_NAME_KEY, "Iron Bucket");
		add(RGFEntityTypes.PHYSICS_ITEM.get(), "Physics Item");
		add(RGFEntityTypes.RIDEABLE_FIREWORK.get(), "Big Firework");
		add(RGFEntityTypes.THROWN_SNAP_CRACKER.get(), "Snap Cracker");
		add(RGFEntityTypes.TWO_STAGE_FIRECRACKER.get(), "Two-Stage Firecracker");

		add(ModAdvancementProvider.descriptionKey("basin_head"), "Get a flying iron basin or bucket slapped right onto a player's head");
		add(ModAdvancementProvider.titleKey("basin_head"), "Basin on the Head");
		add(ModAdvancementProvider.descriptionKey("blast_fishing"), "Shock fish with an underwater firecracker blast");
		add(ModAdvancementProvider.titleKey("blast_fishing"), "Blast Fishing");
		add(ModAdvancementProvider.descriptionKey("bow_shot"), "Launch a firecracker or snap cracker from your offhand with a bow");
		add(ModAdvancementProvider.titleKey("bow_shot"), "Firecracker Archer");
		add(ModAdvancementProvider.descriptionKey("chest_prank"), "Detonate a lit firecracker inside a container");
		add(ModAdvancementProvider.titleKey("chest_prank"), "Jack-in-the-Chest");
		add(ModAdvancementProvider.descriptionKey("kitchen_god_blessing"), "Use Kitchen God Candy on a smoker to make an offering");
		add(ModAdvancementProvider.titleKey("kitchen_god_blessing"), "The Kitchen God's Blessing");
		add(ModAdvancementProvider.descriptionKey("laba_prep"), "Make and taste Laba porridge or Laba garlic");
		add(ModAdvancementProvider.titleKey("laba_prep"), "New Year Preparations");
		add(ModAdvancementProvider.descriptionKey("root"), "Obtain festive fireworks, Laba porridge, or Laba garlic");
		add(ModAdvancementProvider.titleKey("root"), "Ring in Good Fortune");
		add(ModAdvancementProvider.descriptionKey("sky_rider"), "Ride a big firework all the way to its summit burst");
		add(ModAdvancementProvider.titleKey("sky_rider"), "Sky Rider");
		add(ModAdvancementProvider.descriptionKey("snap_pop"), "Throw a snap cracker and pop it on impact");
		add(ModAdvancementProvider.titleKey("snap_pop"), "Snap and Pop");
		add(ModAdvancementProvider.descriptionKey("sparkler_night"), "Ignite a sparkler in your hand");
		add(ModAdvancementProvider.titleKey("sparkler_night"), "Sparkler Night");

		add("screen.ring_in_good_fortune.paper.width", "Brush size %s");
		add("screen.ring_in_good_fortune.paper.undo", "Undo");
		add("screen.ring_in_good_fortune.paper.redo", "Redo");
		add("screen.ring_in_good_fortune.paper.clear", "Clear");
		add("screen.ring_in_good_fortune.paper.cancel", "Cancel");
		add("screen.ring_in_good_fortune.paper.save", "Save");
		add("screen.ring_in_good_fortune.paper.save_failed", "Cannot save: check paper, brush and distance");
		add("screen.ring_in_good_fortune.paper.help", "Draw LMB · Erase RMB · Pan MMB · Zoom wheel · Ctrl+Z/Y");
		add("screen.ring_in_good_fortune.paper.paint", "Draw");
		add("screen.ring_in_good_fortune.paper.text", "Text");
		add("screen.ring_in_good_fortune.paper.text_help", "Enter: newline · Drag: move · Drag corners: rotate · Wheel: size");
		add("screen.ring_in_good_fortune.paper.input", "Enter text");
		add("screen.ring_in_good_fortune.paper.local_font", "Choose local font...");
		add("screen.ring_in_good_fortune.paper.opacity", "Opacity %s%%");
		add("screen.ring_in_good_fortune.paper.import", "Scroll fonts · Drop a TTF / OTF file here");
		add("screen.ring_in_good_fortune.paper.invalid_font", "Use TTF / OTF under 24 MiB (up to 8 fonts)");
		add("screen.ring_in_good_fortune.paper.limit", "Limit: 256 characters, 24 lines");

		add("tooltip.ring_in_good_fortune.drawn", "Painted");
		add(RGFItems.BIG_FIRECRACKERS.get(), "Large Firecracker");
		add(RGFEntityTypes.BIG_FIRECRACKERS.get(), "Large Firecracker");
		add(RGFEntityTypes.FIREWORK_ROCKET.get(), "Firework Rocket");
		add(RGFBlocks.INCENSE_BURNER.get(), "Incense Burner");
		add(RGFBlocks.INCENSE.get(), "Incense");
		add("tooltip.ring_in_good_fortune.incense_lit", "Lit");
		add(CreativeTabLayout.ALL_TITLE_KEY, "All");
		add(CreativeTabLayout.SELECT_CATEGORY_KEY, "Select Category");
		add("creative.ring_in_good_fortune.filter.fireworks", "Fireworks");
		add("creative.ring_in_good_fortune.filter.food", "Food");
		add("creative.ring_in_good_fortune.filter.decoration", "Decor");
		add("creative.ring_in_good_fortune.filter.next_page", "Next filters");
		add("creative.ring_in_good_fortune.filter.previous_page", "Previous filters");
		add(CreativeTabLayout.OTHER_TITLE_KEY, "Other");
		add(RGFCreativeModeTabs.TITLE_KEY, "Ring in Good Fortune");

		add("item.ring_in_good_fortune.festival_guide.decorate", "New Year's Eve · The Kitchen God has blessed you. You can begin decorating.");
		add("item.ring_in_good_fortune.festival_guide.offer", "Kitchen God Offering · Use Kitchen God Candy on a smoker.");
		add("item.ring_in_good_fortune.festival_guide.prepare", "New Year Preparations · Make and taste Laba porridge or Laba garlic.");
		add("jei.ring_in_good_fortune.world_waxing", "World Waxing & Unwaxing");
		add("jei.ring_in_good_fortune.world_waxing.unwax_hint", "Right-click placed item with any Axe");
		add("jei.ring_in_good_fortune.world_waxing.wax_hint", "Right-click placed item with Honeycomb");
		add("message.ring_in_good_fortune.offering.already_blessed", "You have already received the Kitchen God's blessing.");
		add("message.ring_in_good_fortune.offering.blessed", "The Kitchen God accepted your candy and blessed you. You can now begin decorating.");
		add("message.ring_in_good_fortune.offering.prepare_first", "Make and taste Laba porridge or Laba garlic before making an offering.");
		add(FirecrackerWaterproof.COATING_HINT, "Waxable");
		add(FirecrackerWaterproof.COATED_TOOLTIP, "Waxed");
	}
}
