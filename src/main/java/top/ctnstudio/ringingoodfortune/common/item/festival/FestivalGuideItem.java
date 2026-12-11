package top.ctnstudio.ringingoodfortune.common.item.festival;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.common.gameplay.festival.FestivalProgress;

public final class FestivalGuideItem extends Item {
	public FestivalGuideItem(Properties properties) {
		super(properties);
	}

	@Override
	public @NotNull InteractionResultHolder<ItemStack> use(
			@NotNull Level level,
			@NotNull Player player,
			@NotNull InteractionHand hand) {
		if (player instanceof ServerPlayer serverPlayer) {
			Component hint;
			if (FestivalProgress.hasCompleted(serverPlayer, FestivalProgress.KITCHEN_GOD_BLESSING)) {
				hint = Component.translatable("item.ring_in_good_fortune.festival_guide.decorate");
			} else if (FestivalProgress.hasCompleted(serverPlayer, FestivalProgress.LABA_PREP)) {
				hint = Component.translatable("item.ring_in_good_fortune.festival_guide.offer");
			} else {
				hint = Component.translatable("item.ring_in_good_fortune.festival_guide.prepare");
			}
			player.displayClientMessage(hint, false);
		}
		return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
	}
}
