package top.ctnstudio.yearecho.common.decoration;

import net.minecraft.core.BlockPos;

public record PaperPayload(BlockPos pos, int revision, String data) {
}
