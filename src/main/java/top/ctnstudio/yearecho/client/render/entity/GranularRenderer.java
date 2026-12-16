package top.ctnstudio.yearecho.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainSculpture;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.BlockTags;
import top.ctnstudio.yearecho.client.render.granular.GranularPass;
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
		private GrainSculpture sculpture;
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
		state.sculpture = pile.sculpture();
		state.id = pile.getId();
		state.partialTick = partialTick;
		state.mode = pile.grainMode();
		state.lift = pile.grainLift();
		state.snow = pile.material().is(BlockTags.SNOW);
		state.sprite = Minecraft.getInstance().getModelManager().getBlockStateModelSet()
				.getParticleMaterial(pile.material(), Minecraft.getInstance().level, pile.blockPosition()).sprite();
		state.rotation = pile.basinId() >= 0 && pile.level().getEntity(pile.basinId()) instanceof FlyingBasinEntity basin
				? EntityContactBoxes.rotation(basin, partialTick) : pile.grainRotation(partialTick);
	}

	@Override
	public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.units <= 0) return;
		if (state.sculpture == null && GranularPass.enqueue(state.id, state.units, state.mode, new Vec3(state.x, state.y + state.lift, state.z).subtract(camera.pos),
				state.rotation, state.sprite, state.lightCoords, state.snow, state.partialTick)) return;
		poses.pushPose();
		poses.translate(0, state.lift, 0);
		poses.mulPose(state.rotation);
		collector.submitCustomGeometry(poses, RenderTypes.entitySolid(state.sprite.atlasLocation()), (pose, buffer) -> {
			var vertices = new PileVertices(pose, buffer, state.sprite, state.lightCoords);
			if (state.sculpture != null) PileShape.sculpted(vertices, state.sculpture);
			else PileShape.draw(vertices, state.units, state.mode);
		});
		poses.popPose();
	}
}
