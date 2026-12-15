package top.ctnstudio.ringingoodfortune.events.client;

import top.ctnstudio.ringingoodfortune.client.decoration.HeldEffects;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.bus.api.EventPriority;
import top.ctnstudio.ringingoodfortune.client.decoration.SparklerModel;
import top.ctnstudio.ringingoodfortune.client.decoration.BasinHeadwear;
import net.minecraft.client.Minecraft;
import top.ctnstudio.ringingoodfortune.client.decoration.FixtureRenderer;
import top.ctnstudio.ringingoodfortune.client.decoration.SparklerHand;
import top.ctnstudio.ringingoodfortune.client.effect.IgnitionSparks;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import top.ctnstudio.ringingoodfortune.common.decoration.IncenseItem;
import top.ctnstudio.ringingoodfortune.common.decoration.PaperItem;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import top.ctnstudio.ringingoodfortune.client.decoration.PaperRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.component.Fireworks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.client.effect.firecracker.FirecrackerEffects;
import top.ctnstudio.ringingoodfortune.client.effect.firecracker.PaperDebris;
import top.ctnstudio.ringingoodfortune.client.effect.firecracker.PaperDebrisRenderer;
import top.ctnstudio.ringingoodfortune.client.effect.firework.FireworkEffects;
import top.ctnstudio.ringingoodfortune.client.render.blockentity.FuseWireBlockEntityRenderer;
import top.ctnstudio.ringingoodfortune.client.render.entity.*;
import top.ctnstudio.ringingoodfortune.client.render.geo.FirecrackerBlockGeoRenderer;
import top.ctnstudio.ringingoodfortune.client.render.geo.GeoPropBlockRenderer;
import top.ctnstudio.ringingoodfortune.client.render.hud.BasinOverlay;
import top.ctnstudio.ringingoodfortune.client.render.item.FirecrackerFuseBar;
import top.ctnstudio.ringingoodfortune.client.render.placement.PropPlacementPreview;
import top.ctnstudio.ringingoodfortune.client.render.granular.GranularPass;
import top.ctnstudio.ringingoodfortune.client.granular.GrainScreen;
import net.neoforged.neoforge.client.event.ScreenEvent;
import top.ctnstudio.ringingoodfortune.client.render.trajectory.FirecrackerTrajectoryPreview;
import top.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;
import top.ctnstudio.ringingoodfortune.registry.RGFItemTags;
import top.ctnstudio.ringingoodfortune.events.FirecrackerWorldEvents;
import top.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload;
import top.ctnstudio.ringingoodfortune.network.clientbound.FireworkBurstPayload;
import top.ctnstudio.ringingoodfortune.network.clientbound.TwoStageBurstPayload;
import top.ctnstudio.ringingoodfortune.registry.RGFBlockEntityTypes;
import top.ctnstudio.ringingoodfortune.registry.RGFEntityTypes;
import top.ctnstudio.ringingoodfortune.registry.RGFItems;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, value = Dist.CLIENT)
public class FirecrackerClientEvents {
	@SubscribeEvent
	public static void addGrainOptions(ScreenEvent.Init.Post event) {
		GrainScreen.addShortcut(event);
	}

	@SubscribeEvent
	public static void clientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> ItemProperties.register(
				RGFItems.FIREWORK_SPARKLER.get(),
				RingInGoodFortune.id("lit"),
				(stack, level, entity, seed) -> SparklerItem.isLit(stack) ? 1.0F : 0.0F));
	}

	@SubscribeEvent
	public static void entityTick(EntityTickEvent.Post event) {
		FirecrackerWorldEvents.itemTicked(event);
		FirecrackerEffects.tickSparks(event.getEntity());
		IgnitionSparks.tick(event.getEntity());
		FireworkEffects.tickFlightEffects(event.getEntity());
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void captureFieldOfView(ViewportEvent.ComputeFov event) {
		HeldEffects.fieldOfView(event.usedConfiguredFov(), event.getFOV());
	}

	@SubscribeEvent
	public static void renderSparklerHand(RenderHandEvent event) {
		SparklerHand.render(event);
	}

	@SubscribeEvent
	public static void editPaper(PlayerInteractEvent.RightClickBlock event) {
		PaperRenderer.open(event);
	}

	@SubscribeEvent
	public static void sweepPaper(InputEvent.InteractionKeyMappingTriggered event) {
		PaperDebris.sweep(event);
	}

	@SubscribeEvent
	public static void tickPaper(ClientTickEvent.Post event) {
		PaperDebris.tick();
	}

	@SubscribeEvent
	public static void clearPlacementPreview(ClientPlayerNetworkEvent.LoggingOut event) {
		GranularPass.clear();
		PaperDebris.clear();
		PropPlacementPreview.clear();
	}

	@SubscribeEvent
	public static void granularPass(RenderLevelStageEvent event) {
		GranularPass.finish(event);
	}

	@SubscribeEvent
	public static void renderPreviews(RenderLevelStageEvent event) {
		FixtureRenderer.preview(event);
		PaperRenderer.preview(event);
		PropPlacementPreview.render(event);
		FirecrackerTrajectoryPreview.render(event);
		PaperDebrisRenderer.render(event);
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
		event.register(RGFItems.FIRECRACKER_NORMAL.get(), fuseBar);
		event.register(RGFItems.FIRECRACKER_MATCH.get(), fuseBar);
		event.register(RGFItems.FIREWORK_SPARKLER.get(), fuseBar);
	}

	@SubscribeEvent
	public static void showWaterproofTooltip(ItemTooltipEvent event) {
		var stack = event.getItemStack();
		if (IncenseItem.isLit(stack)) {
			event.getToolTip().add(Component.translatable("tooltip.ring_in_good_fortune.incense_lit").withStyle(ChatFormatting.GOLD));
		}
		if (stack.getItem() instanceof PaperItem && !PaperItem.read(stack).isEmpty()) {
			event.getToolTip().add(Component.translatable("tooltip.ring_in_good_fortune.drawn").withStyle(ChatFormatting.GOLD));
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
		if (stack.is(RGFItemTags.FIREWORK_TUBES)) {
			Fireworks fireworks = stack.get(DataComponents.FIREWORKS);
			if (fireworks != null) {
				fireworks.addToTooltip(event.getContext(), event.getToolTip()::add, event.getFlags());
			}
		}
	}

	@SubscribeEvent
	public static void registerGuiLayers(RegisterGuiLayersEvent event) {
		event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS,
				RingInGoodFortune.id("basin_overlay"),
				BasinOverlay::render);
	}

	@SubscribeEvent
	public static void bakeHeldModels(EntityRenderersEvent.AddLayers event) {
		var resources = Minecraft.getInstance().getResourceManager();
		BasinHeadwear.reload(resources);
		SparklerModel.reload(resources);
	}

	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(RGFEntityTypes.FIRECRACKER_NORMAL.get(), ThrownFirecrackerRenderer::new);
		event.registerEntityRenderer(RGFEntityTypes.FIRECRACKER_LARGE.get(), context -> new ThrownFirecrackerRenderer(context, true));
		event.registerEntityRenderer(RGFEntityTypes.FIRECRACKER_SNAP.get(), ThrownSnapCrackerRenderer::new);
		event.registerEntityRenderer(RGFEntityTypes.FIREWORK_TUBE_NORMAL.get(), FireworkTubeRenderer::new);
		event.registerEntityRenderer(RGFEntityTypes.FIREWORK_TUBE_LONG.get(), context -> new FireworkTubeRenderer(context, "firework_tube_long"));
		event.registerEntityRenderer(RGFEntityTypes.FIREWORK_ROCKET.get(), context -> new FireworkTubeRenderer(context, "firework_rocket"));
		event.registerEntityRenderer(RGFEntityTypes.FIRECRACKER_TWO_STAGE.get(), TwoStageFirecrackerRenderer::new);
		event.registerEntityRenderer(RGFEntityTypes.FIRECRACKER_CHAIN.get(),
				context -> new FirecrackerChainRenderer(context));
		event.registerEntityRenderer(RGFEntityTypes.FIREWORK_TUBE_LARGE.get(), LargeFireworkTubeRenderer::new);
		event.registerEntityRenderer(RGFEntityTypes.FLYING_BASIN.get(), FlyingBasinRenderer::new);
		event.registerEntityRenderer(RGFEntityTypes.GRANULAR_PILE.get(), GranularRenderer::new);
		event.registerEntityRenderer(RGFEntityTypes.PHYSICS_ITEM.get(), PhysicsItemRenderer::new);
		event.registerBlockEntityRenderer(RGFBlockEntityTypes.FIRECRACKER_NORMAL.get(), FirecrackerBlockGeoRenderer::new);
		event.registerBlockEntityRenderer(RGFBlockEntityTypes.GEO_PROP.get(), GeoPropBlockRenderer::new);
		event.registerBlockEntityRenderer(RGFBlockEntityTypes.FUSE_WIRE.get(), FuseWireBlockEntityRenderer::new);
		event.registerBlockEntityRenderer(RGFBlockEntityTypes.PAPER.get(), context -> new PaperRenderer());
		event.registerBlockEntityRenderer(RGFBlockEntityTypes.FESTIVAL_FIXTURE.get(), context -> new FixtureRenderer());
	}
}
