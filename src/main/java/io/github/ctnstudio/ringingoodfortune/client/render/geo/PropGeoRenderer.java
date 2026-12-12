package io.github.ctnstudio.ringingoodfortune.client.render.geo;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.joml.Quaternionf;

public abstract class PropGeoRenderer<Prop extends PhysicsPropEntity & GeoAnimatable, State extends EntityRenderState & GeoRenderState>
		extends GeoEntityRenderer<Prop, State> {
	public static final DataTicket<Boolean> PREVIEW = DataTicket.create("ring_in_good_fortune:preview", Boolean.class);
	private static final DataTicket<Pose> POSE = DataTicket.create("ring_in_good_fortune:pose", Pose.class);
	private final float shadow;

	protected PropGeoRenderer(EntityRendererProvider.Context context, GeoModel<Prop> model, float shadow) {
		super(context, model);
		this.shadow = shadow;
	}

	@Override
	protected float getShadowRadius(State state) {
		return shadow;
	}

	@Override
	public void addRenderData(Prop entity, Void unused, State state, float partialTick) {
		super.addRenderData(entity, unused, state, partialTick);
		double offset = entity instanceof FlyingBasinEntity basin ? EntityContactBoxes.basinOffsetZ(basin) : 0;
		float scale = entity instanceof FlyingBasinEntity basin ? EntityContactBoxes.basinScale(basin) : 1;
		state.addGeckolibData(POSE, new Pose(EntityContactBoxes.pivotY(entity), offset, scale,
				new Quaternionf(EntityContactBoxes.rotation(entity, partialTick))));
	}

	@Override
	public RenderType getRenderType(State state, Identifier texture) {
		return state.hasGeckolibData(PREVIEW) ? RenderTypes.entityTranslucent(texture) : super.getRenderType(state, texture);
	}

	@Override
	protected void applyRotations(RenderPassInfo<State> pass, PoseStack poses, float yaw) {
		Pose pose = pass.renderState().getGeckolibData(POSE);
		poses.translate(0, pose.pivot, 0);
		poses.mulPose(pose.rotation);
		poses.translate(0, -pose.pivot, pose.offset);
		poses.scale(pose.scale, pose.scale, pose.scale);
	}

	private record Pose(double pivot, double offset, float scale, Quaternionf rotation) {}
}
