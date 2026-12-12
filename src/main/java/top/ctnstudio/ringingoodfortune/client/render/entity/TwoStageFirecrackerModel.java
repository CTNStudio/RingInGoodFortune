package top.ctnstudio.ringingoodfortune.client.render.entity;

import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import org.jspecify.annotations.NonNull;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.entity.firework.TwoStageFirecrackerEntity;
import top.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;

public final class TwoStageFirecrackerModel extends GeoModel<TwoStageFirecrackerEntity> {
	private static final Identifier MODEL = ModGeoResources.model("two_stage_firecracker");
	private static final Identifier TEXTURE = ModGeoResources.texture("two_stage_firecracker");
	private static final Identifier ANIMATION =
			RingInGoodFortune.id("entity/two_stage_firecracker");

	@Override
	public @NonNull Identifier getModelResource(@NonNull GeoRenderState renderState) {
		return MODEL;
	}

	@Override
	public @NonNull Identifier getTextureResource(@NonNull GeoRenderState renderState) {
		return TEXTURE;
	}

	@Override
	public @NonNull Identifier getAnimationResource(@NonNull TwoStageFirecrackerEntity animatable) {
		return ANIMATION;
	}
}
