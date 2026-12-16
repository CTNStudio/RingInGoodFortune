package top.ctnstudio.yearecho.client.render.granular;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import top.ctnstudio.yearecho.common.entity.granular.GranularPile;
import top.ctnstudio.yearecho.common.entity.physics.PhysicsPropEntity;
import top.ctnstudio.yearecho.util.collision.EntityContactBoxes;
import top.ctnstudio.yearecho.util.collision.OrientedBox;

import org.joml.Matrix3f;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.List;

/** Terrain and light are cached per block. Moving colliders use interpolated render transforms. */
final class GrainEnvironment {
	private static final int LIGHT_END = 4 + 5 * 5 * 5;
	private static final int MAX_BOXES = 160;
	private static final Vec3 X = new Vec3(1, 0, 0);
	private static final Vec3 Y = new Vec3(0, 1, 0);
	private static final Vec3 Z = new Vec3(0, 0, 1);
	private final List<AABB> terrain = new ArrayList<>();
	private final float[] samples = new float[125];
	private BlockPos cell;
	private long nextUpdate;
	private List<Entity> nearby = List.of();
	private long lastTick = Long.MIN_VALUE;
	private AABB region;
	private int length;
	private Vec3 origin;

	private void update(GranularPile pile, BlockPos block) {
		Level level = pile.level();
		long tick = level.getGameTime();
		boolean changed = !block.equals(cell);
		if (changed || tick >= nextUpdate) {
			cell = block;
			nextUpdate = tick + 4;
			region = new AABB(block).inflate(2.0);
			terrain.clear();
			for (var shape : level.getBlockCollisions(pile, region)) {
				for (AABB box : shape.toAabbs()) {
					if (region.intersects(box)) terrain.add(box);
				}
			}
			int index = 0;
			for (BlockPos pos : BlockPos.betweenClosed(block.offset(-2, -2, -2), block.offset(2, 2, 2))) {
				samples[index++] = level.getBrightness(LightLayer.BLOCK, pos) + 16 * level.getBrightness(LightLayer.SKY, pos);
			}
		}
		if (lastTick != tick || changed) {
			lastTick = tick;
			nearby = level.getEntities(pile, region, other -> !other.isSpectator() && other.isAlive()
					&& (other instanceof LivingEntity || other instanceof PhysicsPropEntity prop && prop.participatesInObbContact()));
		}
	}

	int write(float[] output, GranularPile pile, Vec3 position, float partialTick) {
		origin = position;
		update(pile, BlockPos.containing(position));
		Vec3 corner = cell.getCenter().add(-2, -2, -2).subtract(origin).scale(16);
		output[0] = (float) corner.x;
		output[1] = (float) corner.y;
		output[2] = (float) corner.z;
		System.arraycopy(samples, 0, output, 4, samples.length);
		length = LIGHT_END;
		for (Entity entity : nearby) {
			if (!entity.isAlive()) continue;
			OrientedBox shape = EntityContactBoxes.at(entity, partialTick);
			for (OrientedBox part : shape.parts()) {
				Vec3 velocity = entity instanceof PhysicsPropEntity prop ? prop.velocityAt(part.center()) : entity.getDeltaMovement();
				box(output, part.center(), part.halfExtents(), part.axisX(), part.axisY(), part.axisZ(), velocity);
			}
		}
		for (AABB box : terrain) {
			Vec3 half = new Vec3(box.getXsize(), box.getYsize(), box.getZsize()).scale(.5);
			box(output, box.getCenter(), half, X, Y, Z, Vec3.ZERO);
		}
		output[3] = (length - LIGHT_END) / 16;
		return length;
	}

	static float[] buffer() {
		return new float[LIGHT_END + MAX_BOXES * 16];
	}

	private void box(float[] out, Vec3 center, Vec3 half, Vec3 x, Vec3 y, Vec3 z, Vec3 velocity) {
		if (length + 16 > out.length) return;
		vector(out, center.subtract(origin).scale(16));
		vector(out, half.scale(16));
		if (x == X) {
			vector(out, Vec3.ZERO);
			out[length - 1] = 1;
		} else {
			var basis = new Matrix3f((float)x.x, (float)x.y, (float)x.z, (float)y.x, (float)y.y, (float)y.z,
					(float)z.x, (float)z.y, (float)z.z);
			var rotation = new Quaternionf().setFromNormalized(basis).normalize();
			out[length++] = rotation.x;
			out[length++] = rotation.y;
			out[length++] = rotation.z;
			out[length++] = rotation.w;
		}
		vector(out, velocity.scale(320));
	}

	private void vector(float[] out, Vec3 value) {
		out[length++] = (float) value.x;
		out[length++] = (float) value.y;
		out[length++] = (float) value.z;
		out[length++] = 0;
	}
}
