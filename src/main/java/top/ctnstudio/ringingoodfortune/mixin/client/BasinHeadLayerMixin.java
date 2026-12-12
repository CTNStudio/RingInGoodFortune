package top.ctnstudio.ringingoodfortune.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.ctnstudio.ringingoodfortune.client.decoration.BasinHeadwear;

@Mixin(CustomHeadLayer.class)
public abstract class BasinHeadLayerMixin {
	@Inject(method = "submit", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/entity/layers/CustomHeadLayer;translateToHead(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/entity/layers/CustomHeadLayer$Transforms;)V"), cancellable = true)
	private void ringInGoodFortune$headwear(PoseStack poses, SubmitNodeCollector buffers, int light,
	                                      LivingEntityRenderState state, float yaw, float pitch, CallbackInfo callback) {
		var headwear = state.getRenderData(BasinHeadwear.WORN);
		if (headwear == null) return;
		headwear.render(poses, buffers, light);
		poses.popPose();
		callback.cancel();
	}
}
