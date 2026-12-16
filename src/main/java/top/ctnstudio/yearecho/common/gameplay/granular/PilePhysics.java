package top.ctnstudio.yearecho.common.gameplay.granular;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class PilePhysics {
	public static final int CAPACITY = 500;

	public static final class Step {
		public final int released;
		public final Vec3 offset;
		public final Vec3 velocity;

		private Step(int released, Vec3 offset, Vec3 velocity) {
			this.released = released;
			this.offset = offset;
			this.velocity = velocity;
		}
	}

	public static Step pour(Quaternionf rotation, Vec3 motion, int units, boolean snow) {
		Vector3f down = rotation.transformInverse(new Vector3f(0, -1, 0));
		double horizontal = Math.hypot(down.x, down.z);
		double friction = snow ? 1.05 : 0.60;
		if (down.y < 0 && horizontal <= -down.y * friction) return new Step(0, Vec3.ZERO, Vec3.ZERO);
		double side = Math.max(Math.abs(down.x), Math.abs(down.z));
		int retained = 0;
		if (down.y < -0.0001) {
			double slope = Math.max(0, horizontal / -down.y - friction);
			for (int east = 0; east < 10; east++) {
				for (int south = 0; south < 10; south++) {
					double distance = (5 * (Math.abs(down.x) + Math.abs(down.z))
							- (east - 4.5) * down.x - (south - 4.5) * down.z) / horizontal;
					retained += Math.max(0, (int) Math.floor(5 - distance * slope + .5));
				}
			}
		}
		int excess = Math.max(0, units - retained);
		double slope = Math.max(0.0, horizontal + down.y * friction);
		double flow = Math.min(1.0, 0.12 + slope * (snow ? 0.36 : 0.55));
		int release = excess < 16 ? excess : (int) Math.ceil(excess * flow);
		// The rim ends at y=5.9, just inside the walls at y=6. Keep inverted outlets above the floor.
		float extent = down.y > .5f || side < 1e-5 ? 0 : (float) (7.0 / side);
		Vector3f lip = rotation.transform(new Vector3f(down.x * extent, 2.9f, down.z * extent));
		Vec3 offset = new Vec3(lip.x, lip.y, lip.z).scale(1.0 / 16);
		return new Step(release, offset, motion.add(offset.scale(.28)).add(0, -.05, 0));
	}

	public static Vec3 flight(Vec3 velocity, boolean snow) {
		return velocity.scale(snow ? .93 : .985).add(0, snow ? -.021 : -.04, 0);
	}
}
