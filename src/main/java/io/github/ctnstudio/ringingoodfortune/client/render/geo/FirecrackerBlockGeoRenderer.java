package io.github.ctnstudio.ringingoodfortune.client.render.geo;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoBlockRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import io.github.ctnstudio.ringingoodfortune.client.effect.firecracker.FirecrackerEffects;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
import io.github.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

public class FirecrackerBlockGeoRenderer<State extends BlockEntityRenderState & GeoRenderState> extends GeoBlockRenderer<FirecrackerBlockEntity, State> {
	private static final Identifier MATCH_MODEL = ModGeoResources.model("match_cracker");
	private static final Identifier MATCH_TEXTURE = ModGeoResources.texture("match_cracker");
	private static final Identifier WATER_TEXTURE = ModGeoResources.texture("water_firecracker");

	private final Map<FirecrackerBlockEntity, Long> lastSpark = new WeakHashMap<>();

	public FirecrackerBlockGeoRenderer(BlockEntityRendererProvider.Context context) {
		super(context, new FirecrackerGeoModel());
	}

	private static final DataTicket<Boolean> MATCH = DataTicket.create("ring_in_good_fortune:match", Boolean.class);
	private static final DataTicket<Boolean> WATER = DataTicket.create("ring_in_good_fortune:water", Boolean.class);

	@Override
	public void addRenderData(FirecrackerBlockEntity block, Void unused, State state, float partialTick) {
		super.addRenderData(block, unused, state, partialTick);
		state.addGeckolibData(MATCH, block.getBlockState().is(ModBlocks.MATCH_CRACKER.get()));
		state.addGeckolibData(WATER, block.getBlockState().is(ModBlocks.WATER_FIRECRACKER.get()));

		Level level = block.getLevel();
		if (level == null || !block.getBlockState().getValue(FirecrackerBlock.LIT)) {
			return;
		}

		long now = level.getGameTime();
		if (now % 3 == 0 && !Long.valueOf(now).equals(lastSpark.put(block, now))) {
			boolean match = block.getBlockState().is(ModBlocks.MATCH_CRACKER.get());
			Vec3 offset = match ? new Vec3(0.5, 0.16, 0.10)
					: new Vec3(0.5, ModEntityTypes.FIRECRACKER_BOUNDS.maxY, 0.5);
			FirecrackerEffects.spark(level, Vec3.atLowerCornerOf(block.getBlockPos()).add(offset));
		}
	}

	private static final class FirecrackerGeoModel extends SimpleGeoModel<FirecrackerBlockEntity> {
		private FirecrackerGeoModel() {
			super("firecracker");
		}

		@Override
		public Identifier getModelResource(GeoRenderState state) {
			return state.getOrDefaultGeckolibData(MATCH, false) ? MATCH_MODEL : super.getModelResource(state);
		}

		@Override
		public Identifier getTextureResource(GeoRenderState state) {
			if (state.getOrDefaultGeckolibData(WATER, false)) return WATER_TEXTURE;
			return state.getOrDefaultGeckolibData(MATCH, false) ? MATCH_TEXTURE : super.getTextureResource(state);
		}
	}
}
