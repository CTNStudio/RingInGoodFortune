package top.ctnstudio.ringingoodfortune.client.effect.firecracker;

import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;
import top.ctnstudio.ringingoodfortune.registry.ModItems;

import java.util.ArrayList;
import java.util.List;

public final class PaperDebris {
	private static final int MAX_SCRAPS = 4096;
	private static final int MAX_FLYING = 512;
	static final int RANGE = 32;
	private static final List<PaperScrap> SCRAPS = new ArrayList<>();
	private static Level world;

	private PaperDebris() {}

	public static void clear() {
		SCRAPS.clear();
		world = null;
	}

	static void burst(Level level, Vec3 origin, int count) {
		Minecraft client = Minecraft.getInstance();
		if (level != client.level || client.player == null || client.player.distanceToSqr(origin) > RANGE * RANGE) return;
		if (world != level) {
			clear();
			world = level;
		}
		if (level.getFluidState(BlockPos.containing(origin)).is(FluidTags.WATER)) return;
		ParticleStatus detail = client.options.particles().get();
		if (detail == ParticleStatus.MINIMAL) return;
		if (detail == ParticleStatus.DECREASED) count /= 2;

		int slots = MAX_FLYING;
		for (PaperScrap scrap : SCRAPS) {
			if (!scrap.resting) slots--;
		}
		int wakeBudget = Math.min(24, slots - count);
		for (PaperScrap scrap : SCRAPS) {
			if (wakeBudget <= 0) break;
			if (!scrap.resting || scrap.position.distanceToSqr(origin) >= 9) continue;
			Vec3 delta = scrap.position.subtract(origin);
			scrap.kick(new Vec3(delta.x, 0, delta.z), 0.24 * (1 - delta.length() / 3));
			wakeBudget--;
		}
		count = Math.min(count, Math.max(0, slots));
		int overflow = SCRAPS.size() + count - MAX_SCRAPS;
		if (overflow > 0) SCRAPS.subList(0, overflow).clear();
		Vec3 spawn = origin.add(0, 0.04, 0);
		for (int index = 0; index < count; index++) SCRAPS.add(new PaperScrap(level, spawn, level.getRandom()));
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
	}

	public static void sweep(InputEvent.InteractionKeyMappingTriggered event) {
		Minecraft client = Minecraft.getInstance();
		if (!event.isUseItem() || client.player == null || client.player.isSpectator() || world != client.level
				|| !client.player.getItemInHand(event.getHand()).is(ModItems.BROOM.get())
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

	static List<PaperScrap> visibleIn(Level level) {
		return level == world ? SCRAPS : List.of();
	}
}
