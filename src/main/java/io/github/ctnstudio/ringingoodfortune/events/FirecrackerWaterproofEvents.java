package io.github.ctnstudio.ringingoodfortune.events;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
public final class FirecrackerWaterproofEvents {
    private FirecrackerWaterproofEvents() {}

    @SubscribeEvent
    public static void coatHeldFirework(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        ItemStack target = event.getItemStack();
        InteractionHand other = event.getHand() == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack honeycomb = player.getItemInHand(other);
        if (!player.isShiftKeyDown() || player.isSpectator()
                || !honeycomb.is(Items.HONEYCOMB) || !FirecrackerWaterproof.canCoat(target)) {
            return;
        }
        event.setCanceled(true);
        boolean changed = !FirecrackerWaterproof.isWaterproof(target)
                && (event.getLevel().isClientSide() || FirecrackerWaterproof.coat(player, target, honeycomb));
        event.setCancellationResult(changed ? InteractionResult.sidedSuccess(event.getLevel().isClientSide())
                : InteractionResult.PASS);
    }
}
