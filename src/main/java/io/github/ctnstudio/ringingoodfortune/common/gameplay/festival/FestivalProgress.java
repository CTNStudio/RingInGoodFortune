package io.github.ctnstudio.ringingoodfortune.common.gameplay.festival;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class FestivalProgress {
    public static final ResourceLocation LABA_PREP =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "laba_prep");
    public static final ResourceLocation KITCHEN_GOD_BLESSING =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "kitchen_god_blessing");

    private FestivalProgress() {}

    public static boolean hasCompleted(ServerPlayer player, ResourceLocation id) {
        AdvancementHolder advancement = player.serverLevel().getServer().getAdvancements().get(id);
        return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
    }
}
