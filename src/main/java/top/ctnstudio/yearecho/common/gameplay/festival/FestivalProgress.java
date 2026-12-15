package top.ctnstudio.yearecho.common.gameplay.festival;

import top.ctnstudio.yearecho.YearEcho;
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
}
