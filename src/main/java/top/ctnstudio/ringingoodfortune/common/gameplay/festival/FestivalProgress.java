package top.ctnstudio.ringingoodfortune.common.gameplay.festival;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;

public final class FestivalProgress {
	public static final ResourceLocation LABA_PREP = RingInGoodFortune.identifier("laba_prep");
	public static final ResourceLocation KITCHEN_GOD_BLESSING = RingInGoodFortune.identifier("kitchen_god_blessing");


	public static boolean hasCompleted(ServerPlayer player, ResourceLocation id) {
		AdvancementHolder advancement = player.serverLevel().getServer().getAdvancements().get(id);
		return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
	}
}
