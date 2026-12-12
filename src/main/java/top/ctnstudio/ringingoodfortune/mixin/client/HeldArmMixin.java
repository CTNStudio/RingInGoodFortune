package top.ctnstudio.ringingoodfortune.mixin.client;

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
import top.ctnstudio.ringingoodfortune.client.decoration.HeldEffects;

@Mixin(HumanoidModel.class)
public abstract class HeldArmMixin {
	@Shadow @Final public ModelPart leftArm;
	@Shadow @Final public ModelPart rightArm;

	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
	private void ringInGoodFortune$raiseArms(HumanoidRenderState state, CallbackInfo callback) {
		if (!(state instanceof AvatarRenderState)) return;
		HeldEffects.pose(leftArm, state.leftHandItemStack, true, state.ageInTicks);
		HeldEffects.pose(rightArm, state.rightHandItemStack, false, state.ageInTicks);
	}
}
