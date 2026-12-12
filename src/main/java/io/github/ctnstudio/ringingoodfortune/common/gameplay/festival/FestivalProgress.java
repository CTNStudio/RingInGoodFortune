package io.github.ctnstudio.ringingoodfortune.common.gameplay.festival;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class FestivalProgress {
	public static final Identifier LABA_PREP = RingInGoodFortune.identifier("laba_prep");
	public static final Identifier KITCHEN_GOD_BLESSING = RingInGoodFortune.identifier("kitchen_god_blessing");

	public static boolean hasCompleted(ServerPlayer player, Identifier id) {
		AdvancementHolder advancement = player.level().getServer().getAdvancements().get(id);
		return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
	}
}
