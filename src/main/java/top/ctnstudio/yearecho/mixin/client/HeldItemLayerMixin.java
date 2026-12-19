package top.ctnstudio.yearecho.mixin.client;

import top.ctnstudio.yearecho.client.render.granular.GranularPass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.ctnstudio.yearecho.client.decoration.HeldEffects;

@Mixin(ItemInHandLayer.class)
public abstract class HeldItemLayerMixin {
	@Inject(method = "submitArmWithItem", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"), cancellable = true)
	private void yearEcho$heldTip(ArmedEntityRenderState state, ItemStackRenderState item, ItemStack stack,
	                                       HumanoidArm arm, PoseStack poses, SubmitNodeCollector collector, int light, CallbackInfo callback) {
		if (!(state instanceof AvatarRenderState avatar)) return;
		var level = Minecraft.getInstance().level;
		if (level != null && level.getEntity(avatar.id) instanceof Player player
				&& (GranularPass.captureHand(player, stack, arm, poses) || HeldEffects.thirdPerson(player, stack, arm, poses, collector, light))) {
			poses.popPose();
			callback.cancel();
		}
	}
}
