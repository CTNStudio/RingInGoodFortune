package io.github.ctnstudio.ringingoodfortune.events.client;

import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.client.effect.firecracker.FirecrackerEffects;
import io.github.ctnstudio.ringingoodfortune.client.effect.firework.FireworkEffects;
import io.github.ctnstudio.ringingoodfortune.client.render.blockentity.FirecrackerBlockEntityRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.entity.FestivalFireworkRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.entity.FlyingBasinRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.entity.RideableFireworkRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.entity.ThrownFirecrackerRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.entity.ThrownSnapCrackerRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.entity.TwoStageFirecrackerRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.hud.BasinOverlay;
import io.github.ctnstudio.ringingoodfortune.client.render.item.FirecrackerFuseBar;
import io.github.ctnstudio.ringingoodfortune.client.render.trajectory.FirecrackerTrajectoryPreview;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FireworkCarrierEntity;
import io.github.ctnstudio.ringingoodfortune.events.FirecrackerWorldEvents;
import io.github.ctnstudio.ringingoodfortune.events.FireworkAimEvents;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FireworkBurstPayload;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.TwoStageBurstPayload;
import io.github.ctnstudio.ringingoodfortune.network.serverbound.FireworkAimPayload;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlockEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, value = Dist.CLIENT)
public class FirecrackerClientEvents {
    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(
                ModItems.SPARKLER.get(),
                ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "lit"),
                (stack, level, entity, seed) -> SparklerItem.isLit(stack) ? 1.0F : 0.0F));
    }

    @SubscribeEvent
    public static void entityTick(EntityTickEvent.Post event) {
        FirecrackerWorldEvents.itemTicked(event);
        FirecrackerEffects.tickSparks(event.getEntity());
        FireworkEffects.tickTwoStageSparks(event.getEntity());
        FireworkEffects.tickDistantExhaust(event.getEntity());
    }

    @SubscribeEvent
    public static void confirmFireworkAim(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (!event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND || player == null) {
            return;
        }
        if (player.isShiftKeyDown() && minecraft.hitResult instanceof EntityHitResult hit
                && hit.getEntity() instanceof FireworkCarrierEntity firework && !firework.isIgnited()) {
            return;
        }
        if (FireworkAimEvents.takeClientSelection(player)) {
            event.setCanceled(true);
            event.setSwingHand(false);
            PacketDistributor.sendToServer(new FireworkAimPayload(player.getYRot(), player.getXRot()));
        }
    }

    @SubscribeEvent
    public static void renderTrajectory(RenderLevelStageEvent event) {
        FirecrackerTrajectoryPreview.render(event);
    }

    @SubscribeEvent
    public static void registerPayload(RegisterPayloadHandlersEvent event) {
        FirecrackerBurstPayload.register(event,
                (payload, context) -> FirecrackerEffects.burst(context.player().level(), payload.position()));
        FireworkBurstPayload.register(event, (payload, context) ->
                FireworkEffects.burst(context.player().level(), payload.position(), payload.large()));
        TwoStageBurstPayload.register(event, (payload, context) ->
                FireworkEffects.twoStageBurst(context.player().level(), payload.position(), payload.aerial()));
        FireworkAimPayload.register(event);
    }

    @SubscribeEvent
    public static void registerDecorations(RegisterItemDecorationsEvent event) {
        IItemDecorator fuseBar = (graphics, font, stack, itemX, itemY) -> {
            FirecrackerFuseBar.draw(graphics, stack, itemX + 2, itemY + 13);
            return false;
        };
        event.register(ModItems.FIRECRACKER.get(), fuseBar);
        event.register(ModItems.WATER_FIRECRACKER.get(), fuseBar);
        event.register(ModItems.SPARKLER.get(), fuseBar);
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
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS,
                ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "basin_overlay"),
                BasinOverlay::render);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntityTypes.THROWN_FIRECRACKER.get(), ThrownFirecrackerRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.THROWN_SNAP_CRACKER.get(), ThrownSnapCrackerRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.FESTIVAL_FIREWORK.get(), FestivalFireworkRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.TWO_STAGE_FIRECRACKER.get(), TwoStageFirecrackerRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.RIDEABLE_FIREWORK.get(), RideableFireworkRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.FLYING_BASIN.get(), FlyingBasinRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.FIRECRACKER.get(),
                context -> new FirecrackerBlockEntityRenderer());
    }
}
