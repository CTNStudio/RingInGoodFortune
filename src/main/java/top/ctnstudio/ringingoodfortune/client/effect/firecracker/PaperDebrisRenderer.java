package top.ctnstudio.ringingoodfortune.client.effect.firecracker;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

import java.util.ArrayList;

public final class PaperDebrisRenderer {
	private static final Identifier WHITE = Identifier.withDefaultNamespace("textures/misc/white.png");

	private PaperDebrisRenderer() {}

	public static void render(SubmitCustomGeometryEvent event) {
		Minecraft client = Minecraft.getInstance();
		var scraps = PaperDebris.visibleIn(client.level);
		if (scraps.isEmpty()) return;
		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(true);
		Vec3 camera = event.getLevelRenderState().cameraRenderState.pos;
		RenderType type = RenderTypes.entityTranslucent(WHITE, false);
		var visible = new ArrayList<Quad>();
		for (PaperScrap scrap : scraps) {
			if (scrap.position.distanceToSqr(camera) <= PaperDebris.RANGE * PaperDebris.RANGE) {
				visible.add(new Quad(scrap, camera, partial));
			}
		}
		if (visible.isEmpty()) return;
		event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), type, (pose, vertices) -> {
			for (Quad quad : visible) quad.draw(pose, vertices);
		});
	}

	private static final class Quad {
		private final Vec3 center;
		private final double yaw, tilt, halfWidth, halfLength;
		private final int color, alpha, light;

		Quad(PaperScrap scrap, Vec3 camera, float partial) {
			center = scrap.previous.lerp(scrap.position, partial).subtract(camera).add(0, scrap.lift, 0);
			yaw = scrap.oldYaw + (scrap.yaw - scrap.oldYaw) * partial;
			tilt = scrap.oldTilt + (scrap.tilt - scrap.oldTilt) * partial;
			halfWidth = scrap.halfWidth;
			halfLength = scrap.halfLength;
			color = scrap.color;
			alpha = scrap.opacity();
			light = scrap.light;
		}

		void draw(PoseStack.Pose pose, VertexConsumer vertices) {
			double sin = Math.sin(yaw), cos = Math.cos(yaw);
			Vec3 length = new Vec3(cos * Math.cos(tilt), Math.sin(tilt), sin * Math.cos(tilt)).scale(halfLength);
			Vec3 width = new Vec3(sin, 0, -cos).scale(halfWidth);
			Vec3 normal = new Vec3(-cos * Math.sin(tilt), Math.cos(tilt), -sin * Math.sin(tilt));
			if (normal.y < 0) normal = normal.scale(-1);
			Vec3 end = center.add(length);
			Vec3 start = center.subtract(length);
			vertex(pose, vertices, start.subtract(width), normal);
			vertex(pose, vertices, end.subtract(width), normal);
			vertex(pose, vertices, end.add(width), normal);
			vertex(pose, vertices, start.add(width), normal);
		}

		private void vertex(PoseStack.Pose pose, VertexConsumer vertices, Vec3 point, Vec3 normal) {
			vertices.addVertex(pose, (float) point.x, (float) point.y, (float) point.z)
					.setColor(color >> 16, color >> 8 & 255, color & 255, alpha)
					.setUv(0.125F, 0.125F)
					.setOverlay(OverlayTexture.NO_OVERLAY)
					.setLight(light)
					.setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
		}
	}
}
