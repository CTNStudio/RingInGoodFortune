package io.github.ctnstudio.ringingoodfortune.events.client;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.client.effect.firecracker.FirecrackerEffects;
import io.github.ctnstudio.ringingoodfortune.client.render.blockentity.FirecrackerBlockEntityRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.entity.FestivalFireworkRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.entity.FlyingBasinRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.entity.RideableFireworkRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.entity.ThrownFirecrackerRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.hud.BasinOverlay;
import io.github.ctnstudio.ringingoodfortune.client.render.item.FirecrackerFuseBar;
import io.github.ctnstudio.ringingoodfortune.client.render.trajectory.FirecrackerTrajectoryPreview;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;
import io.github.ctnstudio.ringingoodfortune.events.FirecrackerWorldEvents;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlockEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.IItemDecorator;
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
    }

    @SubscribeEvent
    public static void renderTrajectory(RenderLevelStageEvent event) {
        FirecrackerTrajectoryPreview.render(event);
    }

    @SubscribeEvent
    public static void registerPayload(RegisterPayloadHandlersEvent event) {
        FirecrackerBurstPayload.register(event,
                (payload, context) -> FirecrackerEffects.burst(context.player().level(), payload.position()));
    }

    @SubscribeEvent
    public static void registerDecorations(RegisterItemDecorationsEvent event) {
        IItemDecorator fuseBar = (graphics, font, stack, itemX, itemY) -> {
            FirecrackerFuseBar.draw(graphics, stack, itemX + 2, itemY + 13);
            return false;
        };
        event.register(ModItems.FIRECRACKER.get(), fuseBar);
        event.register(ModItems.SPARKLER.get(), fuseBar);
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
        event.registerEntityRenderer(ModEntityTypes.THROWN_SNAP_CRACKER.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.FESTIVAL_FIREWORK.get(), FestivalFireworkRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.RIDEABLE_FIREWORK.get(), RideableFireworkRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.FLYING_BASIN.get(), FlyingBasinRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.FIRECRACKER.get(),
                context -> new FirecrackerBlockEntityRenderer());
    }
}
