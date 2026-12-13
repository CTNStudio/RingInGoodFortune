package top.ctnstudio.ringingoodfortune.common.entity.physics;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

final class FreeMotion {
	private static final int MAX_STEPS = 12;
	private static final double MIN_BOUNCE = 0.04;
	private static final double SPIN_DAMPING = 0.72;
	private final double restitution;
	private final double tangentDamping;
	private final double friction;
	private boolean frictionApplied;
	Vec3 velocity;
	Vec3 spin;
	boolean hitGround;
	boolean hitWall;
	boolean hitCeiling;
	boolean supported;
	boolean contactAtEnd;

	FreeMotion(Vec3 velocity, Vec3 spin, double restitution, double tangentDamping, double friction) {
		this.velocity = velocity;
		this.spin = spin;
		this.restitution = restitution;
		this.tangentDamping = tangentDamping;
		this.friction = friction;
	}

	int steps(Vec3 halfExtents) {
		double thickness = Math.min(halfExtents.x, Math.min(halfExtents.y, halfExtents.z));
		double maxTravel = Mth.clamp(thickness * 0.8, 0.075, 0.25);
		double cornerTravel = Math.toRadians(spin.length()) * halfExtents.length();
		return Mth.clamp((int) Math.ceil((velocity.length() + cornerTravel) / maxTravel), 1, MAX_STEPS);
	}

	void torque(double pitch, double yaw, double roll) {
		spin = new Vec3(adjust(spin.x, pitch), adjust(spin.y, yaw), adjust(spin.z, roll));
	}

	private static double adjust(double current, double change) {
		return Mth.clamp(current + Mth.clamp(change, -PhysicsPropEntity.MAX_CONTACT_TORQUE_DEG,
				PhysicsPropEntity.MAX_CONTACT_TORQUE_DEG), -PhysicsPropEntity.MAX_ANGULAR_SPEED_DEG,
				PhysicsPropEntity.MAX_ANGULAR_SPEED_DEG);
	}

	void wall(Vec3 normal) {
		double approach = -velocity.dot(normal);
		if (approach <= 0.0) return;
		Vec3 tangent = velocity.add(normal.scale(approach));
		if (approach <= MIN_BOUNCE) {
			velocity = tangent;
			return;
		}
		velocity = tangent.scale(tangentDamping).add(normal.scale(approach * restitution));
		spin = spin.scale(SPIN_DAMPING);
		hitWall = true;
	}

	void ceiling() {
		if (velocity.y <= 0.0) return;
		boolean bounce = velocity.y > MIN_BOUNCE;
		velocity = new Vec3(velocity.x, bounce ? -velocity.y * restitution : 0.0, velocity.z);
		if (bounce) spin = spin.scale(SPIN_DAMPING);
		hitWall |= bounce;
		hitCeiling = true;
	}

	void land(double closingSpeed, double elasticity) {
		double rebound = closingSpeed > PhysicsPropEntity.SETTLE_SPEED_Y ? closingSpeed * elasticity : 0.0;
		supported = rebound <= MIN_BOUNCE;
		hitGround |= closingSpeed > PhysicsPropEntity.GROUND_IMPACT_SPEED_Y;
		double drag = frictionApplied ? 1.0 : friction;
		velocity = new Vec3(velocity.x * drag, supported ? 0.0 : rebound, velocity.z * drag);
		frictionApplied = true;
		if (!supported) spin = spin.scale(0.55);
	}

	void settle() {
		boolean resting = velocity.horizontalDistanceSqr() < PhysicsPropEntity.SETTLE_SPEED_HORIZ_SQR;
		if (resting) velocity = new Vec3(0.0, velocity.y, 0.0);
		spin = spin.scale(resting ? 0.50 : 0.65);
	}
}
