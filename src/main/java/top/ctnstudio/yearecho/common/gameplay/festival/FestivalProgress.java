package top.ctnstudio.yearecho.common.gameplay.festival;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.registry.ModCriteriaTriggers;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class FestivalProgress {
	public static final Identifier LABA_PREP = YearEcho.identifier("laba_prep");
	public static final Identifier KITCHEN_GOD_BLESSING = YearEcho.identifier("kitchen_god_blessing");

	public static boolean hasCompleted(ServerPlayer player, Identifier id) {
		AdvancementHolder advancement = player.level().getServer().getAdvancements().get(id);
		return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
	}

	private static final String BURST = YearEcho.MOD_ID + ":burst";

	public static void ignited(ServerPlayer player) {
		if (player != null) NianEncounter.ignite(player);
	}

	public static void burst(ServerPlayer player) {
		if (player == null) return;
		CompoundTag data = player.getPersistentData();
		CompoundTag saved = data.getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
		saved.putBoolean(BURST, true);
		data.put(Player.PERSISTED_NBT_TAG, saved);
	}

	public static void trigger(ServerPlayer player, String event) {
		if (player == null) return;
		if (KITCHEN_GOD_BLESSING.getPath().equals(event)) {
			ModCriteriaTriggers.KITCHEN_GOD_OFFERING.get().trigger(player);
			return;
		}
		ModCriteriaTriggers.festival(event).trigger(player);
		if (event.equals("hang_lantern") || event.equals("decorate_home")) checkGreenNewYear(player);
	}

	public static void checkGreenNewYear(ServerPlayer player) {
		if (!player.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG).getBooleanOr(BURST, false)
				&& hasCompleted(player, YearEcho.identifier("lantern_and_couplet"))
				&& hasCompleted(player, YearEcho.identifier("sparkler_night"))) {
			trigger(player, "green_new_year");
		}
	}

	public static String guidePage(ServerPlayer player) {
		if (hasCompleted(player, YearEcho.identifier("lantern_festival_finale"))) return "reunion";
		if (!hasCompleted(player, LABA_PREP)) return "prepare";
		if (!hasCompleted(player, KITCHEN_GOD_BLESSING)) return "offer";
		if (!hasCompleted(player, YearEcho.identifier("lantern_and_couplet"))) return "decorate";
		if (!hasCompleted(player, YearEcho.identifier("door_god_ward"))) return "ward";
		if (!hasCompleted(player, YearEcho.identifier("reunion_dumpling_luck"))) return "feast";
		if (!hasCompleted(player, YearEcho.identifier("red_envelope_visit"))) return "visit";
		return "finale";
	}
}
