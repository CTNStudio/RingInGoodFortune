package top.ctnstudio.ringingoodfortune.events.client;

import top.ctnstudio.ringingoodfortune.client.decoration.HeldEffects;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import top.ctnstudio.ringingoodfortune.client.decoration.SparklerModel;
import top.ctnstudio.ringingoodfortune.client.decoration.BasinHeadwear;
import top.ctnstudio.ringingoodfortune.client.decoration.FixtureRenderer;
import top.ctnstudio.ringingoodfortune.client.decoration.SparklerHand;
import top.ctnstudio.ringingoodfortune.client.effect.IgnitionSparks;
import net.minecraftforge.client.event.RenderHandEvent;
import top.ctnstudio.ringingoodfortune.common.decoration.IncenseItem;
import top.ctnstudio.ringingoodfortune.common.decoration.PaperItem;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import top.ctnstudio.ringingoodfortune.client.decoration.PaperRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.IItemDecorator;
import net.minecraftforge.client.event.*;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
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
import top.ctnstudio.ringingoodfortune.common.gameplay.firework.Fireworks;
import top.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;
import top.ctnstudio.ringingoodfortune.common.recipe.FireworkInheritanceRecipe;
import top.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload;
import top.ctnstudio.ringingoodfortune.network.clientbound.FireworkBurstPayload;
import top.ctnstudio.ringingoodfortune.network.clientbound.TwoStageBurstPayload;
import top.ctnstudio.ringingoodfortune.registry.ModBlockEntityTypes;
import top.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import top.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import top.ctnstudio.ringingoodfortune.registry.ModItems;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, value = Dist.CLIENT)
public class FirecrackerClientEvents {

	public static void entityTick(Entity entity) {
		FirecrackerEffects.tickSparks(entity);
		IgnitionSparks.tick(entity);
		FireworkEffects.tickFlightEffects(entity);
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
	public static void clearPlacementPreview(ClientPlayerNetworkEvent.LoggingOut event) {
		PropPlacementPreview.clear();
	}

	@SubscribeEvent
	public static void renderPreviews(RenderLevelStageEvent event) {
		FixtureRenderer.preview(event);
		PaperRenderer.preview(event);
		PropPlacementPreview.render(event);
		FirecrackerTrajectoryPreview.render(event);
	}

	public static void playEffect(Object effect) {
		var level = Minecraft.getInstance().level;
		if (level == null) return;
		if (effect instanceof FirecrackerBurstPayload packet) {
			FirecrackerEffects.burst(level, packet.position(), packet.style());
		} else if (effect instanceof FireworkBurstPayload packet) {
			FireworkEffects.burst(level, packet.position(), packet.large(), packet.explosions());
		} else if (effect instanceof TwoStageBurstPayload packet) {
			FireworkEffects.twoStageBurst(level, packet.position(), packet.aerial(), packet.explosions());
		}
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
		if (FireworkInheritanceRecipe.isInheritableFirework(stack)) {
			Fireworks fireworks = ModDataComponents.FIREWORKS.get(stack);
			if (fireworks != null) {
				Items.FIREWORK_ROCKET.appendHoverText(stack, Minecraft.getInstance().level, event.getToolTip(), event.getFlags());
			}
		}
	}

	@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
	public static final class Registration {
		@SubscribeEvent
		public static void clientSetup(FMLClientSetupEvent event) {
			event.enqueueWork(() -> ItemProperties.register(
					ModItems.SPARKLER.get(),
					RingInGoodFortune.identifier("lit"),
					(stack, level, entity, seed) -> SparklerItem.isLit(stack) ? 1.0F : 0.0F));
		}

		@SubscribeEvent
		public static void registerDecorations(RegisterItemDecorationsEvent event) {
			IItemDecorator fuseBar = (graphics, font, stack, itemX, itemY) -> {
				FirecrackerFuseBar.draw(graphics, stack, itemX + 2, itemY + 13);
				return false;
			};
			event.register(ModItems.FIRECRACKER.get(), fuseBar);
			event.register(ModItems.MATCH_CRACKER.get(), fuseBar);
			event.register(ModItems.SPARKLER.get(), fuseBar);
		}

		@SubscribeEvent
		public static void registerGuiLayers(RegisterGuiOverlaysEvent event) {
			event.registerAbove(VanillaGuiOverlay.HELMET.id(), "basin_overlay",
					(gui, graphics, partialTick, width, height) -> BasinOverlay.render(graphics, partialTick));
		}

		@SubscribeEvent
		public static void bakeHeldModels(EntityRenderersEvent.AddLayers event) {
			var resources = Minecraft.getInstance().getResourceManager();
			BasinHeadwear.reload(resources);
			SparklerModel.reload(resources);
		}

		@SubscribeEvent
		public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
			event.registerEntityRenderer(ModEntityTypes.THROWN_FIRECRACKER.get(), ThrownFirecrackerRenderer::new);
			event.registerEntityRenderer(ModEntityTypes.BIG_FIRECRACKERS.get(), context -> new ThrownFirecrackerRenderer(context, true));
			event.registerEntityRenderer(ModEntityTypes.THROWN_SNAP_CRACKER.get(), ThrownSnapCrackerRenderer::new);
			event.registerEntityRenderer(ModEntityTypes.FESTIVAL_FIREWORK.get(), FestivalFireworkRenderer::new);
			event.registerEntityRenderer(ModEntityTypes.FIREWORK_ROCKET.get(), context -> new FestivalFireworkRenderer(context, "firework_rocket"));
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
}
