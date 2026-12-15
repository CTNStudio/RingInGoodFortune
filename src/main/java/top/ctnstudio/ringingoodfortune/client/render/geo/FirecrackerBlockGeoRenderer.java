package top.ctnstudio.ringingoodfortune.client.render.geo;

import top.ctnstudio.ringingoodfortune.client.effect.FuseSound;
import top.ctnstudio.ringingoodfortune.client.effect.IgnitionSparks;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoBlockRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import top.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
import top.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import top.ctnstudio.ringingoodfortune.registry.ModBlocks;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

public class FirecrackerBlockGeoRenderer<State extends BlockEntityRenderState & GeoRenderState> extends GeoBlockRenderer<FirecrackerBlockEntity, State> {
	private static final Identifier MATCH_TEXTURE = ModGeoResources.texture("firecracker_match");

	private final Map<FirecrackerBlockEntity, Long> lastSpark = new WeakHashMap<>();

	public FirecrackerBlockGeoRenderer(BlockEntityRendererProvider.Context context) {
		super(context, new FirecrackerGeoModel());
	}

	private static final DataTicket<Boolean> MATCH = DataTicket.create("ring_in_good_fortune:match", Boolean.class);

	@Override
	public void addRenderData(FirecrackerBlockEntity block, Void unused, State state, float partialTick) {
		super.addRenderData(block, unused, state, partialTick);
		state.addGeckolibData(MATCH, block.getBlockState().is(ModBlocks.FIRECRACKER_MATCH.get()));

		Level level = block.getLevel();
		if (level == null || !block.getBlockState().getValue(FirecrackerBlock.LIT)) {
			return;
		}

		long now = level.getGameTime();
		if (now % 3 == 0 && !Long.valueOf(now).equals(lastSpark.put(block, now))) {
			FuseSound.sustain(block, Vec3.atCenterOf(block.getBlockPos()), false);
			IgnitionSparks.emit(level, Vec3.atBottomCenterOf(block.getBlockPos()).add(IgnitionSparks.FIRECRACKER_TIP));
		}
	}

	private static final class FirecrackerGeoModel extends SimpleGeoModel<FirecrackerBlockEntity> {
		private FirecrackerGeoModel() {
			super("firecracker_normal");
		}

		@Override
		public Identifier getTextureResource(GeoRenderState state) {
			return state.getOrDefaultGeckolibData(MATCH, false) ? MATCH_TEXTURE : super.getTextureResource(state);
		}
	}
}
