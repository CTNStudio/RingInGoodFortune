package top.ctnstudio.yearecho.client.decoration;

import com.mojang.math.Axis;
import top.ctnstudio.yearecho.common.firework.LongFireworkTubeItem;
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
import top.ctnstudio.yearecho.client.effect.firecracker.FirecrackerEffects;
import top.ctnstudio.yearecho.network.clientbound.FirecrackerBurstPayload.Style;
import top.ctnstudio.yearecho.network.clientbound.HeldTubeLaunchPayload;
import top.ctnstudio.yearecho.client.effect.IgnitionSparks;
import top.ctnstudio.yearecho.common.decoration.IncenseItem;
import top.ctnstudio.yearecho.common.item.firecracker.FirecrackerItem;
import top.ctnstudio.yearecho.common.item.firecracker.SparklerItem;
import top.ctnstudio.yearecho.registry.YearEchoDataComponents;
import top.ctnstudio.yearecho.registry.YearEchoItems;

import java.util.Map;
import java.util.WeakHashMap;

public final class HeldEffects {
	private enum Effect { INCENSE, FIREWORK_SPARKLER, CRACKER, TUBE }
	private record TubeMouth(Vec3 position, long tick, boolean firstPerson) {}
	private static final Map<Player, TubeMouth[]> TUBE_MOUTHS = new WeakHashMap<>();

	private static final Map<Player, long[]> LAST_EMISSION = new WeakHashMap<>();

	public static void pose(ModelPart arm, ItemStack stack, boolean left, float time, float pitch) {
		if (stack.getItem() instanceof LongFireworkTubeItem) {
			arm.xRot = (float) Math.toRadians(pitch - 90.0F);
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
			poses.scale(1.0F, 1.18F, 1.0F);
			SparklerModel.shoulderTube.draw(poses, buffers, light);
			tubeMouth(player, arm, poses, false);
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
		if (!stack.has(YearEchoDataComponents.FUSE.get())) return false;
		Vector3f tip;
		if (stack.is(YearEchoItems.FIRECRACKER_LARGE.get())) {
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

	public static void launchTube(HeldTubeLaunchPayload payload) {
		Minecraft client = Minecraft.getInstance();
		if (client.level == null || !(client.level.getEntity(payload.playerId()) instanceof Player player)) return;
		TubeMouth[] mouths = TUBE_MOUTHS.get(player);
		if (mouths == null) return;
		HumanoidArm arm = payload.offhand() ? player.getMainArm().getOpposite() : player.getMainArm();
		TubeMouth mouth = mouths[arm.ordinal()];
		if (mouth == null || client.level.getGameTime() - mouth.tick() > 2
				|| !matchesView(client, player, mouth.firstPerson())) return;
		FirecrackerEffects.burst(client.level, mouth.position(), Style.TUBE_LAUNCH);
	}

	static void tubeMouth(Player player, HumanoidArm arm, PoseStack poses, boolean firstPerson) {
		Vector3f tip = SparklerModel.tubeMouth(poses);
		if (firstPerson) projectHand(tip);
		emit(player, arm, tip, Effect.TUBE, firstPerson);
	}

	static void firstPerson(Player player, boolean left, boolean sparkler, Vector3f tip) {
		projectHand(tip);
		emit(player, left ? HumanoidArm.LEFT : HumanoidArm.RIGHT, tip, sparkler ? Effect.FIREWORK_SPARKLER : Effect.INCENSE, true);
	}

	private static void projectHand(Vector3f tip) {
		float scale = (float) (Math.tan(Math.toRadians(worldFov) * 0.5) / Math.tan(Math.toRadians(handFov) * 0.5));
		var rotation = Minecraft.getInstance().gameRenderer.getMainCamera().rotation();
		toCameraOffset(tip, rotation, scale);
	}

	static void toCameraOffset(Vector3f tip, Quaternionf rotation, float scale) {
		rotation.transformInverse(tip);
		tip.mul(scale, scale, 1);
		rotation.transform(tip);
	}

	private static void emit(Player player, HumanoidArm arm, Vector3f tip, Effect effect, boolean firstPerson) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.isPaused() || minecraft.level != player.level() || !matchesView(minecraft, player, firstPerson)) return;
		if (!firstPerson && player == minecraft.player && minecraft.screen != null) return;
		var camera = minecraft.gameRenderer.getMainCamera();
		Vec3 position = camera.getPosition().add(tip.x, tip.y, tip.z);
		if (player.distanceToSqr(position) > 16) return;
		long now = player.level().getGameTime();
		// Keep the last rendered mouth for the final shot, which consumes the held stack.
		if (effect == Effect.TUBE) {
			TubeMouth[] mouths = TUBE_MOUTHS.computeIfAbsent(player, ignored -> new TubeMouth[2]);
			mouths[arm.ordinal()] = new TubeMouth(position, now, firstPerson);
			return;
		}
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
