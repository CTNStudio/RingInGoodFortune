package top.ctnstudio.yearecho.common.gameplay.granular;

import net.minecraft.world.level.ClipContext;
import net.minecraft.world.entity.player.Player;
import top.ctnstudio.yearecho.registry.YearEchoItems;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** The visual trail, moving bristles and dustpan use one footprint in world coordinates. */
public record SweepPath(Vec3 center, Vec3 forward, double radius, boolean gather, boolean reversed) {
	public static Vec3 target(Player player, Vec3 aim, float partial) {
		if (!player.isShiftKeyDown() || !player.getOffhandItem().is(YearEchoItems.DUSTPAN.get())) return aim;
		Vec3 feet = player.getPosition(partial);
		Vec3 offset = aim.subtract(feet).multiply(1, 0, 1);
		if (offset.lengthSqr() <= 1.44 && Math.abs(aim.y - feet.y) <= .56) return aim;
		Vec3 near = feet.add(offset.normalize().scale(Math.min(1.2, offset.length())));
		Vec3 support = floor(player.level(), near);
		return support == null ? near : support;
	}

	public Vec3 side() {
		return new Vec3(-forward.z, 0, forward.x).scale(reversed ? -1 : 1);
	}

	public Vec3 point(double t) {
		double along = gather ? .89 * (1 - t) : .9 * (1 - 2 * t);
		double bow = Math.sin(Math.PI * t) * .28 - (gather ? 0 : .12);
		return center.add(side().scale(radius * along - (gather ? .09 * t : 0))).add(forward.scale(bow * radius));
	}

	public Vec3 tangent(double t) {
		return point(t + .001).subtract(point(t - .001)).normalize();
	}

	public Vec3 pan() { return center.subtract(side().scale(.36)); }

	public static Vec3 floor(Level level, Vec3 point) {
		var hit = level.clip(new ClipContext(point.add(0,.56,0), point.add(0,-.57,0), ClipContext.Block.COLLIDER,
				ClipContext.Fluid.NONE, CollisionContext.empty()));
		return hit.getType() == HitResult.Type.MISS ? null : hit.getLocation();
	}
}
