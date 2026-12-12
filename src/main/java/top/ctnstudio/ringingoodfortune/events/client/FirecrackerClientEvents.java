package top.ctnstudio.ringingoodfortune.events.client;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.component.Fireworks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.client.effect.firecracker.FirecrackerEffects;
import top.ctnstudio.ringingoodfortune.client.effect.firework.FireworkEffects;
import top.ctnstudio.ringingoodfortune.client.render.placement.PropPlacementPreview;
import top.ctnstudio.ringingoodfortune.client.render.trajectory.FirecrackerTrajectoryPreview;
import top.ctnstudio.ringingoodfortune.common.recipe.FireworkInheritanceRecipe;
import top.ctnstudio.ringingoodfortune.events.FirecrackerWorldEvents;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, value = Dist.CLIENT)
public class FirecrackerClientEvents {
	@SubscribeEvent
	public static void entityTick(EntityTickEvent.Post event) {
		FirecrackerWorldEvents.itemTicked(event);
		FirecrackerEffects.tickSparks(event.getEntity());
		FireworkEffects.tickTwoStageSparks(event.getEntity());
		FireworkEffects.tickDistantExhaust(event.getEntity());
	}

	@SubscribeEvent
	public static void clearPlacementPreview(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
		PropPlacementPreview.clear();
	}

	@SubscribeEvent
	public static void renderPreviews(SubmitCustomGeometryEvent event) {
		PropPlacementPreview.render(event);
		FirecrackerTrajectoryPreview.render(event);
	}

	@SubscribeEvent
	public static void showWaterproofTooltip(ItemTooltipEvent event) {
		var stack = event.getItemStack();
		if (FirecrackerWaterproof.isFloating(stack)) {
			event.getToolTip().add(Component.translatable(FirecrackerWaterproof.FLOATING_TOOLTIP)
					.withStyle(ChatFormatting.AQUA));
		}
		if (FirecrackerWaterproof.canCoat(stack)) {
			if (FirecrackerWaterproof.hasCoating(stack)) {
				event.getToolTip().add(Component.translatable(FirecrackerWaterproof.COATED_TOOLTIP)
						.withStyle(ChatFormatting.AQUA));
			} else {
				event.getToolTip().add(Component.translatable(FirecrackerWaterproof.COATING_HINT)
						.withStyle(ChatFormatting.GRAY));
			}
		}
		if (FireworkInheritanceRecipe.isInheritableFirework(stack)) {
			Fireworks fireworks = stack.get(DataComponents.FIREWORKS);
			if (fireworks != null) {
				fireworks.addToTooltip(event.getContext(), event.getToolTip()::add, event.getFlags(), stack);
			}
		}
	}
}
