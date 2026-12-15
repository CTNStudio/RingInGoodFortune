package top.ctnstudio.ringingoodfortune.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

final class PileVertices implements PileUv.Vertex {
	private final PoseStack.Pose pose;
	private final VertexConsumer vertices;
	private final TextureAtlasSprite sprite;
	private final int light;

	PileVertices(PoseStack.Pose pose, VertexConsumer vertices, TextureAtlasSprite sprite, int light) {
		this.pose = pose;
		this.vertices = vertices;
		this.sprite = sprite;
		this.light = light;
	}

	@Override
	public void put(float east, float up, float south, float texU, float texV, int axis, int sign) {
		float atlasU = sprite.getU0() + texU * (sprite.getU1() - sprite.getU0());
		float atlasV = sprite.getV0() + texV * (sprite.getV1() - sprite.getV0());
		vertices.vertex(pose.pose(), east / 16, up / 16, south / 16)
				.color(255, 255, 255, 255).uv(atlasU, atlasV)
				.overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
				.normal(pose.normal(), axis == 0 ? sign : 0, axis == 1 ? sign : 0, axis == 2 ? sign : 0).endVertex();
	}
}
