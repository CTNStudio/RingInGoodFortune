package top.ctnstudio.ringingoodfortune.client.render.hud;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.registry.RGFItems;

public final class BasinOverlay {
	private static final Identifier IRON_BASIN_BLUR = RingInGoodFortune.id("textures/misc/iron_basin_blur.png");
	private static final Identifier IRON_BUCKET_BLUR = RingInGoodFortune.id("textures/misc/iron_bucket_blur.png");

	public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft minecraft = Minecraft.getInstance();
		Player player = minecraft.player;
		if (player == null || !minecraft.options.getCameraType().isFirstPerson()) {
			return;
		}

		ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
		Identifier texture;
		if (head.is(RGFItems.IRON_BASIN.get())) {
			texture = IRON_BASIN_BLUR;
		} else if (head.is(Items.BUCKET)) {
			texture = IRON_BUCKET_BLUR;
		} else {
			return;
		}

		graphics.blit(texture, 0, 0, graphics.guiWidth(), graphics.guiHeight(), 0.0F, 0.0F, 1.0F, 1.0F);
	}
}
