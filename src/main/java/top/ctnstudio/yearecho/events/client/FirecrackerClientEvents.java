package top.ctnstudio.yearecho.events.client;

import top.ctnstudio.yearecho.common.gameplay.granular.GrainSync;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainMessage;
import top.ctnstudio.yearecho.client.granular.VesselIcon;
import top.ctnstudio.yearecho.network.clientbound.GuidePayload;
import top.ctnstudio.yearecho.client.festival.FestivalBook;
import top.ctnstudio.yearecho.client.decoration.HeldEffects;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import top.ctnstudio.yearecho.client.decoration.SparklerModel;
import top.ctnstudio.yearecho.client.decoration.BasinHeadwear;
import top.ctnstudio.yearecho.client.decoration.FixtureRenderer;
import top.ctnstudio.yearecho.client.decoration.SparklerHand;
import top.ctnstudio.yearecho.client.effect.IgnitionSparks;
import net.minecraftforge.client.event.RenderHandEvent;
import top.ctnstudio.yearecho.common.firework.ShowItems;
import top.ctnstudio.yearecho.common.block.firecracker.FuseWireBlock;
import top.ctnstudio.yearecho.common.decoration.IncenseItem;
import top.ctnstudio.yearecho.common.decoration.PaperItem;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import top.ctnstudio.yearecho.client.decoration.PaperRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.IItemDecorator;
import net.minecraftforge.client.event.*;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import top.ctnstudio.yearecho.client.render.geo.CaishenRenderer;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.client.effect.firecracker.FirecrackerEffects;
import top.ctnstudio.yearecho.client.effect.firecracker.PaperDebris;
import top.ctnstudio.yearecho.client.effect.firecracker.PaperDebrisRenderer;
import net.minecraftforge.event.TickEvent;
import top.ctnstudio.yearecho.client.effect.firework.FireworkEffects;
import top.ctnstudio.yearecho.client.render.blockentity.FuseWireBlockEntityRenderer;
import top.ctnstudio.yearecho.client.render.entity.*;
import top.ctnstudio.yearecho.client.render.geo.FirecrackerBlockGeoRenderer;
import top.ctnstudio.yearecho.client.render.geo.GeoPropBlockRenderer;
import top.ctnstudio.yearecho.client.render.hud.BasinOverlay;
import top.ctnstudio.yearecho.client.render.item.FirecrackerFuseBar;
import top.ctnstudio.yearecho.client.render.placement.PropPlacementPreview;
import top.ctnstudio.yearecho.client.render.granular.GranularPass;
import top.ctnstudio.yearecho.client.render.trajectory.FirecrackerTrajectoryPreview;
import top.ctnstudio.yearecho.common.gameplay.firework.Fireworks;
import top.ctnstudio.yearecho.common.item.firecracker.SparklerItem;
import top.ctnstudio.yearecho.registry.ModItemTags;
import top.ctnstudio.yearecho.network.clientbound.FirecrackerBurstPayload;
import top.ctnstudio.yearecho.network.clientbound.HeldTubeLaunchPayload;
import top.ctnstudio.yearecho.network.clientbound.FireworkBurstPayload;
import top.ctnstudio.yearecho.network.clientbound.TwoStageBurstPayload;
import top.ctnstudio.yearecho.registry.ModBlockEntityTypes;
import top.ctnstudio.yearecho.registry.ModDataComponents;
import top.ctnstudio.yearecho.registry.ModEntityTypes;
import top.ctnstudio.yearecho.registry.ModItems;
import top.ctnstudio.yearecho.util.firecracker.FirecrackerWaterproof;

@EventBusSubscriber(modid = YearEcho.MOD_ID, value = Dist.CLIENT)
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
		var player = net.minecraft.client.Minecraft.getInstance().player;
		if (player != null && GranularPass.worldHeld(player, event.getItemStack())) event.setCanceled(true);
		else SparklerHand.render(event);
	}

	@SubscribeEvent
	public static void editPaper(PlayerInteractEvent.RightClickBlock event) {
		PaperRenderer.open(event);
	}


	@SubscribeEvent
	public static void tickPaper(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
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

	public static void playEffect(Object effect) {
		var level = Minecraft.getInstance().level;
		if (level == null) return;
		if (effect instanceof GuidePayload guide) {
			FestivalBook.open(guide);
		} else if (effect instanceof HeldTubeLaunchPayload packet) {
			HeldEffects.launchTube(packet);
		} else if (effect instanceof FirecrackerBurstPayload packet) {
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
		if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof FuseWireBlock wire) {
			event.getToolTip().add(Component.translatable("tooltip.yearecho.fuse_speed", wire.tier().burnTicks())
					.withStyle(ChatFormatting.GRAY));
		}
		if (ShowItems.isSpentTube(stack)) {
			event.getToolTip().add(Component.translatable("tooltip.yearecho.empty_tube").withStyle(ChatFormatting.GRAY));
		}
		if (IncenseItem.isLit(stack)) {
			event.getToolTip().add(Component.translatable("tooltip.yearecho.incense_lit").withStyle(ChatFormatting.GOLD));
		}
		if (stack.getItem() instanceof PaperItem && !PaperItem.read(stack).isEmpty()) {
			event.getToolTip().add(Component.translatable("tooltip.yearecho.drawn").withStyle(ChatFormatting.GOLD));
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
		if (stack.is(ModItemTags.FIREWORK_TUBES)) {
			Fireworks fireworks = ModDataComponents.FIREWORKS.get(stack);
			if (fireworks != null) {
				Items.FIREWORK_ROCKET.appendHoverText(stack, Minecraft.getInstance().level, event.getToolTip(), event.getFlags());
			}
		}
	}

	@EventBusSubscriber(modid = YearEcho.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
	public static final class Registration {
		@SubscribeEvent
		public static void clientSetup(FMLClientSetupEvent event) {
			FestivalGiftClient.setup(event);
			event.enqueueWork(GranularPass::prepare);
			event.enqueueWork(() -> ItemProperties.register(
					ModItems.FIREWORK_SPARKLER.get(),
					YearEcho.identifier("lit"),
					(stack, level, entity, seed) -> SparklerItem.isLit(stack) ? 1.0F : 0.0F));
		}

		@SubscribeEvent
		public static void registerDecorations(RegisterItemDecorationsEvent event) {
		var contents = new VesselIcon();
		event.register(ModItems.DUSTPAN.get(), contents);
		event.register(ModItems.IRON_BASIN.get(), contents);
			IItemDecorator fuseBar = (graphics, font, stack, itemX, itemY) -> {
				FirecrackerFuseBar.draw(graphics, stack, itemX + 2, itemY + 13);
				return false;
			};
			event.register(ModItems.FIRECRACKER_NORMAL.get(), fuseBar);
			event.register(ModItems.FIRECRACKER_MATCH.get(), fuseBar);
			event.register(ModItems.FIREWORK_SPARKLER.get(), fuseBar);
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
			CaishenRenderer.register(event);
			FestivalGiftClient.renderers(event);
			event.registerEntityRenderer(ModEntityTypes.FIRECRACKER_NORMAL.get(), ThrownFirecrackerRenderer::new);
			event.registerEntityRenderer(ModEntityTypes.FIRECRACKER_LARGE.get(), context -> new ThrownFirecrackerRenderer(context, true));
			event.registerEntityRenderer(ModEntityTypes.FIRECRACKER_SNAP.get(), ThrownSnapCrackerRenderer::new);
			event.registerEntityRenderer(ModEntityTypes.FIREWORK_TUBE_NORMAL.get(), FireworkTubeRenderer::new);
			event.registerEntityRenderer(ModEntityTypes.FIREWORK_TUBE_LONG.get(), context -> new FireworkTubeRenderer(context, "firework_tube_long"));
			event.registerEntityRenderer(ModEntityTypes.FIREWORK_ROCKET.get(), context -> new FireworkTubeRenderer(context, "firework_rocket"));
			event.registerEntityRenderer(ModEntityTypes.FIRECRACKER_TWO_STAGE.get(), TwoStageFirecrackerRenderer::new);
			event.registerEntityRenderer(ModEntityTypes.FIRECRACKER_CHAIN.get(),
					context -> new FirecrackerChainRenderer(context));
			event.registerEntityRenderer(ModEntityTypes.FIREWORK_TUBE_LARGE.get(), LargeFireworkTubeRenderer::new);
			event.registerEntityRenderer(ModEntityTypes.FLYING_BASIN.get(), FlyingBasinRenderer::new);
			event.registerEntityRenderer(ModEntityTypes.GRANULAR_PILE.get(), GranularRenderer::new);
		event.registerEntityRenderer(ModEntityTypes.NIAN_BEAST.get(), NianBeastRenderer::new);
			event.registerEntityRenderer(ModEntityTypes.PHYSICS_ITEM.get(), PhysicsItemRenderer::new);
			event.registerBlockEntityRenderer(ModBlockEntityTypes.FIRECRACKER_NORMAL.get(), FirecrackerBlockGeoRenderer::new);
			event.registerBlockEntityRenderer(ModBlockEntityTypes.GEO_PROP.get(), GeoPropBlockRenderer::new);
			event.registerBlockEntityRenderer(ModBlockEntityTypes.FUSE_WIRE.get(), FuseWireBlockEntityRenderer::new);
			event.registerBlockEntityRenderer(ModBlockEntityTypes.PAPER.get(), context -> new PaperRenderer());
			event.registerBlockEntityRenderer(ModBlockEntityTypes.FESTIVAL_FIXTURE.get(), context -> new FixtureRenderer());
		}
	}

	public static void receive(GrainMessage.Action action) {
		GranularPass.action(net.minecraft.client.Minecraft.getInstance().level, action);
	}

	public static void receive(GrainSync packet) {
		if (packet.kind() == GrainSync.DATA || packet.kind() == GrainSync.ACK || packet.kind() == GrainSync.CLEAR) {
			GranularPass.snapshot(net.minecraft.client.Minecraft.getInstance().level, packet);
		}
	}
}
