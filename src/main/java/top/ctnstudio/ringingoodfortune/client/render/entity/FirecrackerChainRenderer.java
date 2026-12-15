package top.ctnstudio.ringingoodfortune.client.render.entity;

import top.ctnstudio.ringingoodfortune.common.resource.FireworkLocators;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import top.ctnstudio.ringingoodfortune.client.render.geo.PropGeoRenderer;
import top.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import top.ctnstudio.ringingoodfortune.common.entity.firework.FirecrackerChainEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public final class FirecrackerChainRenderer<State extends EntityRenderState & GeoRenderState> extends PropGeoRenderer<FirecrackerChainEntity, State> {

	public FirecrackerChainRenderer(EntityRendererProvider.Context context) {
		super(context, new SimpleGeoModel<>("firecracker_chain"), 0.22F);
	}

	private static final DataTicket<Integer> POPPED = DataTicket.create("ring_in_good_fortune:popped", Integer.class);

	@Override
	public void addRenderData(FirecrackerChainEntity entity, Void unused, State state, float partialTick) {
		super.addRenderData(entity, unused, state, partialTick);
		state.addGeckolibData(POPPED, entity.getPoppedCount());
	}

	@Override
	public void adjustModelBonesForRender(RenderPassInfo<State> pass, BoneSnapshots snapshots) {
		super.adjustModelBonesForRender(pass, snapshots);
		int count = pass.renderState().getOrDefaultGeckolibData(POPPED, 0);
		for (int index = 0; index < count; index++) {
			snapshots.ifPresent(FireworkLocators.segment(index), bone -> bone.skipRender(true));
		}
	}
}
