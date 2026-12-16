package top.ctnstudio.yearecho.common.item.festival;

import top.ctnstudio.yearecho.events.FirecrackerPayloadEvents;
import net.minecraftforge.network.PacketDistributor;
import java.util.List;
import top.ctnstudio.yearecho.network.clientbound.GuidePayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.yearecho.common.gameplay.festival.FestivalProgress;

public final class FestivalGuideItem extends Item {
	public static final List<String> PAGES = List.of("prepare", "offer", "decorate", "ward", "feast", "visit", "finale", "reunion");

	public FestivalGuideItem(Properties properties) {
		super(properties);
	}

	@Override
	public @NotNull InteractionResultHolder<ItemStack> use(
			@NotNull Level level,
			@NotNull Player player,
			@NotNull InteractionHand hand) {
		if (player instanceof ServerPlayer serverPlayer) {
			var guide = new GuidePayload(PAGES.indexOf(FestivalProgress.guidePage(serverPlayer)));
			FirecrackerPayloadEvents.CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer), guide);
		}
		return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
	}
}
