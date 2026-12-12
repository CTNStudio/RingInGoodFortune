package top.ctnstudio.ringingoodfortune.events.client;

import top.ctnstudio.ringingoodfortune.client.decoration.SparklerModel;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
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
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.client.effect.firecracker.FirecrackerEffects;
import top.ctnstudio.ringingoodfortune.client.effect.firework.FireworkEffects;
import top.ctnstudio.ringingoodfortune.client.render.blockentity.FuseWireBlockEntityRenderer;
import top.ctnstudio.ringingoodfortune.client.render.entity.*;
import top.ctnstudio.ringingoodfortune.client.render.geo.FirecrackerBlockGeoRenderer;
import top.ctnstudio.ringingoodfortune.client.render.geo.GeoPropBlockRenderer;
import top.ctnstudio.ringingoodfortune.client.render.hud.BasinOverlay;
import top.ctnstudio.ringingoodfortune.client.render.item.FirecrackerFuseBar;
import top.ctnstudio.ringingoodfortune.client.render.placement.PropPlacementPreview;
import top.ctnstudio.ringingoodfortune.client.render.trajectory.FirecrackerTrajectoryPreview;
import top.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock.Kind;
import top.ctnstudio.ringingoodfortune.common.recipe.FireworkInheritanceRecipe;
import top.ctnstudio.ringingoodfortune.events.FirecrackerWorldEvents;
import top.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload;
import top.ctnstudio.ringingoodfortune.network.clientbound.FireworkBurstPayload;
import top.ctnstudio.ringingoodfortune.network.clientbound.TwoStageBurstPayload;
import top.ctnstudio.ringingoodfortune.registry.ModBlockEntityTypes;
import top.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import top.ctnstudio.ringingoodfortune.registry.ModItems;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.component.Fireworks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, value = Dist.CLIENT)
public class FirecrackerClientEvents {

	@SubscribeEvent
	public static void entityTick(EntityTickEvent.Post event) {
		FirecrackerWorldEvents.itemTicked(event);
		FirecrackerEffects.tickSparks(event.getEntity());
		IgnitionSparks.tick(event.getEntity());
		FireworkEffects.tickDistantExhaust(event.getEntity());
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
	public static void clearPlacementPreview(ClientPlayerNetworkEvent.LoggingOut event) {
		PropPlacementPreview.clear();
	}

	@SubscribeEvent
	public static void renderPreviews(SubmitCustomGeometryEvent event) {
		PaperRenderer.preview(event);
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
		if (IncenseItem.isLit(stack)) {
			event.getToolTip().add(Component.translatable("tooltip.ring_in_good_fortune.incense_lit").withStyle(ChatFormatting.GOLD));
		}
		if (stack.getItem() instanceof PaperItem && !PaperItem.read(stack).isEmpty()) {
			event.getToolTip().add(Component.translatable("tooltip.ring_in_good_fortune.drawn").withStyle(ChatFormatting.GOLD));
		}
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

	@SubscribeEvent
	public static void registerGuiLayers(RegisterGuiLayersEvent event) {
		event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS,
				RingInGoodFortune.identifier("basin_overlay"),
				BasinOverlay::render);
	}

	@SubscribeEvent
	public static void bakeHeldModels(EntityRenderersEvent.AddLayers event) {
		var resources = Minecraft.getInstance().getResourceManager();
		BasinHeadwear.reload(resources);
		SparklerModel.reload(resources);
	}

	@SubscribeEvent
	public static void headwearState(RegisterRenderStateModifiersEvent event) {
		BasinHeadwear.register(event);
	}

	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(ModEntityTypes.THROWN_FIRECRACKER.get(), ThrownFirecrackerRenderer::new);
		event.registerEntityRenderer(ModEntityTypes.BIG_FIRECRACKERS.get(), context -> new ThrownFirecrackerRenderer<>(context, true));
		event.registerEntityRenderer(ModEntityTypes.THROWN_SNAP_CRACKER.get(), ThrownSnapCrackerRenderer::new);
		event.registerEntityRenderer(ModEntityTypes.FESTIVAL_FIREWORK.get(), FestivalFireworkRenderer::new);
		event.registerEntityRenderer(ModEntityTypes.FIREWORK_ROCKET.get(), context -> new FestivalFireworkRenderer<>(context, "firework_rocket"));
		event.registerEntityRenderer(ModEntityTypes.TWO_STAGE_FIRECRACKER.get(), TwoStageFirecrackerRenderer::new);
		event.registerEntityRenderer(ModEntityTypes.FIRECRACKER_STRING.get(),
				context -> new SimpleFireworkRenderer(context, Kind.FIRECRACKER_STRING));
		event.registerEntityRenderer(ModEntityTypes.EXPLOSIVE_BAMBOO.get(),
				context -> new SimpleFireworkRenderer(context, Kind.EXPLOSIVE_BAMBOO));
		event.registerEntityRenderer(ModEntityTypes.RIDEABLE_FIREWORK.get(), RideableFireworkRenderer::new);
		event.registerEntityRenderer(ModEntityTypes.FLYING_BASIN.get(), FlyingBasinRenderer::new);
		event.registerEntityRenderer(ModEntityTypes.PHYSICS_ITEM.get(), PhysicsItemRenderer::new);
		event.registerBlockEntityRenderer(ModBlockEntityTypes.FIRECRACKER.get(), FirecrackerBlockGeoRenderer::new);
		event.registerBlockEntityRenderer(ModBlockEntityTypes.GEO_PROP.get(), GeoPropBlockRenderer::new);
		event.registerBlockEntityRenderer(ModBlockEntityTypes.FUSE_WIRE.get(), FuseWireBlockEntityRenderer::new);
		event.registerBlockEntityRenderer(ModBlockEntityTypes.PAPER.get(), context -> new PaperRenderer());
		event.registerBlockEntityRenderer(ModBlockEntityTypes.FESTIVAL_FIXTURE.get(), context -> new FixtureRenderer());
	}
}
