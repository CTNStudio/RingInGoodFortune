package top.ctnstudio.ringingoodfortune.client.render.geo;

import top.ctnstudio.ringingoodfortune.client.effect.FuseSound;
import top.ctnstudio.ringingoodfortune.client.effect.IgnitionSparks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import top.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
import top.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import top.ctnstudio.ringingoodfortune.registry.ModBlocks;

import java.util.Map;
import java.util.WeakHashMap;

public class FirecrackerBlockGeoRenderer implements BlockEntityRenderer<FirecrackerBlockEntity> {
	private static final ResourceLocation MATCH_TEXTURE = ModGeoResources.texture("firecracker_match");

	private final GeoBlockRenderer<FirecrackerBlockEntity> renderer;
	private final Map<FirecrackerBlockEntity, Long> lastSpark = new WeakHashMap<>();

	public FirecrackerBlockGeoRenderer(BlockEntityRendererProvider.Context context) {
		renderer = new GeoBlockRenderer<>(new FirecrackerGeoModel());
	}

	@SuppressWarnings("UnstableApiUsage")
	@Override
	public void render(
			@NotNull FirecrackerBlockEntity block,
			float partialTick,
			@NotNull PoseStack pose,
			@NotNull MultiBufferSource buffers,
			int light,
			int overlay) {
		renderer.render(block, partialTick, pose, buffers, light, overlay);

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
		public ResourceLocation getTextureResource(FirecrackerBlockEntity animatable) {
			return animatable.getBlockState().is(ModBlocks.FIRECRACKER_MATCH.get())
					? MATCH_TEXTURE : super.getTextureResource(animatable);
		}
	}
}
