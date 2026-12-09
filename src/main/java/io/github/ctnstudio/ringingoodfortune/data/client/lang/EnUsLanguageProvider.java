package io.github.ctnstudio.ringingoodfortune.data.client.lang;

import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;
import io.github.ctnstudio.ringingoodfortune.data.server.advancement.ModAdvancementProvider;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModCreativeModeTabs;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public final class EnUsLanguageProvider extends LanguageProvider {
    public EnUsLanguageProvider(PackOutput output) {
        super(output, RingInGoodFortune.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add(ModBlocks.FIRECRACKER.get(), "Small Firecracker");
        add(ModBlocks.WATER_FIRECRACKER.get(), "Water Mine Firecracker");
        add(ModBlocks.MATCH_CRACKER.get(), "Match Cracker");
        add(ModBlocks.TWO_STAGE_FIRECRACKER.get(), "Two-Stage Firecracker");
        add(FirecrackerWaterproof.COATED_TOOLTIP, "Waxed");
        add(FirecrackerWaterproof.FLOATING_TOOLTIP, "Floats on water");
        add(FirecrackerWaterproof.COATING_HINT, "Waxable");
        add("jei.ring_in_good_fortune.world_waxing", "World Waxing & Unwaxing");
        add("jei.ring_in_good_fortune.world_waxing.wax_hint", "Right-click placed entity with Honeycomb");
        add("jei.ring_in_good_fortune.world_waxing.unwax_hint", "Right-click placed entity with any Axe");
        add(ModBlocks.FESTIVAL_FIREWORK.get(), "Festival Firework");
        add(ModBlocks.BIG_FIREWORK.get(), "Big Firework");
        add(ModItems.IRON_BASIN.get(), "Iron Basin");
        add(ModBlocks.LIGHTER.get(), "Lighter");
        add(ModBlocks.FIRECRACKER_STRING.get(), "Hanging Firecrackers");
        add(ModBlocks.EXPLOSIVE_BAMBOO.get(), "Bamboo Firecracker");
        add(ModBlocks.FUSE.get(), "Fuse");
        add(ModBlocks.FAST_FUSE.get(), "Fast Fuse");
        add(ModBlocks.STRONG_FUSE.get(), "Strong Fuse");
        add(ModItems.SNAP_CRACKER.get(), "Snap Cracker");
        add(ModItems.SPARKLER.get(), "Sparkler");
        add(ModItems.FESTIVAL_GUIDE.get(), "Festival Guide");
        add(ModItems.LABA_PORRIDGE.get(), "Laba Porridge");
        add(ModItems.LABA_GARLIC.get(), "Laba Garlic");
        add(ModItems.KITCHEN_GOD_CANDY.get(), "Kitchen God Candy");
        add("item.ring_in_good_fortune.festival_guide.prepare", "New Year Preparations · Make and taste Laba porridge or Laba garlic.");
        add("item.ring_in_good_fortune.festival_guide.offer", "Kitchen God Offering · Use Kitchen God Candy on a smoker.");
        add("item.ring_in_good_fortune.festival_guide.decorate", "New Year's Eve · The Kitchen God has blessed you. You can begin decorating.");
        add("message.ring_in_good_fortune.offering.prepare_first", "Make and taste Laba porridge or Laba garlic before making an offering.");
        add("message.ring_in_good_fortune.offering.already_blessed", "You have already received the Kitchen God's blessing.");
        add("message.ring_in_good_fortune.offering.blessed", "The Kitchen God accepted your candy and blessed you. You can now begin decorating.");
        add(ModEntityTypes.THROWN_FIRECRACKER.get(), "Small Firecracker");
        add(ModEntityTypes.THROWN_SNAP_CRACKER.get(), "Snap Cracker");
        add(ModEntityTypes.FESTIVAL_FIREWORK.get(), "Festival Firework");
        add(ModEntityTypes.TWO_STAGE_FIRECRACKER.get(), "Two-Stage Firecracker");
        add(ModEntityTypes.FIRECRACKER_STRING.get(), "Hanging Firecrackers");
        add(ModEntityTypes.EXPLOSIVE_BAMBOO.get(), "Bamboo Firecracker");
        add(ModEntityTypes.RIDEABLE_FIREWORK.get(), "Big Firework");
        add(ModEntityTypes.FLYING_BASIN.get(), "Iron Basin");
        add(ModEntityTypes.PHYSICS_ITEM.get(), "Physics Item");
        add(ModEntityTypes.NIAN_BEAST.get(), "Nian Beast");
        add(ModEntityTypes.CAISHEN.get(), "Caishen");
        add(ModEntityTypes.FESTIVAL_CHILD.get(), "Festival Child");
        ModItems.PLANNED_ITEMS.forEach(item -> add(item.item(), item.englishName()));
        add(FlyingBasinEntity.BUCKET_NAME_KEY, "Iron Bucket");
        add(ModAdvancementProvider.titleKey("root"), "Ring in Good Fortune");
        add(ModAdvancementProvider.descriptionKey("root"), "Obtain festive fireworks, Laba porridge, or Laba garlic");
        add(ModAdvancementProvider.titleKey("laba_prep"), "New Year Preparations");
        add(ModAdvancementProvider.descriptionKey("laba_prep"), "Make and taste Laba porridge or Laba garlic");
        add(ModAdvancementProvider.titleKey("kitchen_god_blessing"), "The Kitchen God's Blessing");
        add(ModAdvancementProvider.descriptionKey("kitchen_god_blessing"), "Use Kitchen God Candy on a smoker to make an offering");
        add(ModAdvancementProvider.titleKey("snap_pop"), "Snap and Pop");
        add(ModAdvancementProvider.descriptionKey("snap_pop"), "Throw a snap cracker and pop it on impact");
        add(ModAdvancementProvider.titleKey("sparkler_night"), "Sparkler Night");
        add(ModAdvancementProvider.descriptionKey("sparkler_night"), "Ignite a sparkler in your hand");
        add(ModAdvancementProvider.titleKey("bow_shot"), "Firecracker Archer");
        add(ModAdvancementProvider.descriptionKey("bow_shot"), "Launch a firecracker or snap cracker from your offhand with a bow");
        add(ModAdvancementProvider.titleKey("blast_fishing"), "Blast Fishing");
        add(ModAdvancementProvider.descriptionKey("blast_fishing"), "Shock fish with an underwater firecracker blast");
        add(ModAdvancementProvider.titleKey("chest_prank"), "Jack-in-the-Chest");
        add(ModAdvancementProvider.descriptionKey("chest_prank"), "Detonate a lit firecracker inside a container");
        add(ModAdvancementProvider.titleKey("sky_rider"), "Sky Rider");
        add(ModAdvancementProvider.descriptionKey("sky_rider"), "Ride a big firework all the way to its summit burst");
        add(ModAdvancementProvider.titleKey("basin_head"), "Basin on the Head");
        add(ModAdvancementProvider.descriptionKey("basin_head"), "Get a flying iron basin or bucket slapped right onto a player's head");
        add(ModCreativeModeTabs.TITLE_KEY, "Ring in Good Fortune");
        add(ModCreativeModeTabs.FESTIVITIES_TITLE_KEY, "Festive Supplies");
        add(ModCreativeModeTabs.FIRECRACKERS_TITLE_KEY, "Firecrackers");
        add(CreativeTabLayout.ALL_TITLE_KEY, "All");
        add(CreativeTabLayout.OTHER_TITLE_KEY, "Other");
        add(CreativeTabLayout.SELECT_CATEGORY_KEY, "Select Category");
        add("creative.ring_in_good_fortune.filter.firecrackers", "Firecrackers");
        add("creative.ring_in_good_fortune.filter.fireworks", "Fireworks");
        add("creative.ring_in_good_fortune.filter.waxable", "Waxable");
        add("creative.ring_in_good_fortune.filter.unwaxable", "Unwaxable");
        add("creative.ring_in_good_fortune.filter.firecrackers.short", "Cr");
        add("creative.ring_in_good_fortune.filter.fireworks.short", "Fw");
        add("creative.ring_in_good_fortune.filter.waxable.short", "Wax");
        add("creative.ring_in_good_fortune.filter.unwaxable.short", "Off");
        add("creative.ring_in_good_fortune.filter.previous_page", "Previous filters");
        add("creative.ring_in_good_fortune.filter.next_page", "Next filters");
        add("creative.ring_in_good_fortune.filter.previous_items", "Previous items");
        add("creative.ring_in_good_fortune.filter.next_items", "Next items");
    }
}
