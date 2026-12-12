package io.github.ctnstudio.ringingoodfortune.server.firecracker;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import io.github.ctnstudio.ringingoodfortune.util.collision.OrientedBox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public final class SimulationChecks {
	public static void main(String[] args) throws java.io.IOException {
		MixinChecks.run();
		checkRescheduling();
		checkDeadlineUpdates();
		checkCollisionGeometry();
	}

	private static void checkRescheduling() {
		FuseDeadlines deadlines = new FuseDeadlines();
		BlockPos west = new BlockPos(-1, 64, 0);
		BlockPos east = new BlockPos(0, 64, 0);
		deadlines.schedule(west, 2);
		deadlines.schedule(east, 2);
		deadlines.schedule(east, 5);
		deadlines.unload(-1, 0);
		check(!deadlines.hasDue(4), "Stale deadline after unloading and rescheduling");
		deadlines.schedule(east, 5);
		List<BlockPos> due = new ArrayList<>();
		deadlines.drainDue(5, due);
		check(due.equals(List.of(east)), "Duplicate or lost deadline in adjacent chunk");
		deadlines.schedule(east, 12);
		deadlines.schedule(east, 7);
		check(deadlines.hasDue(7), "Earlier deadline ignored");
		deadlines.cancel(east);
		check(!deadlines.hasDue(Long.MAX_VALUE), "Cancelled deadline survived");
	}

	private static void checkDeadlineUpdates() {
		Random random = new Random(981331);
		Map<BlockPos, Long> reference = new HashMap<>();
		FuseDeadlines deadlines = new FuseDeadlines();
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int step = 0; step < 20_000; step++) {
			long now = step / 100;
			cursor.set(random.nextInt(48) - 24, 60, random.nextInt(48) - 24);
			switch (random.nextInt(20)) {
				case 0 -> {
					int chunkX = Math.floorDiv(cursor.getX(), 16);
					int chunkZ = Math.floorDiv(cursor.getZ(), 16);
					deadlines.unload(chunkX, chunkZ);
					reference.keySet().removeIf(pos -> Math.floorDiv(pos.getX(), 16) == chunkX
							&& Math.floorDiv(pos.getZ(), 16) == chunkZ);
				}
				case 1 -> {
					deadlines.cancel(cursor);
					reference.remove(cursor);
				}
				case 2 -> checkDue(deadlines, reference, now);
				default -> {
					long tick = now + random.nextInt(15) - 2;
					deadlines.schedule(cursor, tick);
					reference.put(cursor.immutable(), tick);
				}
			}
		}
		checkDue(deadlines, reference, Long.MAX_VALUE);
		checkDue(deadlines, reference, Long.MAX_VALUE);
	}

	private static void checkDue(FuseDeadlines deadlines, Map<BlockPos, Long> reference, long now) {
		Set<BlockPos> expected = new HashSet<>();
		reference.forEach((pos, tick) -> {
			if (tick <= now) {
				expected.add(pos);
			}
		});
		check(deadlines.hasDue(now) == !expected.isEmpty(), "Incorrect earliest deadline at " + now);
		List<BlockPos> due = new ArrayList<>();
		deadlines.drainDue(now, due);
		check(due.size() == expected.size() && expected.equals(new HashSet<>(due)), "Incorrect due group at " + now);
		expected.forEach(reference::remove);
	}

	private static void checkCollisionGeometry() {
		AABB unit = new AABB(0, 0, 0, 1, 1, 1);
		OrientedBox first = OrientedBox.fromAabb(unit);
		OrientedBox second = first.move(new Vec3(3, 0, 0));
		OrientedBox composite = first.withParts(List.of(first, second));
		OrientedBox middle = first.move(new Vec3(1.5, 0, 0));
		check(!composite.intersects(middle), "The gap between parts must remain open");
		check(composite.sweep(middle, new Vec3(2, 0, 0)) == 0.25, "Incorrect earliest part contact");
		check(composite.move(new Vec3(1, 0, 0)).intersects(middle), "Moved parts did not follow the origin");
		check(first.bounds().equals(unit) && second.bounds().equals(unit.move(3, 0, 0)), "Stale bounds after movement");
		check(first.minimumTranslationVector(second) == null, "Separated boxes cannot have penetration");
		check(first.minimumTranslationVector(first) != null, "Identical boxes must overlap");
	}

	private static void check(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
