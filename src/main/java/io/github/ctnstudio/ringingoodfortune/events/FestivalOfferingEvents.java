package io.github.ctnstudio.ringingoodfortune.events;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.festival.FestivalProgress;
import io.github.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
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

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
public final class FestivalOfferingEvents {
    private static final int BLESSING_DURATION_TICKS = 200;

    private FestivalOfferingEvents() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void offerKitchenGodCandy(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity().isSpectator() || !event.getItemStack().is(ModItems.KITCHEN_GOD_CANDY.get())
                || !event.getLevel().getBlockState(event.getPos()).is(Blocks.SMOKER)) {
            return;
        }

        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
        event.setCanceled(true);
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (FestivalProgress.hasCompleted(player, FestivalProgress.KITCHEN_GOD_BLESSING)) {
            player.displayClientMessage(Component.translatable("message.ring_in_good_fortune.offering.already_blessed"), true);
            return;
        }
        if (!FestivalProgress.hasCompleted(player, FestivalProgress.LABA_PREP)) {
            player.displayClientMessage(Component.translatable("message.ring_in_good_fortune.offering.prepare_first"), true);
            return;
        }

        ModCriteriaTriggers.KITCHEN_GOD_OFFERING.get().trigger(player);
        if (FestivalProgress.hasCompleted(player, FestivalProgress.KITCHEN_GOD_BLESSING)) {
            if (!player.getAbilities().instabuild) {
                event.getItemStack().shrink(1);
            }
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, BLESSING_DURATION_TICKS));
            player.displayClientMessage(Component.translatable("message.ring_in_good_fortune.offering.blessed"), true);
        }
    }
}
