package top.ctnstudio.ringingoodfortune.client.render.entity;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderState;
import top.ctnstudio.ringingoodfortune.client.render.geo.PropGeoRenderer;
import top.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import top.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import top.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;

public class ThrownFirecrackerRenderer<State extends EntityRenderState & GeoRenderState> extends PropGeoRenderer<ThrownFirecracker, State> {
	private static final Identifier MATCH_MODEL = ModGeoResources.model("match_cracker");
	private static final Identifier MATCH_TEXTURE = ModGeoResources.texture("match_cracker");

	public ThrownFirecrackerRenderer(EntityRendererProvider.Context context) {
		this(context, false);
	}

	public ThrownFirecrackerRenderer(EntityRendererProvider.Context context, boolean large) {
		super(context, large ? new SimpleGeoModel<>("big_firecrackers") : new ThrownFirecrackerGeoModel(), 0.15F);
	}

	private static final DataTicket<Boolean> MATCH = DataTicket.create("ring_in_good_fortune:match", Boolean.class);

	@Override
	public void addRenderData(ThrownFirecracker entity, Void unused, State state, float partialTick) {
		super.addRenderData(entity, unused, state, partialTick);
		state.addGeckolibData(MATCH, entity.isMatchCracker());
		Vec3 center = entity.getBoundingBox().getCenter();
		int raised = LevelRenderer.getLightCoords(entity.level(),
				BlockPos.containing(center.x, Math.max(center.y, entity.getY()) + 0.18, center.z));
		int blockLight = Math.max(LightCoordsUtil.block(state.lightCoords), LightCoordsUtil.block(raised));
		int skyLight = Math.max(LightCoordsUtil.sky(state.lightCoords), LightCoordsUtil.sky(raised));
		state.lightCoords = LightCoordsUtil.pack(blockLight, skyLight);
	}

	private static final class ThrownFirecrackerGeoModel extends SimpleGeoModel<ThrownFirecracker> {
		private ThrownFirecrackerGeoModel() {
			super("firecracker");
		}

		@Override
		public Identifier getModelResource(GeoRenderState state) {
			return state.getOrDefaultGeckolibData(MATCH, false) ? MATCH_MODEL : super.getModelResource(state);
		}

		@Override
		public Identifier getTextureResource(GeoRenderState state) {
			return state.getOrDefaultGeckolibData(MATCH, false) ? MATCH_TEXTURE : super.getTextureResource(state);
		}
	}
}
