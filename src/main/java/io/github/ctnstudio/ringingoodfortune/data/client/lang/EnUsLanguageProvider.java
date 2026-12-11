package io.github.ctnstudio.ringingoodfortune.data.client.lang;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;
import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.data.server.advancement.ModAdvancementProvider;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModCreativeModeTabs;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public final class EnUsLanguageProvider extends LanguageProvider {
	public EnUsLanguageProvider(PackOutput output) {
		super(output, RingInGoodFortune.MOD_ID, "en_us");
	}

	@Override
	protected void addTranslations() {
		add(ModBlocks.BIG_FIREWORK.get(), "Big Firework");
		add(ModBlocks.BIG_RED_CRACKER.get(), "Big Red Firecrackers");
		add(ModBlocks.CAISHEN_PRINT.get(), "Caishen Door Print");
		add(ModBlocks.CAISHEN_STATUE.get(), "Caishen Statue");
		add(ModBlocks.COUPLET_BANNER.get(), "Spring Couplet Banner");
		add(ModBlocks.COUPLET_LOWER.get(), "Lower Spring Couplet");
		add(ModBlocks.COUPLET_UPPER.get(), "Upper Spring Couplet");
		add(ModBlocks.EXPLOSIVE_BAMBOO.get(), "Bamboo Firecracker");
		add(ModBlocks.FAST_FUSE.get(), "Fast Fuse");
		add(ModBlocks.FESTIVAL_FIREWORK.get(), "Festival Firework");
		add(ModBlocks.FESTIVAL_LANTERN.get(), "Festival Lantern");
		add(ModBlocks.FIRECRACKER.get(), "Small Firecracker");
		add(ModBlocks.FIRECRACKER_STRING.get(), "Hanging Firecrackers");
		add(ModBlocks.FU.get(), "Upright Fu");
		add(ModBlocks.FUSE.get(), "Fuse");
		add(ModBlocks.GUZHENG_STAND.get(), "Guzheng Stand");
		add(ModBlocks.INVERTED_FU.get(), "Inverted Fu");
		add(ModBlocks.KITCHEN_GOD_ALTAR.get(), "Kitchen God Altar");
		add(ModBlocks.LIGHTER.get(), "Lighter");
		add(ModBlocks.MATCH_CRACKER.get(), "Match Cracker");
		add(ModBlocks.PAPER_CUT.get(), "Paper Window Cutout");
		add(ModBlocks.POON_CHOI.get(), "Poon Choi");
		add(ModBlocks.QIN_QIONG_PRINT.get(), "Qin Qiong Door Print");
		add(ModBlocks.RED_LANTERN.get(), "Red Lantern");
		add(ModBlocks.RICE_CAKE.get(), "Rice Cake");
		add(ModBlocks.STRONG_FUSE.get(), "Strong Fuse");
		add(ModBlocks.TWO_STAGE_FIRECRACKER.get(), "Two-Stage Firecracker");
		add(ModBlocks.WATER_FIRECRACKER.get(), "Water Mine Firecracker");
		add(ModBlocks.WHOLE_FISH.get(), "Whole Fish");
		add(ModBlocks.YUCHI_GONG_PRINT.get(), "Yuchi Gong Door Print");
		add(ModBlocks.ZHONG_KUI_PRINT.get(), "Zhong Kui Door Print");

		add(ModItems.BAODING_BRAISED_CHICKEN.get(), "Baoding Braised Chicken");
		add(ModItems.BEIJING_SAUCE_PORK.get(), "Beijing-Style Shredded Pork");
		add(ModItems.BRAISED_LIONS_HEAD.get(), "Braised Lion's Head Meatballs");
		add(ModItems.CANDIED_SWEET_POTATO.get(), "Candied Sweet Potatoes");
		add(ModItems.CANDY.get(), "Candy");
		add(ModItems.COPPER_COIN.get(), "Copper Coin");
		add(ModItems.CRISPY_PORK.get(), "Crispy Pork");
		add(ModItems.DUMPLING.get(), "Dumpling");
		add(ModItems.FESTIVAL_GUIDE.get(), "Festival Guide");
		add(ModItems.GINGER_COLA.get(), "Ginger Cola");
		add(ModItems.GOLD_INGOT_SYCEE.get(), "Gold Sycee");
		add(ModItems.GRANDMAS_PICKLED_GREENS.get(), "Grandma's Pickled Greens");
		add(ModItems.GUZHENG.get(), "Guzheng");
		add(ModItems.IRON_BASIN.get(), "Iron Basin");
		add(ModItems.JIANFU_PORK.get(), "Jianfu Pork");
		add(ModItems.KITCHEN_GOD_CANDY.get(), "Kitchen God Candy");
		add(ModItems.LABA_GARLIC.get(), "Laba Garlic");
		add(ModItems.LABA_PORRIDGE.get(), "Laba Porridge");
		add(ModItems.LANGFANG_PORK_GARLIC_SCAPES.get(), "Langfang Pork with Garlic Scapes");
		add(ModItems.LION_DANCE_TOKEN.get(), "Lion Dance Token");
		add(ModItems.LUCKY_MONEY.get(), "Lucky Money");
		add(ModItems.PINE_NUT_CORN.get(), "Corn with Pine Nuts");
		add(ModItems.RED_DATE.get(), "Red Date");
		add(ModItems.RED_ENVELOPE.get(), "New Year Red Envelope");
		add(ModItems.RED_PAPER.get(), "Red Paper");
		add(ModItems.ROAST_CHICKEN.get(), "Roast Chicken");
		add(ModItems.SHEET_MUSIC.get(), "Sheet Music");
		add(ModItems.SNAP_CRACKER.get(), "Snap Cracker");
		add(ModItems.SPARKLER.get(), "Sparkler");
		add(ModItems.TANGYUAN.get(), "Tangyuan");
		add(ModItems.WRITING_BRUSH.get(), "Writing Brush");
		add(ModItems.YUANXIAO.get(), "Yuanxiao");

		add(ModEntityTypes.CAISHEN.get(), "Caishen");
		add(ModEntityTypes.EXPLOSIVE_BAMBOO.get(), "Bamboo Firecracker");
		add(ModEntityTypes.FESTIVAL_CHILD.get(), "Festival Child");
		add(ModEntityTypes.FESTIVAL_FIREWORK.get(), "Festival Firework");
		add(ModEntityTypes.THROWN_FIRECRACKER.get(), "Small Firecracker");
		add(ModEntityTypes.FIRECRACKER_STRING.get(), "Hanging Firecrackers");
		add(ModEntityTypes.FLYING_BASIN.get(), "Iron Basin");
		add(FlyingBasinEntity.BUCKET_NAME_KEY, "Iron Bucket");
		add(ModEntityTypes.NIAN_BEAST.get(), "Nian Beast");
		add(ModEntityTypes.PHYSICS_ITEM.get(), "Physics Item");
		add(ModEntityTypes.RIDEABLE_FIREWORK.get(), "Big Firework");
		add(ModEntityTypes.THROWN_SNAP_CRACKER.get(), "Snap Cracker");
		add(ModEntityTypes.TWO_STAGE_FIRECRACKER.get(), "Two-Stage Firecracker");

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

		add(CreativeTabLayout.ALL_TITLE_KEY, "All");
		add(ModCreativeModeTabs.FESTIVITIES_TITLE_KEY, "Festive Supplies");
		add(CreativeTabLayout.SELECT_CATEGORY_KEY, "Select Category");
		add("creative.ring_in_good_fortune.filter.firecrackers", "Firecrackers");
		add("creative.ring_in_good_fortune.filter.firecrackers.short", "Cr");
		add("creative.ring_in_good_fortune.filter.fireworks", "Fireworks");
		add("creative.ring_in_good_fortune.filter.fireworks.short", "Fw");
		add("creative.ring_in_good_fortune.filter.next_items", "Next items");
		add("creative.ring_in_good_fortune.filter.next_page", "Next filters");
		add("creative.ring_in_good_fortune.filter.previous_items", "Previous items");
		add("creative.ring_in_good_fortune.filter.previous_page", "Previous filters");
		add("creative.ring_in_good_fortune.filter.unwaxable", "Unwaxable");
		add("creative.ring_in_good_fortune.filter.unwaxable.short", "Off");
		add("creative.ring_in_good_fortune.filter.waxable", "Waxable");
		add("creative.ring_in_good_fortune.filter.waxable.short", "Wax");
		add(ModCreativeModeTabs.FIRECRACKERS_TITLE_KEY, "Firecrackers");
		add(CreativeTabLayout.OTHER_TITLE_KEY, "Other");
		add(ModCreativeModeTabs.TITLE_KEY, "Ring in Good Fortune");

		add("item.ring_in_good_fortune.festival_guide.decorate", "New Year's Eve · The Kitchen God has blessed you. You can begin decorating.");
		add("item.ring_in_good_fortune.festival_guide.offer", "Kitchen God Offering · Use Kitchen God Candy on a smoker.");
		add("item.ring_in_good_fortune.festival_guide.prepare", "New Year Preparations · Make and taste Laba porridge or Laba garlic.");
		add("jei.ring_in_good_fortune.world_waxing", "World Waxing & Unwaxing");
		add("jei.ring_in_good_fortune.world_waxing.unwax_hint", "Right-click placed entity with any Axe");
		add("jei.ring_in_good_fortune.world_waxing.wax_hint", "Right-click placed entity with Honeycomb");
		add("message.ring_in_good_fortune.offering.already_blessed", "You have already received the Kitchen God's blessing.");
		add("message.ring_in_good_fortune.offering.blessed", "The Kitchen God accepted your candy and blessed you. You can now begin decorating.");
		add("message.ring_in_good_fortune.offering.prepare_first", "Make and taste Laba porridge or Laba garlic before making an offering.");
		add(FirecrackerWaterproof.COATING_HINT, "Waxable");
		add(FirecrackerWaterproof.FLOATING_TOOLTIP, "Floats on water");
		add(FirecrackerWaterproof.COATED_TOOLTIP, "Waxed");
	}
}
