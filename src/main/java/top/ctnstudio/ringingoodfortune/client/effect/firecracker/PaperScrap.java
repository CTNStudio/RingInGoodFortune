package top.ctnstudio.ringingoodfortune.client.effect.firecracker;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

final class PaperScrap {
	private static final int MAX_FLIGHT_TICKS = 20 * 20;
	private static final int REST_LIFETIME = 60 * 20;
	private static final int[] REDS = {0xe72c1e, 0xc41b18, 0xd92418, 0xfb4932, 0xa71412};
	final int color;
	final double halfWidth, halfLength, lift;
	private final double flutter, phase;
	private final int checkOffset;
	Vec3 previous, position;
	double oldYaw, yaw, oldTilt, tilt;
	private Vec3 velocity;
	private double spin;
	int light;
	private int age;
	private int expires = -1;
	boolean resting;

	PaperScrap(Level level, Vec3 origin, RandomSource random) {
		previous = position = origin;
		updateLight(level, BlockPos.containing(origin));
		color = REDS[random.nextInt(REDS.length)];
		checkOffset = random.nextInt(5);
		halfWidth = 0.013 + random.nextDouble() * 0.017;
		halfLength = halfWidth * (1.2 + random.nextDouble() * 1.1);
		lift = 0.002 + random.nextDouble() * 0.003;
		flutter = 0.25 + random.nextDouble() * 0.25;
		phase = random.nextDouble() * Math.PI * 2;
		oldYaw = yaw = random.nextDouble() * Math.PI * 2;
		oldTilt = tilt = phase;
		velocity = new Vec3(Math.cos(phase), 0, Math.sin(phase)).scale(0.08 + random.nextDouble() * 0.31)
				.add(0, 0.09 + random.nextDouble() * 0.23, 0);
		spin = random.nextDouble() * 1.5 - 0.75;
	}

	void kick(Vec3 delta, double strength) {
		resting = false;
		velocity = velocity.add(delta.normalize().scale(strength)).add(0, strength * 0.8, 0);
		spin = Math.copySign(2.5 * strength, Math.sin(phase));
	}

	int opacity() {
		return expires < 0 ? 255 : Math.min(255, (expires - age) * 13);
	}

	// Return true when the client can discard this scrap.
	boolean tick(Level level) {
		age++;
		if (age >= (expires < 0 ? MAX_FLIGHT_TICKS : expires)) return true;
		previous = position;
		oldYaw = yaw;
		oldTilt = tilt;
		if (resting && (age + checkOffset) % 5 != 0) return false;
		BlockPos pos = BlockPos.containing(position);
		if (!level.hasChunkAt(pos) || level.getBlockState(pos).is(BlockTags.FIRE)) return true;
		updateLight(level, pos);
		var fluid = level.getFluidState(pos);
		if (fluid.is(FluidTags.LAVA) && position.y < pos.getY() + fluid.getHeight(level, pos)) return true;

		AABB box = new AABB(position.x - halfWidth, position.y, position.z - halfWidth,
				position.x + halfWidth, position.y + 0.008, position.z + halfWidth);
		if (resting) {
			if (level.getBlockCollisions(null, box.move(0, -0.012, 0)).iterator().hasNext()) return false;
			resting = false;
		}
		fly();
		Vec3 motion = Entity.collideBoundingBox(null, velocity, box, level, List.of());
		position = position.add(motion);
		if (motion.y != velocity.y && velocity.y < 0) {
			if (expires < 0) expires = age + REST_LIFETIME;
			velocity = new Vec3(motion.x * 0.42, 0, motion.z * 0.42);
			spin = 0;
			tilt = Math.rint(tilt / Math.PI) * Math.PI;
			if (velocity.horizontalDistanceSqr() < 0.0001) {
				velocity = Vec3.ZERO;
				resting = true;
			}
		} else {
			velocity = new Vec3(motion.x == velocity.x ? motion.x : -velocity.x * 0.2,
					motion.y, motion.z == velocity.z ? motion.z : -velocity.z * 0.2);
		}
		return false;
	}

	private void updateLight(Level level, BlockPos pos) {
		light = LightTexture.pack(level.getBrightness(LightLayer.BLOCK, pos), level.getBrightness(LightLayer.SKY, pos));
	}

	private void fly() {
		spin *= 0.93;
		yaw += spin * 0.33;
		tilt += spin + 0.22 * Math.sin(age * flutter + phase);
		Vec3 normal = new Vec3(-Math.cos(yaw) * Math.sin(tilt), Math.cos(tilt), -Math.sin(yaw) * Math.sin(tilt));
		// Air resists motion across the sheet more than motion along its surface.
		velocity = velocity.add(0, -0.018, 0).scale(0.92);
		velocity = velocity.subtract(normal.scale(0.32 * velocity.dot(normal)));
	}
}
