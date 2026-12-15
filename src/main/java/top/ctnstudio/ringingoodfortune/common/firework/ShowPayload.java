package top.ctnstudio.ringingoodfortune.common.firework;

import net.minecraft.core.BlockPos;

public record ShowPayload(BlockPos pos, int revision, String data) {
}
