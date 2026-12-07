package io.github.ctnstudio.ringingoodfortune.events.client;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.client.effect.firecracker.FirecrackerEffects;
import io.github.ctnstudio.ringingoodfortune.client.render.blockentity.FirecrackerBlockEntityRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.item.FirecrackerFuseBar;
import io.github.ctnstudio.ringingoodfortune.client.render.trajectory.FirecrackerTrajectoryPreview;
import io.github.ctnstudio.ringingoodfortune.events.FirecrackerWorldEvents;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlockEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, value = Dist.CLIENT)
public class FirecrackerClientEvents {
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
        event.register(ModItems.FIRECRACKER.get(), (graphics, font, stack, x, y) -> {
            FirecrackerFuseBar.draw(graphics, stack, x + 2, y + 13);
            return false;
        });
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntityTypes.THROWN_FIRECRACKER.get(), ThrownItemRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.FIRECRACKER.get(),
                context -> new FirecrackerBlockEntityRenderer());
    }
}
