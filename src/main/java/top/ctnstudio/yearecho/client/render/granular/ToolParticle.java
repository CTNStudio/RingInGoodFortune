package top.ctnstudio.yearecho.client.render.granular;

import net.minecraft.world.phys.Vec3;

import static top.ctnstudio.yearecho.client.render.granular.GrainEnvironment.*;

/** Contact path for paper and clients without compute shaders. All values are in blocks per tick. */
public class ToolParticle {
	public Vec3 previous, position, velocity = Vec3.ZERO;
	public boolean resting;
	int stored;
	private int shrinking = -1;

	public boolean hidden() { return stored != 0; }
	public void retire() { if (shrinking < 0) shrinking = 10; }
	public boolean expired() { return shrinking == 0 || shrinking > 0 && --shrinking == 0; }
	public float scale(float partial) {
		float t = shrinking < 0 ? 1 : Math.max(0, (shrinking - partial) / 10f);
		return t*t*(3-2*t);
	}

	public void transfer() {
		ToolScene scene = GranularPass.tools();
		if (scene == null) return;
		for (var change : scene.changes) {
			var v = change.vessel();
			if (change.kind()==ToolScene.PROTECT) continue;
			if (change.kind()==ToolScene.RESTORE) {
				if (stored != v.id()) continue;
				position = v.world(position);
				stored = 0;
			} else {
				if (stored != 0 || !v.contains(position)) continue;
				if (change.kind()==ToolScene.EMPTY) { retire(); continue; }
				position = v.local(position);
				stored = v.id();
			}
			previous = position;
			velocity = Vec3.ZERO;
			resting = false;
		}
	}

	protected boolean contacts(double radius) {
		var scene = GranularPass.tools();
		if (scene == null || hidden()) return false;
		boolean supported = false;
		for (var box : scene.boxes) {
			if (box.kind==BLAST) continue;
			Vec3 delta = position.subtract(box.center);
			if (delta.lengthSqr()>box.half.lengthSqr()+1) continue;
			Vec3 p = new Vec3(box.rotation.transformInverse(delta.toVector3f()));
			Vec3 depth = box.half.add(radius,radius,radius).subtract(Math.abs(p.x),Math.abs(p.y),Math.abs(p.z));
			if (depth.x<=0 || depth.y<=0 || depth.z<=0) continue;
			if (box.kind == BODY || box.kind == FOOT) {
				Vec3 away = delta.multiply(1,0,1).normalize();
				double impact = box.kind == FOOT ? Math.clamp(-box.velocity.y,0,.4) : 0;
				double carry = box.kind == FOOT ? .85 : .5;
				velocity = away.scale(.065 + impact * .25).add(box.velocity.scale(carry)).add(0,impact*.31,0);
				resting = false;
				continue;
			}
			if (box.kind == BRUSH) {
				velocity = velocity.lerp(box.velocity, .72);
				resting = false;
				continue;
			}
			Vec3 normal;
			if (depth.y<=Math.min(depth.x,depth.z)) normal = new Vec3(0,Math.copySign(1,p.y),0);
			else if (depth.x<depth.z) normal = new Vec3(Math.copySign(1,p.x),0,0);
			else normal = new Vec3(0,0,Math.copySign(1,p.z));
			normal = new Vec3(box.rotation.transform(normal.toVector3f()));
			position = position.add(normal.scale(Math.min(depth.x,Math.min(depth.y,depth.z))));
			Vec3 relative = velocity.subtract(box.velocity);
			velocity = box.velocity.add(relative.subtract(normal.scale(Math.min(0,relative.dot(normal)))).scale(.68));
			supported |= normal.y>.45;
			resting = false;
		}
		return supported;
	}
}
