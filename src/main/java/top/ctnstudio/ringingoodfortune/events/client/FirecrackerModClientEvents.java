package top.ctnstudio.ringingoodfortune.events.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.client.render.blockentity.FuseWireBlockEntityRenderer;
import top.ctnstudio.ringingoodfortune.client.render.entity.*;
import top.ctnstudio.ringingoodfortune.client.render.geo.FirecrackerBlockGeoRenderer;
import top.ctnstudio.ringingoodfortune.client.render.geo.GeoPropBlockRenderer;
import top.ctnstudio.ringingoodfortune.client.render.hud.BasinOverlay;
import top.ctnstudio.ringingoodfortune.client.render.item.FirecrackerFuseBar;
import top.ctnstudio.ringingoodfortune.client.render.item.SparklerLitProperty;
import top.ctnstudio.ringingoodfortune.client.effect.firecracker.FirecrackerEffects;
import top.ctnstudio.ringingoodfortune.client.effect.firework.FireworkEffects;
import top.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock.Kind;
import top.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload;
import top.ctnstudio.ringingoodfortune.network.clientbound.FireworkBurstPayload;
import top.ctnstudio.ringingoodfortune.network.clientbound.TwoStageBurstPayload;
import top.ctnstudio.ringingoodfortune.registry.RGFBlockEntityTypes;
import top.ctnstudio.ringingoodfortune.registry.RGFEntityTypes;
import top.ctnstudio.ringingoodfortune.registry.RGFItems;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, value = Dist.CLIENT)
public final class FirecrackerModClientEvents {
	@SubscribeEvent
	public static void registerItemModelProperties(RegisterRangeSelectItemModelPropertyEvent event) {
		event.register(SparklerLitProperty.ID, SparklerLitProperty.MAP_CODEC);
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
		event.register(RGFItems.FIRECRACKER.get(), fuseBar);
		event.register(RGFItems.WATER_FIRECRACKER.get(), fuseBar);
		event.register(RGFItems.MATCH_CRACKER.get(), fuseBar);
		event.register(RGFItems.SPARKLER.get(), fuseBar);
	}

	@SubscribeEvent
	public static void registerGuiLayers(RegisterGuiLayersEvent event) {
		event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS,
				RingInGoodFortune.id("basin_overlay"),
				BasinOverlay::render);
	}

	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(RGFEntityTypes.THROWN_FIRECRACKER.get(), ThrownFirecrackerRenderer::new);
		event.registerEntityRenderer(RGFEntityTypes.THROWN_SNAP_CRACKER.get(), ThrownSnapCrackerRenderer::new);
		event.registerEntityRenderer(RGFEntityTypes.FESTIVAL_FIREWORK.get(), FestivalFireworkRenderer::new);
		event.registerEntityRenderer(RGFEntityTypes.TWO_STAGE_FIRECRACKER.get(), TwoStageFirecrackerRenderer::new);
		event.registerEntityRenderer(RGFEntityTypes.FIRECRACKER_STRING.get(),
				context -> new SimpleFireworkRenderer(context, Kind.FIRECRACKER_STRING));
		event.registerEntityRenderer(RGFEntityTypes.EXPLOSIVE_BAMBOO.get(),
				context -> new SimpleFireworkRenderer(context, Kind.EXPLOSIVE_BAMBOO));
		event.registerEntityRenderer(RGFEntityTypes.RIDEABLE_FIREWORK.get(), RideableFireworkRenderer::new);
		event.registerEntityRenderer(RGFEntityTypes.FLYING_BASIN.get(), FlyingBasinRenderer::new);
		event.registerEntityRenderer(RGFEntityTypes.PHYSICS_ITEM.get(), PhysicsItemRenderer::new);
		event.registerBlockEntityRenderer(RGFBlockEntityTypes.FIRECRACKER.get(), FirecrackerBlockGeoRenderer::new);
		event.registerBlockEntityRenderer(RGFBlockEntityTypes.GEO_PROP.get(), GeoPropBlockRenderer::new);
		event.registerBlockEntityRenderer(RGFBlockEntityTypes.FUSE_WIRE.get(), FuseWireBlockEntityRenderer::new);
	}
}
