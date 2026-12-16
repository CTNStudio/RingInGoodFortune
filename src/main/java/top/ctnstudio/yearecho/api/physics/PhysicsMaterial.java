package top.ctnstudio.yearecho.api.physics;

/** Coefficients for a rigid prop. Density is mass per cubic block, spin retention is per tick. */
public final class PhysicsMaterial {
	public static final PhysicsMaterial DEFAULT = new PhysicsMaterial(4.0, 0.58, 0.42, 0.22, 0.92);
	public final double density;
	public final double staticFriction;
	public final double dynamicFriction;
	public final double restitution;
	public final double spinRetention;

	public PhysicsMaterial(double density, double staticFriction, double dynamicFriction,
	                       double restitution, double spinRetention) {
		if (!(density > 0 && Double.isFinite(density) && Double.isFinite(staticFriction)
				&& staticFriction >= dynamicFriction && dynamicFriction >= 0
				&& restitution >= 0 && restitution <= 1 && spinRetention >= 0 && spinRetention <= 1)) {
			throw new IllegalArgumentException("Invalid density, friction, restitution or spin retention");
		}
		this.density = density;
		this.staticFriction = staticFriction;
		this.dynamicFriction = dynamicFriction;
		this.restitution = restitution;
		this.spinRetention = spinRetention;
	}
}
