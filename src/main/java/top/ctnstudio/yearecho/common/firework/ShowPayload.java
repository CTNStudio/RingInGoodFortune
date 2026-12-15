package top.ctnstudio.yearecho.common.firework;

import net.minecraft.core.BlockPos;

public record ShowPayload(BlockPos pos, int revision, String data) {
}
