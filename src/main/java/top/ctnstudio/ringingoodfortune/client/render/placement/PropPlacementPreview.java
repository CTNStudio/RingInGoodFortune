package top.ctnstudio.ringingoodfortune.client.render.placement;

import com.geckolib.constant.DataTickets;
import com.geckolib.renderer.base.GeoRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import org.jetbrains.annotations.Nullable;
import top.ctnstudio.ringingoodfortune.client.render.entity.PreviewRendering;
import top.ctnstudio.ringingoodfortune.client.render.entity.RigEntityRenderState;
import top.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import top.ctnstudio.ringingoodfortune.common.gameplay.placement.PropPlacement;
import top.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerItem;
import top.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;

public final class PropPlacementPreview {
	private static final int MAIN_AXIS_COLOR = 0xFF56E8FF;
	private static final int FORWARD_COLOR = 0xFFFFC85A;
	private static final int INVALID_MARKER_COLOR = 0xD0FF4848;
	private static final double INVALID_MARKER_RADIUS = 0.075;
	private static final double INVALID_MARKER_OFFSET = 0.018;
	private static final float LINE_WIDTH = 2.0F;
	@Nullable
	private static PhysicsPropEntity cachedPreview;
	@Nullable
	private static Player cachedPlayer;
	private static ItemStack cachedStack = ItemStack.EMPTY;

	private PropPlacementPreview() {
	}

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
		if (PropPlacement.isPlaceable(stack)) {
			clear();
			return;
		}

		PhysicsPropEntity preview = cachedPreview;
		if (preview == null
				|| cachedPlayer != player
				|| preview.level() != player.level()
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

		Vec3 camera = event.getLevelRenderState().cameraRenderState.pos;
		PoseStack poses = event.getPoseStack();
		var collector = event.getSubmitNodeCollector();
		EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();

		poses.pushPose();
		try {
			Vec3 offset = preview.position().subtract(camera);
			poses.translate(offset.x, offset.y, offset.z);
			submitGhostModel(dispatcher, preview, partialTick, event, collector, poses, valid,
					camera);
			submitAxes(poses, collector, preview, partialTick, stack);
		} finally {
			poses.popPose();
		}

		if (!valid) {
			submitInvalidMarker(event, collector, hit, camera);
		}
	}

	private static void submitGhostModel(
			EntityRenderDispatcher dispatcher,
			PhysicsPropEntity preview,
			float partialTick,
			SubmitCustomGeometryEvent event,
			SubmitNodeCollector collector,
			PoseStack poses,
			boolean valid,
			Vec3 camera) {
		EntityRenderer<? super PhysicsPropEntity, ?> renderer = dispatcher.getRenderer(preview);
		EntityRenderState state = renderer.createRenderState(preview, partialTick);
		if (state instanceof GeoRenderState geoState) {
			geoState.addGeckolibData(RigEntityRenderState.PREVIEW, true);
			geoState.addGeckolibData(DataTickets.RENDER_COLOR,
					valid ? PreviewRendering.VALID_COLOR : PreviewRendering.INVALID_COLOR);
		}
		Vec3 pos = preview.position().subtract(camera);
		dispatcher.submit(state, event.getLevelRenderState().cameraRenderState,
				pos.x, pos.y, pos.z, poses, collector);
	}

	private static void submitAxes(
			PoseStack poses,
			SubmitNodeCollector collector,
			PhysicsPropEntity preview,
			float partialTick,
			ItemStack stack) {
		poses.pushPose();
		try {
			double pivot = EntityContactBoxes.pivotY(preview);
			poses.translate(0.0, pivot, 0.0);
			poses.mulPose(EntityContactBoxes.rotation(preview, partialTick));
			if (FirecrackerItem.isMatchCracker(stack)) {
				poses.mulPose(Axis.XN.rotationDegrees(90.0F));
			}
			poses.translate(0.0, -pivot, 0.0);
			RenderType lineType = RenderTypes.lines();
			collector.submitCustomGeometry(poses, lineType,
					PropPlacementPreview::renderAxes);
		} finally {
			poses.popPose();
		}
	}

	private static void submitInvalidMarker(
			SubmitCustomGeometryEvent event,
			SubmitNodeCollector collector,
			HitResult hit,
			Vec3 camera) {
		Vec3 relativeHit = hit.getLocation().subtract(camera);
		Vec3 markerPosition = relativeHit.subtract(relativeHit.normalize().scale(INVALID_MARKER_OFFSET));
		PoseStack poses = event.getPoseStack();
		poses.pushPose();
		try {
			poses.translate(markerPosition.x, markerPosition.y, markerPosition.z);
			poses.mulPose(event.getLevelRenderState().cameraRenderState.orientation);
			RenderType lineType = RenderTypes.lines();
			collector.submitCustomGeometry(poses, lineType, (pose, vertices) -> {
				double radius = INVALID_MARKER_RADIUS;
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
				.setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z)
				.setLineWidth(LINE_WIDTH);
		vertices.addVertex(pose, (float) end.x, (float) end.y, (float) end.z)
				.setColor(color)
				.setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z)
				.setLineWidth(LINE_WIDTH);
	}
}
