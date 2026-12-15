package top.ctnstudio.yearecho.client.render.entity;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.entity.firework.TwoStageFirecrackerEntity;
import top.ctnstudio.yearecho.common.resource.ModGeoResources;

public final class TwoStageFirecrackerModel extends GeoModel<TwoStageFirecrackerEntity> {
	private static final ResourceLocation MODEL = ModGeoResources.model("firecracker_two_stage");
	private static final ResourceLocation TEXTURE = ModGeoResources.texture("firecracker_two_stage");
	private static final ResourceLocation ANIMATION = YearEcho.identifier("animations/entity/firecracker/two_stage.animation.json");

	@Override
	public ResourceLocation getModelResource(TwoStageFirecrackerEntity animatable) {
		return MODEL;
	}

	@Override
	public ResourceLocation getTextureResource(TwoStageFirecrackerEntity animatable) {
		return TEXTURE;
	}

	@Override
	public ResourceLocation getAnimationResource(TwoStageFirecrackerEntity animatable) {
		return ANIMATION;
	}
}
