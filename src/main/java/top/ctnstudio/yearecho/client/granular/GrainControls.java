package top.ctnstudio.yearecho.client.granular;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.HumanoidArm;
import top.ctnstudio.yearecho.client.render.granular.GranularPass;
import top.ctnstudio.yearecho.common.gameplay.granular.SweepPath;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainMessage;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainTool;
import top.ctnstudio.yearecho.common.gameplay.granular.SweepArea;
import top.ctnstudio.yearecho.registry.ModItems;

@EventBusSubscriber(modid = YearEcho.MOD_ID, value = Dist.CLIENT)
public final class GrainControls {
	private static boolean adjustable(ItemStack stack) {
		return stack.is(ModItems.BROOM.get()) || stack.is(ModItems.GRAIN_SHOVEL.get());
	}

	@SubscribeEvent
	public static void resize(InputEvent.MouseScrollingEvent event) {
		var client = Minecraft.getInstance();
		if (client.player == null || client.screen != null || !client.hasControlDown() || event.getScrollDeltaY() == 0) return;
		boolean offhand = !adjustable(client.player.getMainHandItem());
		ItemStack tool = offhand ? client.player.getOffhandItem() : client.player.getMainHandItem();
		if (!adjustable(tool)) return;
		int size = Math.clamp(GrainTool.size(tool) + (event.getScrollDeltaY() > 0 ? 1 : -1), 0, 10);
		GrainTool.configure(tool, size);
		ClientPacketDistributor.sendToServer(new GrainMessage(size, offhand));
		client.player.sendOverlayMessage(GrainTool.settings(tool));
		event.setCanceled(true);
	}

	@SubscribeEvent
	public static void toss(InputEvent.InteractionKeyMappingTriggered event) {
		var client = Minecraft.getInstance();
		if (!event.isAttack() || client.player == null || !client.player.getMainHandItem().is(ModItems.GRAIN_SHOVEL.get())) return;
		event.setCanceled(true);
		event.setSwingHand(true);
		ClientPacketDistributor.sendToServer(new GrainMessage(GrainMessage.THROW, false));
	}

	@SubscribeEvent
	public static void preview(SubmitCustomGeometryEvent event) {
		var client = Minecraft.getInstance();
		var player = client.player;
		if (player == null || client.screen != null || player.isSpectator() || client.options.hideGui
				|| !(client.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
		var tool = player.getMainHandItem().getItem() instanceof GrainTool ? player.getMainHandItem() : player.getOffhandItem();
		if (!tool.is(ModItems.BROOM.get())) return;
		var poses = event.getPoseStack();
		Vec3 camera = event.getLevelRenderState().cameraRenderState.pos;
		poses.pushPose();
		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(true);
		var path = GranularPass.stroke(player);
		if (path == null) path = new SweepPath(SweepPath.target(player, hit.getLocation(), partial), Vec3.directionFromRotation(0, player.getYRot()),
				GrainTool.radius(tool), player.isShiftKeyDown(), player.getMainArm() == HumanoidArm.LEFT);
		Vec3 relative = path.center().subtract(camera);
		var area = new SweepArea(client.level, path.center(), path.radius(), player.getYRot(), path.gather());
		poses.translate(relative.x, relative.y, relative.z);
		var stroke = path;
		double phase = GranularPass.strokePhase(player, partial);
		event.getSubmitNodeCollector().submitCustomGeometry(poses, RenderTypes.debugQuads(), (pose, vertices) -> {
			var preview = new SweepPreview(pose, vertices, area);
			preview.draw(player.level(), area);
			preview.trail(player.level(), area, stroke, phase);
		});
		poses.popPose();
	}
}
