package top.ctnstudio.yearecho.client.decoration;

import top.ctnstudio.yearecho.common.firework.LongFireworkTubeItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import top.ctnstudio.yearecho.common.decoration.IncenseItem;
import top.ctnstudio.yearecho.common.item.firecracker.SparklerItem;

public final class SparklerHand {

	public static void render(RenderHandEvent event) {
		var stack = event.getItemStack();
		boolean sparkler = stack.getItem() instanceof SparklerItem;
		boolean tube = stack.getItem() instanceof LongFireworkTubeItem;
		if (!tube && !sparkler && !(stack.getItem() instanceof IncenseItem)) return;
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
		if (tube) {
			poses.translate(side * 0.36, -0.24 - event.getEquipProgress() * 0.55, -0.16);
			poses.mulPose(Axis.YP.rotationDegrees(side * 8));
			poses.mulPose(Axis.XP.rotationDegrees(-81));
			poses.scale(0.85F, 1.05F, 0.85F);
			SparklerModel.shoulderTube.draw(poses, event.getSubmitNodeCollector(), event.getPackedLight());
			HeldEffects.tubeMouth(player, left ? HumanoidArm.LEFT : HumanoidArm.RIGHT, poses, true);
			poses.popPose();
			return;
		}
		poses.translate(side * (0.35 - 0.09 * swing), -0.32 - event.getEquipProgress() * 0.55, -0.62);
		poses.mulPose(Axis.ZP.rotationDegrees(side * (22 + 15 * wave + 24 * swing)));
		poses.mulPose(Axis.XP.rotationDegrees(-22 - 14 * swing - 6 * wave * wave));
		poses.scale(0.64F, 0.64F, 0.64F);
		poses.translate(0, 0.29, 0);
		var tip = SparklerModel.render(stack, player.level().getGameTime(), poses, event.getSubmitNodeCollector(), event.getPackedLight());
		if (lit) HeldEffects.firstPerson(player, left, sparkler, tip);
		poses.popPose();
	}
}
