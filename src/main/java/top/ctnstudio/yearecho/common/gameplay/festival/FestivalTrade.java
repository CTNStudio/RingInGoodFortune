package top.ctnstudio.yearecho.common.gameplay.festival;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import top.ctnstudio.yearecho.registry.YearEchoItems;

public final class FestivalTrade {
	public static final String DISCOUNT_UNTIL = "yearecho_visit_until";
	private static final int EXCHANGE_RATE = 8;

	public static void open(ServerPlayer player) {
		if (player.isSpectator() || !player.isAlive()) return;
		// MerchantMenu casts its merchant to Entity on shift-click. Keep this vendor local to the menu.
		Villager merchant = new Villager(EntityType.VILLAGER, player.level()) {
			@Override
			public void notifyTrade(MerchantOffer offer) {
				// Reversible currency exchange must not award villager XP or trigger villager trades.
				offer.increaseUses();
			}

			@Override
			public boolean showProgressBar() {
				return false;
			}

			@Override
			public boolean canRestock() {
				return false;
			}
		};
		merchant.setPos(player.getX(), player.getY(), player.getZ());
		MerchantOffers offers = merchant.getOffers();
		offers.clear();
		Item coin = YearEchoItems.COPPER_COIN.get();
		Item sycee = YearEchoItems.GOLD_INGOT_SYCEE.get();
		boolean discount = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG)
				.getLong(DISCOUNT_UNTIL) > player.level().getGameTime();
		offer(offers, coin, EXCHANGE_RATE, sycee, 1, false);
		offer(offers, sycee, 1, coin, EXCHANGE_RATE, false);
		offer(offers, coin, 2, YearEchoItems.RED_ENVELOPE.get(), 1, discount);
		offer(offers, coin, 3, YearEchoItems.CANDY.get(), 4, discount);
		offer(offers, coin, 4, YearEchoItems.FIREWORK_SPARKLER.get(), 1, discount);
		offer(offers, sycee, 2, YearEchoItems.FIREWORK_TUBE_LARGE.get(), 1, discount);
		merchant.setTradingPlayer(player);
		merchant.openTradingScreen(player, Component.translatable("screen.yearecho.festival_trade"), 0);
	}

	private static void offer(MerchantOffers offers, Item currency, int price, Item item, int count, boolean discount) {
		MerchantOffer offer = new MerchantOffer(new ItemCost(currency, price), new ItemStack(item, count), 64, 0, 0);
		if (discount) offer.setSpecialPriceDiff(-1);
		offers.add(offer);
	}
}
