package top.ctnstudio.ringingoodfortune.client.decoration;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import top.ctnstudio.ringingoodfortune.common.decoration.IncenseItem;
import top.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;

public final class SparklerHand {

	public static void render(RenderHandEvent event) {
		var stack = event.getItemStack();
		boolean sparkler = stack.getItem() instanceof SparklerItem;
		if (!sparkler && !(stack.getItem() instanceof IncenseItem)) return;
		Minecraft minecraft = Minecraft.getInstance();
		var player = minecraft.player;
		if (player == null || !HeldEffects.matchesView(minecraft, player, true)) return;
		event.setCanceled(true);
		boolean left = (event.getHand() == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.LEFT);
		int side = left ? -1 : 1;
		boolean lit = SparklerItem.isLit(stack) || IncenseItem.isLit(stack);
		float time = player.tickCount + event.getPartialTick();
		float wave = sparkler && lit ? (float) Math.sin(time * 0.15F) : 0;
		float swing = (float) Math.sin(Math.PI * Math.sqrt(event.getSwingProgress()));
		PoseStack poses = event.getPoseStack();
		poses.pushPose();
		poses.translate(side * (0.35 - 0.09 * swing), -0.32 - event.getEquipProgress() * 0.55, -0.62);
		poses.mulPose(Axis.ZP.rotationDegrees(side * (22 + 15 * wave + 24 * swing)));
		poses.mulPose(Axis.XP.rotationDegrees(-22 - 14 * swing - 6 * wave * wave));
		poses.scale(0.64F, 0.64F, 0.64F);
		poses.translate(0, 0.29, 0);
		float height = HeldEffects.INCENSE_TIP;
		if (sparkler) {
			height = SparklerModel.render(stack, player.level().getGameTime(), poses, event.getMultiBufferSource(), event.getPackedLight());
		} else {
			minecraft.getEntityRenderDispatcher().getItemInHandRenderer().renderItem(player, stack, ItemDisplayContext.FIXED,
					left, poses, event.getMultiBufferSource(), event.getPackedLight());
		}
		if (lit) HeldEffects.firstPerson(player, left, sparkler, poses, height);
		poses.popPose();
	}
}
