package top.ctnstudio.ringingoodfortune.api.physics;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BlastField {
	private static final double CLOSE_RANGE = 2.5;
	private final Level level;
	private final Vec3 origin;
	private final double scale;
	private final double radialSpeed;
	private final double liftSpeed;
	private final double spin;
	private int walls = -1;

	public BlastField(Level level, Vec3 origin, float power, float scale) {
		this.level = level;
		this.origin = origin;
		this.scale = scale;
		if (power <= 1.2F) {
			radialSpeed = 0.06 * power;
			liftSpeed = 0.20 * power;
		} else if (power <= 3.0F) {
			double fraction = (power - 1.2) / 1.8;
			radialSpeed = Mth.lerp(fraction, 0.072, 0.23);
			liftSpeed = Mth.lerp(fraction, 0.24, 0.55);
		} else {
			radialSpeed = Math.min(0.56, 0.23 + (power - 3.0) * 0.24);
			liftSpeed = Math.min(1.20, 0.55 + (power - 3.0) * 0.57);
		}
		spin = Math.min(2.2, power * 0.5) * scale;
	}

	public Vec3 origin() {
		return origin;
	}

	public Vec3 impulse(AABB target, float upwardScale) {
		Vec3 offset = target.getCenter().subtract(origin);
		double length = offset.horizontalDistance();
		double radial = length > 1.0E-6 ? radialSpeed / length : 0.0;
		Vec3 base = new Vec3(offset.x * radial, liftSpeed * upwardScale, offset.z * radial);
		return upwardScale > 0 ? focus(target, base) : base.scale(scale);
	}

	public Vec3 focus(AABB target, Vec3 base) {
		Vec3 offset = target.getCenter().subtract(origin);
		double proximity = Math.max(0.0, 1.0 - offset.length() / CLOSE_RANGE);
		if (proximity == 0.0) return base.scale(scale);
		double gapX = Math.max(0.0, Math.abs(offset.x) - target.getXsize() * 0.5);
		double gapZ = Math.max(0.0, Math.abs(offset.z) - target.getZsize() * 0.5);
		double height = Math.max(0.0, offset.y);
		double below = Math.min(1.0, height * 8.0) * height / (Math.max(0.125, height) + Math.hypot(gapX, gapZ));
		double weight = proximity * below;
		double gain = scale * (1.0 + proximity * (0.45 + 0.16 * walls()));
		double lateral = 1.0 - 0.85 * weight;
		double lift = Math.sqrt(base.y * base.y + base.horizontalDistanceSqr() * (1.0 - lateral * lateral));
		return new Vec3(base.x * lateral, lift * (1.0 + 0.85 * weight), base.z * lateral).scale(gain);
	}

	public Vec3 spin(Vec3 velocity, float spinScale) {
		double speed = velocity.horizontalDistance();
		if (speed < 1.0E-6 || spinScale == 0) return Vec3.ZERO;
		double rate = 18.0 * spin * spinScale / speed;
		return new Vec3(velocity.z * rate, 0.0, -velocity.x * rate);
	}

	private int walls() {
		if (walls >= 0) return walls;
		walls = 0;
		BlockPos center = BlockPos.containing(origin);
		for (Direction side : Direction.Plane.HORIZONTAL) {
			BlockPos neighbor = center.relative(side);
			if (level.hasChunkAt(neighbor) && level.getBlockState(neighbor)
					.isFaceSturdy(level, neighbor, side.getOpposite())) walls++;
		}
		return walls;
	}
}
