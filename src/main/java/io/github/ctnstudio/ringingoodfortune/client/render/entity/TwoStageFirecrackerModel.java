package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.TwoStageFirecrackerEntity;
import io.github.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import net.minecraft.resources.Identifier;

public final class TwoStageFirecrackerModel extends GeoModel<TwoStageFirecrackerEntity> {
	private static final Identifier MODEL = ModGeoResources.model("two_stage_firecracker");
	private static final Identifier TEXTURE = ModGeoResources.texture("two_stage_firecracker");
	private static final Identifier ANIMATION = RingInGoodFortune.identifier("entity/two_stage_firecracker");

	@Override
	public Identifier getModelResource(GeoRenderState state) {
		return MODEL;
	}

	@Override
	public Identifier getTextureResource(GeoRenderState state) {
		return TEXTURE;
	}

	@Override
	public Identifier getAnimationResource(TwoStageFirecrackerEntity animatable) {
		return ANIMATION;
	}
}
