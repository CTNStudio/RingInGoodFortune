package top.ctnstudio.ringingoodfortune.client.decoration;

import com.mojang.math.Axis;
import top.ctnstudio.ringingoodfortune.common.firework.LongFireworkTubeItem;
import org.joml.Quaternionf;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.CameraType;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import top.ctnstudio.ringingoodfortune.client.effect.IgnitionSparks;
import top.ctnstudio.ringingoodfortune.common.decoration.IncenseItem;
import top.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerItem;
import top.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;
import top.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import top.ctnstudio.ringingoodfortune.registry.ModItems;

import java.util.Map;
import java.util.WeakHashMap;

public final class HeldEffects {
	private enum Effect { INCENSE, FIREWORK_SPARKLER, CRACKER }

	private static final Map<Player, long[]> LAST_EMISSION = new WeakHashMap<>();

	public static void pose(ModelPart arm, ItemStack stack, boolean left, float time) {
		if (stack.getItem() instanceof LongFireworkTubeItem) {
			arm.xRot = -1.38F;
			arm.yRot = left ? -0.06F : 0.06F;
			arm.zRot = 0;
			return;
		}
		if (!(stack.getItem() instanceof SparklerItem) && !(stack.getItem() instanceof IncenseItem)) return;
		float wave = SparklerItem.isLit(stack) ? (float) Math.sin(time * 0.15F) : 0;
		arm.xRot = -1.25F + wave * 0.11F;
		arm.yRot = (left ? -1 : 1) * (0.12F + wave * 0.23F);
	}

	static boolean matchesView(CameraType camera, boolean localCamera, boolean firstPersonPass) {
		return firstPersonPass == (localCamera && camera.isFirstPerson());
	}

	static boolean matchesView(Minecraft minecraft, Player player, boolean firstPersonPass) {
		boolean localCamera = player == minecraft.player && minecraft.getCameraEntity() == player;
		return matchesView(minecraft.options.getCameraType(), localCamera, firstPersonPass);
	}

	public static boolean thirdPerson(Player player, ItemStack stack, HumanoidArm arm, PoseStack poses,
	                                  MultiBufferSource buffers, int light) {
		if (stack.getItem() instanceof LongFireworkTubeItem) {
			int side = arm == HumanoidArm.LEFT ? -1 : 1;
			poses.translate(-side / 16.0, -2.0 / 16, 10.0 / 16);
			poses.mulPose(Axis.YP.rotationDegrees(-180));
			poses.mulPose(Axis.XP.rotationDegrees(90));
			poses.translate(-side * 0.025, -0.34, -0.215);
			poses.mulPose(Axis.XP.rotationDegrees(-16 - player.getXRot()));
			poses.scale(1.0F, 1.18F, 1.0F);
			SparklerModel.shoulderTube.draw(poses, buffers, light);
			return true;
		}
		boolean sparkler = stack.getItem() instanceof SparklerItem;
		if (sparkler || stack.getItem() instanceof IncenseItem) {
			poses.translate(0, 5.0F / 16, 1.0F / 16);
			poses.scale(0.85F, 0.85F, 0.85F);
			var tip = SparklerModel.render(stack, player.level().getGameTime(), poses, buffers, light);
			if (SparklerItem.isLit(stack) || IncenseItem.isLit(stack)) {
				emit(player, arm, tip, sparkler ? Effect.FIREWORK_SPARKLER : Effect.INCENSE, false);
			}
			return true;
		}
		if (!ModDataComponents.FUSE.has(stack)) return false;
		Vector3f tip;
		if (stack.is(ModItems.FIRECRACKER_LARGE.get())) {
			tip = new Vector3f(0, 0.25F + 0.375F * 7 / 16, 0);
		} else if (stack.getItem() instanceof FirecrackerItem) {
			tip = new Vector3f(0.55F * 4.5F / 16, (3 + 0.55F * 6.5F) / 16, 1.0F / 16);
		} else return false;
		poses.last().pose().transformPosition(tip);
		emit(player, arm, tip, Effect.CRACKER, false);
		return false;
	}

	private static double worldFov = 70;
	private static double handFov = 70;

	public static void fieldOfView(boolean world, double degrees) {
		if (world) worldFov = degrees;
		else handFov = degrees;
	}

	static void firstPerson(Player player, boolean left, boolean sparkler, Vector3f tip) {
		float scale = (float) (Math.tan(Math.toRadians(worldFov) * 0.5) / Math.tan(Math.toRadians(handFov) * 0.5));
		var rotation = Minecraft.getInstance().gameRenderer.getMainCamera().rotation();
		toCameraOffset(tip, rotation, scale);
		emit(player, left ? HumanoidArm.LEFT : HumanoidArm.RIGHT, tip, sparkler ? Effect.FIREWORK_SPARKLER : Effect.INCENSE, true);
	}

	static void toCameraOffset(Vector3f tip, Quaternionf rotation, float scale) {
		tip.mul(scale, scale, 1);
		rotation.transform(tip);
	}

	private static void emit(Player player, HumanoidArm arm, Vector3f tip, Effect effect, boolean firstPerson) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.isPaused() || minecraft.level != player.level() || !matchesView(minecraft, player, firstPerson)) return;
		if (!firstPerson && player == minecraft.player && minecraft.screen != null) return;
		var camera = minecraft.gameRenderer.getMainCamera();
		if (!firstPerson) tip.rotate(camera.rotation());
		Vec3 position = camera.getPosition().add(tip.x, tip.y, tip.z);
		if (player.distanceToSqr(position) > 16) return;
		long now = player.level().getGameTime();
		long[] last = LAST_EMISSION.computeIfAbsent(player, ignored -> new long[]{-1, -1});
		if (last[arm.ordinal()] == now) return;
		last[arm.ordinal()] = now;
		if (effect == Effect.INCENSE) {
			var flame = minecraft.particleEngine.createParticle(ParticleTypes.FLAME, position.x, position.y, position.z, 0, 0, 0);
			if (flame != null) flame.scale(0.75F);
			if (now % 4 == 0) {
				var smoke = minecraft.particleEngine.createParticle(ParticleTypes.SMOKE, position.x, position.y, position.z, 0, 0.01, 0);
				if (smoke != null) smoke.scale(0.5F);
			}
		} else if (now % 2 == 0) {
			if (effect == Effect.FIREWORK_SPARKLER) IgnitionSparks.emitSparkler(player.level(), position);
			else IgnitionSparks.emit(player.level(), position);
		}
	}
}
