package top.ctnstudio.ringingoodfortune.client.render.blockentity;

import top.ctnstudio.ringingoodfortune.client.effect.FuseSound;
import top.ctnstudio.ringingoodfortune.client.effect.IgnitionSparks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import top.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;

import java.util.Map;
import java.util.WeakHashMap;

public class FirecrackerBlockEntityRenderer implements BlockEntityRenderer<FirecrackerBlockEntity> {
	private final Map<FirecrackerBlockEntity, Long> lastSpark = new WeakHashMap<>();

	@Override
	public void render(
			FirecrackerBlockEntity block,
			float partialTick,
			@NotNull PoseStack pose,
			@NotNull MultiBufferSource buffers,
			int light,
			int overlay) {
		var level = block.getLevel();
		if (level == null || !block.getBlockState().getValue(FirecrackerBlock.LIT)) {
			return;
		}

		long now = level.getGameTime();
		if (now % 3 == 0 && !Long.valueOf(now).equals(lastSpark.put(block, now))) {
			FuseSound.sustain(block, Vec3.atCenterOf(block.getBlockPos()), false);
			IgnitionSparks.emit(level, Vec3.atLowerCornerOf(block.getBlockPos()).add(0.5, 0.16, 0.10));
		}
	}
}
