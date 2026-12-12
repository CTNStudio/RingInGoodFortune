package io.github.ctnstudio.ringingoodfortune.client.render.placement;

import com.geckolib.constant.DataTickets;
import com.geckolib.renderer.base.GeoRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.ctnstudio.ringingoodfortune.client.render.geo.PropGeoRenderer;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.placement.PropPlacement;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerItem;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import org.jetbrains.annotations.Nullable;

public final class PropPlacementPreview {
	private static final int MAIN_AXIS_COLOR = 0xFF56E8FF;
	private static final int FORWARD_COLOR = 0xFFFFC85A;
	private static final int MODEL_ALPHA = 112;
	private static final int INVALID_MARKER_COLOR = 0xD0FF4848;
	private static final double INVALID_MARKER_RADIUS = 0.075;
	private static final double INVALID_MARKER_OFFSET = 0.018;
	@Nullable
	private static PhysicsPropEntity cachedPreview;
	@Nullable
	private static Player cachedPlayer;
	private static ItemStack cachedStack = ItemStack.EMPTY;

	public static void clear() {
		cachedPreview = null;
		cachedPlayer = null;
		cachedStack = ItemStack.EMPTY;
	}

	public static void render(SubmitCustomGeometryEvent event) {
		Minecraft minecraft = Minecraft.getInstance();
		Player player = minecraft.player;
		if (player == null) {
			clear();
			return;
		}
		HitResult hit = minecraft.hitResult;
		if (hit == null || minecraft.options.hideGui || !canPreview(minecraft, player)) {
			return;
		}

		ItemStack stack = player.getMainHandItem();
		if (!PropPlacement.isPlaceable(stack)) {
			clear();
			return;
		}

		PhysicsPropEntity preview = cachedPreview;
		if (preview == null || cachedPlayer != player || preview.level() != player.level()
				|| !ItemStack.isSameItemSameComponents(cachedStack, stack)) {
			preview = PropPlacement.createPreview(player, stack);
			cachedPreview = preview;
			cachedPlayer = player;
			cachedStack = stack.copy();
		}
		float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);
		Boolean valid = PropPlacement.updatePreview(player, stack, hit, preview, partialTick);
		if (valid == null) {
			return;
		}

		Vec3 offset = preview.position().subtract(event.getLevelRenderState().cameraRenderState.pos);
		PoseStack poses = event.getPoseStack();
		var dispatcher = minecraft.getEntityRenderDispatcher();
		var renderer = dispatcher.getRenderer(preview);
		var state = renderer.createRenderState(preview, partialTick);
		if (state instanceof GeoRenderState geo) {
			geo.addGeckolibData(PropGeoRenderer.PREVIEW, true);
			geo.addGeckolibData(DataTickets.RENDER_COLOR, (MODEL_ALPHA << 24) | (valid ? 0xFFFFFF : 0xFF3333));
		}
		var collector = event.getSubmitNodeCollector();
		dispatcher.submit(state, event.getLevelRenderState().cameraRenderState, offset.x, offset.y, offset.z, poses, collector);
		poses.pushPose();
		try {
			poses.translate(offset.x, offset.y, offset.z);
			double pivot = EntityContactBoxes.pivotY(preview);
			poses.translate(0.0, pivot, 0.0);
			poses.mulPose(EntityContactBoxes.rotation(preview, partialTick));
			if (FirecrackerItem.isMatchCracker(stack)) {
				poses.mulPose(Axis.XN.rotationDegrees(90.0F));
			}
			poses.translate(0.0, -pivot, 0.0);
			collector.submitCustomGeometry(poses, RenderTypes.lines(), PropPlacementPreview::renderAxes);
		} finally {
			poses.popPose();
		}

		if (!valid) {
			renderInvalidMarker(event, hit);
		}
	}

	private static void renderInvalidMarker(SubmitCustomGeometryEvent event, HitResult hit) {
		Vec3 relativeHit = hit.getLocation().subtract(event.getLevelRenderState().cameraRenderState.pos);
		Vec3 markerPosition = relativeHit.subtract(relativeHit.normalize().scale(INVALID_MARKER_OFFSET));
		PoseStack poses = event.getPoseStack();
		poses.pushPose();
		try {
			poses.translate(markerPosition.x, markerPosition.y, markerPosition.z);
			poses.mulPose(event.getLevelRenderState().cameraRenderState.orientation);
			double radius = INVALID_MARKER_RADIUS;
			event.getSubmitNodeCollector().submitCustomGeometry(poses, RenderTypes.lines(), (pose, vertices) -> {
				line(pose, vertices, new Vec3(-radius, -radius, 0.0), new Vec3(radius, radius, 0.0),
						INVALID_MARKER_COLOR);
				line(pose, vertices, new Vec3(-radius, radius, 0.0), new Vec3(radius, -radius, 0.0),
						INVALID_MARKER_COLOR);
			});
		} finally {
			poses.popPose();
		}
	}

	private static boolean canPreview(Minecraft minecraft, Player player) {
		return minecraft.screen == null && !player.isSpectator() && !player.isUsingItem();
	}

	private static void renderAxes(PoseStack.Pose pose, VertexConsumer vertices) {
		Vec3 axisBase = new Vec3(0.0, 0.25, 0.0);
		Vec3 axisTip = new Vec3(0.0, 1.0, 0.0);
		line(pose, vertices, axisBase, axisTip, MAIN_AXIS_COLOR);
		line(pose, vertices, axisTip, new Vec3(-0.12, 0.80, 0.0), MAIN_AXIS_COLOR);
		line(pose, vertices, axisTip, new Vec3(0.12, 0.80, 0.0), MAIN_AXIS_COLOR);
		line(pose, vertices, axisTip, new Vec3(0.0, 0.80, -0.12), MAIN_AXIS_COLOR);
		line(pose, vertices, axisTip, new Vec3(0.0, 0.80, 0.12), MAIN_AXIS_COLOR);

		Vec3 forwardBase = new Vec3(0.0, 0.65, 0.0);
		Vec3 forwardTip = new Vec3(0.0, 0.65, 0.45);
		line(pose, vertices, forwardBase, forwardTip, FORWARD_COLOR);
		line(pose, vertices, forwardTip, new Vec3(-0.09, 0.65, 0.31), FORWARD_COLOR);
		line(pose, vertices, forwardTip, new Vec3(0.09, 0.65, 0.31), FORWARD_COLOR);
	}

	private static void line(PoseStack.Pose pose, VertexConsumer vertices, Vec3 start, Vec3 end, int color) {
		Vec3 direction = end.subtract(start).normalize();
		vertices.addVertex(pose, (float) start.x, (float) start.y, (float) start.z)
				.setColor(color)
				.setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z).setLineWidth(1.0F);
		vertices.addVertex(pose, (float) end.x, (float) end.y, (float) end.z)
				.setColor(color)
				.setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z).setLineWidth(1.0F);
	}

}
