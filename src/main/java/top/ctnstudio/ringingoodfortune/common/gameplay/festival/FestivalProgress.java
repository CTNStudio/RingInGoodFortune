package top.ctnstudio.ringingoodfortune.common.gameplay.festival;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;

public final class FestivalProgress {
	public static final Identifier LABA_PREP = RingInGoodFortune.id("laba_prep");
	public static final Identifier KITCHEN_GOD_BLESSING = RingInGoodFortune.id("kitchen_god_blessing");


	public static boolean hasCompleted(ServerPlayer player, Identifier id) {
		AdvancementHolder advancement = player.level().getServer().getAdvancements().get(id);
		return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
	}
}
