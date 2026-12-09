package io.github.ctnstudio.ringingoodfortune.events.client;

import io.github.ctnstudio.ringingoodfortune.common.recipe.FireworkInheritanceRecipe;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.component.Fireworks;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.client.effect.firecracker.FirecrackerEffects;
import io.github.ctnstudio.ringingoodfortune.client.effect.firework.FireworkEffects;
import io.github.ctnstudio.ringingoodfortune.client.render.blockentity.FuseWireBlockEntityRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.entity.FestivalFireworkRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.entity.FlyingBasinRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.entity.PhysicsItemRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.entity.RideableFireworkRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.entity.ThrownFirecrackerRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.entity.ThrownSnapCrackerRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.entity.TwoStageFirecrackerRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.entity.SimpleFireworkRenderer;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock.Kind;
import io.github.ctnstudio.ringingoodfortune.client.render.geo.FirecrackerBlockGeoRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.geo.GeoPropBlockRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.hud.BasinOverlay;
import io.github.ctnstudio.ringingoodfortune.client.render.item.FirecrackerFuseBar;
import io.github.ctnstudio.ringingoodfortune.client.render.placement.PropPlacementPreview;
import io.github.ctnstudio.ringingoodfortune.client.render.trajectory.FirecrackerTrajectoryPreview;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;
import io.github.ctnstudio.ringingoodfortune.events.FirecrackerWorldEvents;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FireworkBurstPayload;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.TwoStageBurstPayload;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlockEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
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
    public static void clearPlacementPreview(ClientPlayerNetworkEvent.LoggingOut event) {
        PropPlacementPreview.clear();
    }

    @SubscribeEvent
    public static void renderPreviews(RenderLevelStageEvent event) {
        PropPlacementPreview.render(event);
        FirecrackerTrajectoryPreview.render(event);
    }

    @SubscribeEvent
    public static void registerPayload(RegisterPayloadHandlersEvent event) {
        FirecrackerBurstPayload.register(event, (payload, context) ->
                FirecrackerEffects.burst(context.player().level(), payload.position(), payload.style()));
        FireworkBurstPayload.register(event, (payload, context) ->
                FireworkEffects.burst(context.player().level(), payload.position(), payload.large(), payload.explosions()));
        TwoStageBurstPayload.register(event, (payload, context) ->
                FireworkEffects.twoStageBurst(context.player().level(), payload.position(), payload.aerial(), payload.explosions()));
    }

    @SubscribeEvent
    public static void registerDecorations(RegisterItemDecorationsEvent event) {
        IItemDecorator fuseBar = (graphics, font, stack, itemX, itemY) -> {
            FirecrackerFuseBar.draw(graphics, stack, itemX + 2, itemY + 13);
            return false;
        };
        event.register(ModItems.FIRECRACKER.get(), fuseBar);
        event.register(ModItems.WATER_FIRECRACKER.get(), fuseBar);
        event.register(ModItems.MATCH_CRACKER.get(), fuseBar);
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
        if (FireworkInheritanceRecipe.isInheritableFirework(stack)) {
            Fireworks fireworks = stack.get(DataComponents.FIREWORKS);
            if (fireworks != null) {
                fireworks.addToTooltip(event.getContext(), event.getToolTip()::add, event.getFlags());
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
        event.registerEntityRenderer(ModEntityTypes.FIRECRACKER_STRING.get(),
                context -> new SimpleFireworkRenderer(context, Kind.FIRECRACKER_STRING));
        event.registerEntityRenderer(ModEntityTypes.EXPLOSIVE_BAMBOO.get(),
                context -> new SimpleFireworkRenderer(context, Kind.EXPLOSIVE_BAMBOO));
        event.registerEntityRenderer(ModEntityTypes.RIDEABLE_FIREWORK.get(), RideableFireworkRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.FLYING_BASIN.get(), FlyingBasinRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.PHYSICS_ITEM.get(), PhysicsItemRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.NIAN_BEAST.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.CAISHEN.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.FESTIVAL_CHILD.get(), NoopRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.FIRECRACKER.get(), FirecrackerBlockGeoRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.GEO_PROP.get(), GeoPropBlockRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.FUSE_WIRE.get(), FuseWireBlockEntityRenderer::new);
    }
}
