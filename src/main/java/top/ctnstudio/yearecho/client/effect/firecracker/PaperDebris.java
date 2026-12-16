package top.ctnstudio.yearecho.client.effect.firecracker;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import top.ctnstudio.yearecho.common.entity.firecracker.FlyingBasinEntity;
import top.ctnstudio.yearecho.client.render.granular.GranularPass;
import net.minecraft.client.ParticleStatus;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

public final class PaperDebris {
	private static final int MAX_SCRAPS = 4096;
	private static final int MAX_FLYING = 512;
	private static final int RANGE = 32;
	private static final int AIR_RANGE = 96;
	private static final List<PaperScrap> SCRAPS = new ArrayList<>();
	private static Level world;
	private record Contact(AABB bounds, Vec3 movement) {}

	private PaperDebris() {}

	public static void clear() {
		SCRAPS.clear();
		world = null;
	}

	public static void clearLoose(Predicate<Vec3> contained) {
		SCRAPS.removeIf(scrap -> !scrap.hidden() && !contained.test(scrap.position));
	}

	private static int flyingSlots() {
		int slots = MAX_FLYING;
		for (PaperScrap scrap : SCRAPS) {
			if (!scrap.hidden() && !scrap.resting) slots--;
		}
		return Math.max(0, slots);
	}

	public static void burst(Level level, Vec3 origin, int count) {
		burst(level, origin, count, RANGE);
	}

	static void rocketBurst(Level level, Vec3 origin) {
		burst(level, origin, 20, AIR_RANGE);
	}

	private static void burst(Level level, Vec3 origin, int count, int range) {
		Minecraft client = Minecraft.getInstance();
		if (level != client.level || client.player == null) return;
		GranularPass.blast(level, origin);
		if (count == 0 && SCRAPS.isEmpty()) return;
		if (client.player.distanceToSqr(origin) > range * range) return;
		if (world != level) {
			clear();
			world = level;
		}
		if (level.getFluidState(BlockPos.containing(origin)).is(FluidTags.WATER)) return;
		ParticleStatus detail = client.options.particles().get();
		if (detail == ParticleStatus.MINIMAL) return;
		if (detail == ParticleStatus.DECREASED) count /= 2;

		int slots = disturb(SCRAPS, origin, flyingSlots());
		count = Math.min(count, slots);
		if (count == 0) return;
		int overflow = SCRAPS.size() + count - MAX_SCRAPS;
		if (overflow > 0) {
			for (var scrap : SCRAPS) {
				if (scrap.hidden() || GranularPass.inVessel(scrap.position)) continue;
				scrap.retire();
				if (--overflow == 0) break;
			}
			count = Math.min(count,MAX_SCRAPS + MAX_FLYING - SCRAPS.size());
		}
		Vec3 spawn = origin.add(0, 0.04, 0);
		int light = PaperScrap.lightAt(level, BlockPos.containing(spawn));
		for (int index = 0; index < count; index++) SCRAPS.add(new PaperScrap(spawn, level.getRandom(), light));
	}

	static int disturb(List<PaperScrap> scraps, Vec3 origin, int slots) {
		int wakeBudget = Math.min(24, slots);
		for (PaperScrap scrap : scraps) {
			if (wakeBudget <= 0) break;
			if (scrap.hidden() || !scrap.resting || scrap.position.distanceToSqr(origin) >= 9) continue;
			Vec3 delta = scrap.position.subtract(origin);
			scrap.kick(new Vec3(delta.x, 0, delta.z), 0.24 * (1 - delta.length() / 3));
			wakeBudget--;
			slots--;
		}
		return slots;
	}

	public static void tick() {
		Minecraft client = Minecraft.getInstance();
		if (world == null) return;
		if (world != client.level || client.player == null) {
			clear();
			return;
		}
		if (client.isPaused()) return;
		SCRAPS.removeIf(scrap -> scrap.tick(world));
		if (!SCRAPS.isEmpty()) interactWithEntities();
	}

	private static void interactWithEntities() {
		// Nearby scraps share one entity query per four-block cell, including non-solid projectiles.
		var nearby = new Long2ObjectOpenHashMap<List<Contact>>();
		int slots = flyingSlots();
		for (PaperScrap scrap : SCRAPS) {
			if (scrap.hidden() || scrap.resting && slots == 0) continue;
			int x = Mth.floor(scrap.position.x) >> 2;
			int y = Mth.floor(scrap.position.y) >> 2;
			int z = Mth.floor(scrap.position.z) >> 2;
			long key = BlockPos.asLong(x, y, z);
			List<Contact> contacts = nearby.get(key);
			if (contacts == null) {
				AABB cell = new AABB(x * 4, y * 4, z * 4, x * 4 + 4, y * 4 + 4, z * 4 + 4);
				contacts = contactsIn(cell);
				nearby.put(key, contacts);
			}
			boolean resting = scrap.resting;
			for (Contact contact : contacts) {
				if (scrap.contact(contact.bounds(), contact.movement())) break;
			}
			if (resting && !scrap.resting) slots--;
		}
	}

	private static List<Contact> contactsIn(AABB cell) {
		var contacts = new ArrayList<Contact>();
		AABB padded = cell.inflate(0.5);
		for (Entity entity : world.getEntities((Entity) null, padded.inflate(4), entity -> entity.isAlive() && !entity.isSpectator() && !(entity instanceof FlyingBasinEntity))) {
			Vec3 movement = entity.position().subtract(entity.xo, entity.yo, entity.zo);
			if (movement.lengthSqr() > 16) continue; // Ignore teleports.
			AABB bounds = entity.getBoundingBox().inflate(0.08);
			if (bounds.expandTowards(movement.scale(-1)).intersects(padded)) {
				contacts.add(new Contact(bounds, movement));
			}
		}
		return contacts;
	}

	public static void restore(Level level, Vec3 at, int count, int lifetime) {
		if (world != level) {
			clear();
			world = level;
		}
		int light = PaperScrap.lightAt(level, BlockPos.containing(at));
		for (int i = 0; i < count && SCRAPS.size() < MAX_SCRAPS; i++) {
			var scrap = new PaperScrap(at.offsetRandom(level.random, .11f), level.random, light);
			scrap.resume(lifetime);
			SCRAPS.add(scrap);
		}
	}

	public static void observe(Level level, BiPredicate<Vec3, Integer> inside) {
		if (level != world) return;
		for (var scrap : SCRAPS) {
			if (!scrap.hidden() && scrap.drawScale(0) >= 1 && inside.test(scrap.position, scrap.remaining())) scrap.resumeLifetime();
		}
	}

	public static void transfer() {
		for (var scrap : SCRAPS) scrap.transfer();
	}

	static boolean visible(PaperScrap scrap, Vec3 camera) {
		int range = scrap.resting ? RANGE : AIR_RANGE;
		return !scrap.hidden() && scrap.position.distanceToSqr(camera) <= range * range;
	}

	static List<PaperScrap> visibleIn(Level level) {
		return level == world ? SCRAPS : List.of();
	}
}
