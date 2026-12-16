package top.ctnstudio.yearecho.client.effect.firecracker;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;
import top.ctnstudio.yearecho.registry.YearEchoItems;

import java.util.ArrayList;
import java.util.List;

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

	private static int flyingSlots() {
		int slots = MAX_FLYING;
		for (PaperScrap scrap : SCRAPS) {
			if (!scrap.resting) slots--;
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
		if (level != client.level || client.player == null || (count == 0 && SCRAPS.isEmpty())) return;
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
		if (overflow > 0) SCRAPS.subList(0, overflow).clear();
		Vec3 spawn = origin.add(0, 0.04, 0);
		int light = PaperScrap.lightAt(level, BlockPos.containing(spawn));
		for (int index = 0; index < count; index++) SCRAPS.add(new PaperScrap(spawn, level.getRandom(), light));
	}

	static int disturb(List<PaperScrap> scraps, Vec3 origin, int slots) {
		int wakeBudget = Math.min(24, slots);
		for (PaperScrap scrap : scraps) {
			if (wakeBudget <= 0) break;
			if (!scrap.resting || scrap.position.distanceToSqr(origin) >= 9) continue;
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
			if (scrap.resting && slots == 0) continue;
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
		for (Entity entity : world.getEntities((Entity) null, padded.inflate(4), entity -> entity.isAlive() && !entity.isSpectator())) {
			Vec3 movement = entity.position().subtract(entity.xo, entity.yo, entity.zo);
			if (movement.lengthSqr() > 16) continue; // Ignore teleports.
			AABB bounds = entity.getBoundingBox().inflate(0.08);
			if (bounds.expandTowards(movement.scale(-1)).intersects(padded)) {
				contacts.add(new Contact(bounds, movement));
			}
		}
		return contacts;
	}

	public static void sweep(InputEvent.InteractionKeyMappingTriggered event) {
		Minecraft client = Minecraft.getInstance();
		if (!event.isUseItem() || client.player == null || client.player.isSpectator() || world != client.level
				|| !client.player.getItemInHand(event.getHand()).is(YearEchoItems.BROOM.get())
				|| !(client.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
		if (sweepAt(hit.getLocation())) {
			event.setCanceled(true);
			event.setSwingHand(true);
			client.player.playSound(SoundEvents.BRUSH_GENERIC, 0.7F, 1.1F);
		}
	}

	private static boolean sweepAt(Vec3 target) {
		return SCRAPS.removeIf(scrap -> scrap.resting && Math.abs(scrap.position.y - target.y) < 0.55
				&& scrap.position.distanceToSqr(target) <= 1.5 * 1.5);
	}

	static boolean visible(PaperScrap scrap, Vec3 camera) {
		int range = scrap.resting ? RANGE : AIR_RANGE;
		return scrap.position.distanceToSqr(camera) <= range * range;
	}

	static List<PaperScrap> visibleIn(Level level) {
		return level == world ? SCRAPS : List.of();
	}
}
