package top.ctnstudio.ringingoodfortune.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import top.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import top.ctnstudio.ringingoodfortune.common.entity.firework.FestivalFireworkEntity;
import top.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;

public class FestivalFireworkRenderer extends GeoEntityRenderer<FestivalFireworkEntity> {
	public FestivalFireworkRenderer(EntityRendererProvider.Context context) {
		this(context, "festival_firework");
	}

	public FestivalFireworkRenderer(EntityRendererProvider.Context context, String model) {
		super(context, new SimpleGeoModel<>(model));
		this.shadowRadius = 0.25F;
	}

	@Override
	protected void applyRotations(
			FestivalFireworkEntity animatable,
			PoseStack poseStack,
			float ageInTicks,
			float rotationYaw,
			float partialTick,
			float nativeScale) {
		double pivot = EntityContactBoxes.pivotY(animatable);
		poseStack.translate(0.0, pivot, 0.0);
		poseStack.mulPose(EntityContactBoxes.rotation(animatable, partialTick));
		poseStack.translate(0.0, -pivot, 0.0);
	}
}
