package top.ctnstudio.ringingoodfortune.events;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.LevelTickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownSnapCracker;

import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
public final class SnapCrackerTickEvents {
	private static final Map<ServerLevel, Set<ThrownSnapCracker>> ACTIVE = new IdentityHashMap<>();
	private static final Map<ServerLevel, Set<ThrownSnapCracker>> PENDING = new IdentityHashMap<>();

	public static boolean defer(ServerLevel server, ThrownSnapCracker snapCracker) {
		Set<ThrownSnapCracker> pending = PENDING.get(server);
		if (pending == null) {
			return false;
		}
		EntityMotionEvents.activate(server);
		pending.add(snapCracker);
		return true;
	}

	public static void entityJoined(Level level, Entity entity) {
		if (level instanceof ServerLevel server && entity instanceof ThrownSnapCracker snap) {
			ACTIVE.computeIfAbsent(server, ignored -> new LinkedHashSet<>()).add(snap);
			if (PENDING.containsKey(server)) {
				EntityMotionEvents.activate(server);
			}
		}
	}

	public static void entityLeft(Level level, Entity entity) {
		if (level instanceof ServerLevel server && entity instanceof ThrownSnapCracker snap) {
			Set<ThrownSnapCracker> active = ACTIVE.get(server);
			if (active != null && active.remove(snap) && active.isEmpty()) {
				ACTIVE.remove(server);
			}
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void beforeLevelTick(LevelTickEvent event) {
		if (event.phase != TickEvent.Phase.START) return;
		if (event.level instanceof ServerLevel server) {
			EntityMotionEvents.expireFrame(server);
			PENDING.put(server, new LinkedHashSet<>());
			if (ACTIVE.containsKey(server)) {
				EntityMotionEvents.activate(server);
			}
		}
		BasinHeadLandingEvents.beforeLevelTick(event);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void afterLevelTick(LevelTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		if (!(event.level instanceof ServerLevel server)) {
			return;
		}
		EntityMotionEvents.finishPassengerMotions(server);
		Set<ThrownSnapCracker> pending = PENDING.remove(server);
		if (pending != null) {
			for (ThrownSnapCracker snap : pending) {
				if (!snap.isRemoved() && snap.level() == server) {
					snap.tick();
				}
			}
		}
		EntityMotionEvents.finishFreeMotion(server);
		BasinHeadLandingEvents.finishPending(server);
	}

	public static void levelUnloaded(ServerLevel server) {
		ACTIVE.remove(server);
		PENDING.remove(server);
	}
}
