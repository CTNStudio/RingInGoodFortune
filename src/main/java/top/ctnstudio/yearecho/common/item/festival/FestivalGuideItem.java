package top.ctnstudio.yearecho.common.item.festival;

import net.neoforged.neoforge.network.PacketDistributor;
import java.util.List;
import top.ctnstudio.yearecho.network.clientbound.GuidePayload;
import top.ctnstudio.yearecho.common.gameplay.festival.FestivalProgress;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public final class FestivalGuideItem extends Item {
	public static final List<String> PAGES = List.of("prepare", "offer", "decorate", "ward", "feast", "visit", "finale", "reunion");

	public FestivalGuideItem(Properties properties) {
		super(properties);
	}

	@Override
	public @NotNull InteractionResult use(
			@NotNull Level level,
			@NotNull Player player,
			@NotNull InteractionHand hand) {
		if (player instanceof ServerPlayer serverPlayer) {
			var guide = new GuidePayload(PAGES.indexOf(FestivalProgress.guidePage(serverPlayer)));
			PacketDistributor.sendToPlayer(serverPlayer, guide);
		}
		return InteractionResult.SUCCESS;
	}
}
