package top.ctnstudio.ringingoodfortune.client.render.entity;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.entity.firework.TwoStageFirecrackerEntity;
import top.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;

public final class TwoStageFirecrackerModel extends GeoModel<TwoStageFirecrackerEntity> {
	private static final ResourceLocation MODEL = ModGeoResources.model("firecracker_two_stage");
	private static final ResourceLocation TEXTURE = ModGeoResources.texture("firecracker_two_stage");
	private static final ResourceLocation ANIMATION = RingInGoodFortune.identifier("animations/entity/firecracker/two_stage.animation.json");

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
