package top.ctnstudio.ringingoodfortune.client.render.item;

import top.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;
import top.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class FirecrackerFuseBar {
	private static final int BAR_WIDTH = 13;

	public static void draw(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
		var level = Minecraft.getInstance().level;
		var fuse = stack.get(ModDataComponents.FUSE.get());
		if (level == null || (fuse == null && !stack.has(ModDataComponents.SPARKLER_REMAINING.get()))) {
			return;
		}

		float fraction = stack.getItem() instanceof SparklerItem
				? SparklerItem.remaining(stack, level.getGameTime()) / (float) SparklerItem.BURN_DURATION
				: Mth.clamp(fuse.remaining(level.getGameTime()) / (float) fuse.duration(), 0, 1);
		int width = Math.round(BAR_WIDTH * fraction);
		graphics.fill(x, y, x + BAR_WIDTH, y + 2, 0xFF000000);
		if (width > 0) {
			int color = 0xFF000000 | Mth.hsvToRgb(fraction / 3.0F, 1.0F, 1.0F);
			graphics.fill(x, y, x + width, y + 1, color);
		}
	}
}
