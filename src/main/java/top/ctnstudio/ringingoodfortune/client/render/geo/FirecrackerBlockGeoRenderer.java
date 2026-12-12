package top.ctnstudio.ringingoodfortune.client.render.geo;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoBlockRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import top.ctnstudio.ringingoodfortune.client.effect.firecracker.FirecrackerEffects;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import top.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
import top.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import top.ctnstudio.ringingoodfortune.registry.RGFBlocks;
import top.ctnstudio.ringingoodfortune.registry.RGFEntityTypes;

import java.util.Map;
import java.util.WeakHashMap;

public class FirecrackerBlockGeoRenderer extends GeoBlockRenderer<FirecrackerBlockEntity, GeoBlockRenderState> {
	private static final Identifier MATCH_MODEL = ModGeoResources.model("match_cracker");
	private static final Identifier MATCH_TEXTURE = ModGeoResources.texture("match_cracker");
	private static final Identifier WATER_TEXTURE = ModGeoResources.texture("water_firecracker");
	private static final DataTicket<Identifier> MODEL = DataTicket.create("rig_firecracker_model", Identifier.class);
	private static final DataTicket<Identifier> TEXTURE = DataTicket.create("rig_firecracker_texture", Identifier.class);

	private final Map<FirecrackerBlockEntity, Long> lastSpark = new WeakHashMap<>();

	public FirecrackerBlockGeoRenderer(BlockEntityRendererProvider.Context context) {
		super(context, new FirecrackerGeoModel());
	}

	@SuppressWarnings("UnstableApiUsage")
	@Override
	public @NonNull GeoBlockRenderState createRenderState() {
		return new GeoBlockRenderState();
	}

	@Override
	public void extractRenderState(
			@NonNull FirecrackerBlockEntity blockEntity,
			@NonNull GeoBlockRenderState renderState,
			float partialTick,
			@NonNull Vec3 cameraPosition,
			ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(blockEntity, renderState, partialTick, cameraPosition, breakProgress);
		boolean match = blockEntity.getBlockState().is(RGFBlocks.MATCH_CRACKER.get());
		boolean water = blockEntity.getBlockState().is(RGFBlocks.WATER_FIRECRACKER.get());
		renderState.addGeckolibData(MODEL, match ? MATCH_MODEL : ModGeoResources.model("firecracker"));
		renderState.addGeckolibData(TEXTURE, match ? MATCH_TEXTURE
				: water ? WATER_TEXTURE : ModGeoResources.texture("firecracker"));

		Level level = blockEntity.getLevel();
		if (level == null || !blockEntity.getBlockState().getValue(FirecrackerBlock.LIT)) {
			return;
		}
		long now = level.getGameTime();
		if (now % 3 == 0 && !Long.valueOf(now).equals(lastSpark.put(blockEntity, now))) {
			Vec3 offset = match ? new Vec3(0.5, 0.16, 0.10)
					: new Vec3(0.5, RGFEntityTypes.FIRECRACKER_BOUNDS.maxY, 0.5);
			FirecrackerEffects.spark(level, Vec3.atLowerCornerOf(blockEntity.getBlockPos()).add(offset));
		}
	}

	@SuppressWarnings("NullableProblems")
	private static final class FirecrackerGeoModel extends GeoModel<FirecrackerBlockEntity> {
		@Override
		public @Nullable Identifier getModelResource(GeoRenderState renderState) {
			return renderState.getGeckolibData(MODEL);
		}

		@Override
		public @Nullable Identifier getTextureResource(GeoRenderState renderState) {
			return renderState.getGeckolibData(TEXTURE);
		}

		@Override
		public @NonNull Identifier getAnimationResource(@NotNull FirecrackerBlockEntity animatable) {
			return SimpleGeoModel.EMPTY_ANIMATION;
		}
	}
}
