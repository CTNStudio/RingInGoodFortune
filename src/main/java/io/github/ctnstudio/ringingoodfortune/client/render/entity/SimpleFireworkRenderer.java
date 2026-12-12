package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import io.github.ctnstudio.ringingoodfortune.client.render.geo.PropGeoRenderer;
import io.github.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock.Kind;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.SimpleFireworkEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public final class SimpleFireworkRenderer<State extends EntityRenderState & GeoRenderState> extends PropGeoRenderer<SimpleFireworkEntity, State> {
	private static final String CRACKER_BONE_PREFIX = "cracker_";

	public SimpleFireworkRenderer(EntityRendererProvider.Context context, Kind kind) {
		super(context, new SimpleGeoModel<>(kind.getSerializedName()), 0.22F);
	}

	private static final DataTicket<Integer> POPPED = DataTicket.create("ring_in_good_fortune:popped", Integer.class);

	@Override
	public void addRenderData(SimpleFireworkEntity entity, Void unused, State state, float partialTick) {
		super.addRenderData(entity, unused, state, partialTick);
		if (entity.kind() == Kind.FIRECRACKER_STRING) state.addGeckolibData(POPPED, entity.getPoppedCount());
	}

	@Override
	public void adjustModelBonesForRender(RenderPassInfo<State> pass, BoneSnapshots snapshots) {
		super.adjustModelBonesForRender(pass, snapshots);
		int count = pass.renderState().getOrDefaultGeckolibData(POPPED, 0);
		for (int index = 0; index < count; index++) {
			snapshots.ifPresent(CRACKER_BONE_PREFIX + index, bone -> bone.skipRender(true));
		}
	}
}
