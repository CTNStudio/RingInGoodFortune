package top.ctnstudio.yearecho.mixin.client;

import net.minecraft.world.entity.player.Player;
import net.minecraft.client.Minecraft;
import top.ctnstudio.yearecho.client.render.granular.GrainPose;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.ctnstudio.yearecho.client.decoration.HeldEffects;

@Mixin(HumanoidModel.class)
public abstract class HeldArmMixin {
	@Shadow @Final public ModelPart body;
	@Shadow @Final public ModelPart leftArm;
	@Shadow @Final public ModelPart rightArm;

	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
	private void yearEcho$raiseArms(HumanoidRenderState state, CallbackInfo callback) {
		if (!(state instanceof AvatarRenderState avatar)) return;
		var level = Minecraft.getInstance().level;
		if (level != null && level.getEntity(avatar.id) instanceof Player player) {
			GrainPose.animate(player, leftArm, rightArm, body, state.ageInTicks, state.xRot);
		}
		HeldEffects.pose(leftArm, state.leftHandItemStack, true, state.ageInTicks, state.xRot);
		HeldEffects.pose(rightArm, state.rightHandItemStack, false, state.ageInTicks, state.xRot);
	}
}
