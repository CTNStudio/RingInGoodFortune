package top.ctnstudio.ringingoodfortune.events;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.gameplay.festival.FestivalProgress;
import top.ctnstudio.ringingoodfortune.registry.RGFCriteriaTriggers;
import top.ctnstudio.ringingoodfortune.registry.RGFItems;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
public final class FestivalOfferingEvents {
	private static final int BLESSING_DURATION_TICKS = 200;

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void offerKitchenGodCandy(PlayerInteractEvent.RightClickBlock event) {
		if (event.getEntity().isSpectator() || !event.getItemStack().is(RGFItems.KITCHEN_GOD_CANDY.get())
				|| !event.getLevel().getBlockState(event.getPos()).is(Blocks.SMOKER)) {
			return;
		}

		event.setCancellationResult(event.getLevel().isClientSide()
				? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER);
		event.setCanceled(true);
		if (!(event.getEntity() instanceof ServerPlayer player)) {
			return;
		}

		if (FestivalProgress.hasCompleted(player, FestivalProgress.KITCHEN_GOD_BLESSING)) {
			player.sendOverlayMessage(Component.translatable("message.ring_in_good_fortune.offering.already_blessed"));
			return;
		}
		if (!FestivalProgress.hasCompleted(player, FestivalProgress.LABA_PREP)) {
			player.sendOverlayMessage(Component.translatable("message.ring_in_good_fortune.offering.prepare_first"));
			return;
		}

		RGFCriteriaTriggers.KITCHEN_GOD_OFFERING.get().trigger(player);
		if (FestivalProgress.hasCompleted(player, FestivalProgress.KITCHEN_GOD_BLESSING)) {
			if (!player.getAbilities().instabuild) {
				event.getItemStack().shrink(1);
			}
			player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, BLESSING_DURATION_TICKS));
			player.sendOverlayMessage(Component.translatable("message.ring_in_good_fortune.offering.blessed"));
		}
	}
}
