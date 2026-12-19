package top.ctnstudio.yearecho.client.render.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.BlockTags;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import org.joml.Quaternionf;
import top.ctnstudio.yearecho.common.entity.firecracker.FlyingBasinEntity;
import top.ctnstudio.yearecho.common.entity.granular.GranularPile;
import top.ctnstudio.yearecho.util.collision.EntityContactBoxes;

public final class GranularRenderer extends EntityRenderer<GranularPile, GranularRenderer.State> {
	public GranularRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	public static final class State extends EntityRenderState {
		private int units;
		private Quaternionf rotation;
		private int id, mode;
		private double lift;
		private float partialTick;
		private boolean snow;
		private TextureAtlasSprite sprite;
	}

	@Override
	public State createRenderState() { return new State(); }

	@Override
	public void extractRenderState(GranularPile pile, State state, float partialTick) {
		super.extractRenderState(pile, state, partialTick);
		state.units = pile.units();
		state.id = pile.getId();
		state.partialTick = partialTick;
		state.mode = pile.grainMode();
		state.snow = pile.material().is(BlockTags.SNOW);
		state.sprite = Minecraft.getInstance().getModelManager().getBlockStateModelSet()
				.getParticleMaterial(pile.material(), Minecraft.getInstance().level, pile.blockPosition()).sprite();
		state.rotation = pile.basinId() >= 0 && pile.level().getEntity(pile.basinId()) instanceof FlyingBasinEntity basin
				? EntityContactBoxes.rotation(basin, partialTick) : pile.grainRotation(partialTick);
	}

	public static void grain(BlockState material, PoseStack poses, SubmitNodeCollector collector, int light, float size) {
		var client = Minecraft.getInstance();
		var sprite = client.getModelManager().getBlockStateModelSet().getParticleMaterial(material, client.level, BlockPos.ZERO).sprite();
		collector.submitCustomGeometry(poses, RenderTypes.entitySolid(sprite.atlasLocation()), (pose, buffer) -> {
			var vertices = new PileVertices(pose, buffer, sprite, light);
			PileUv.box(vertices, -size/2, -size/2, -size/2, size/2, size/2, size/2);
		});
	}

	@Override
	public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.units <= 0) return;
		poses.pushPose();
		poses.mulPose(state.rotation);
		collector.submitCustomGeometry(poses, RenderTypes.entitySolid(state.sprite.atlasLocation()), (pose, buffer) -> {
			var vertices = new PileVertices(pose, buffer, state.sprite, state.lightCoords);
			PileShape.draw(vertices, state.units, state.mode);
		});
		poses.popPose();
	}
}
