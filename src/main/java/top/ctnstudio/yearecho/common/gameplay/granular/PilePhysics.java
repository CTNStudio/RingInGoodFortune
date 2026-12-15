package top.ctnstudio.yearecho.common.gameplay.granular;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public final class PilePhysics {
	public static final int CAPACITY = 500;
	private static final ThreadPoolExecutor WORKER = new ThreadPoolExecutor(0, 1, 5, TimeUnit.SECONDS,
			new ArrayBlockingQueue<>(256), task -> {
		Thread thread = new Thread(task, "Festival granular solver");
		thread.setDaemon(true);
		thread.setPriority(Thread.NORM_PRIORITY - 1);
		return thread;
	});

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
		int release = Math.min(Math.max(0, units - retained), snow ? 125 : 100);
		float extent = down.y > .5f || side < 1e-5 ? 0 : (float) (6.5 / side);
		Vector3f lip = rotation.transform(new Vector3f(down.x * extent, 3.5f, down.z * extent));
		Vec3 offset = new Vec3(lip.x, lip.y, lip.z).scale(1.0 / 16);
		return new Step(release, offset, motion.add(offset.scale(.28)).add(0, -.05, 0));
	}

	public static Future<Step> submit(Quaternionf rotation, Vec3 motion, int units, boolean snow) {
		// A flight step is just drag and gravity. Queue latency must not skip simulation ticks.
		if (rotation == null) {
			Vec3 velocity = motion.scale(snow ? .93 : .985).add(0, snow ? -.021 : -.04, 0);
			return CompletableFuture.completedFuture(new Step(0, Vec3.ZERO, velocity));
		}
		try {
			return WORKER.submit(() -> pour(rotation, motion, units, snow));
		} catch (RejectedExecutionException full) {
			return null;
		}
	}
}
