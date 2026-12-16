package top.ctnstudio.yearecho.common.item.festival;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import top.ctnstudio.yearecho.common.gameplay.festival.FestivalProgress;
import top.ctnstudio.yearecho.registry.ModItems;

public final class ReunionFoodItem extends FestivalFoodItem {
	public ReunionFoodItem(Properties properties, @Nullable Item container) {
		super(container, properties);
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return this == ModItems.GINGER_COLA.get() ? UseAnim.DRINK : super.getUseAnimation(stack);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
		ItemStack remaining = super.finishUsingItem(stack, level, user);
		if (user instanceof ServerPlayer player) {
			if (this == ModItems.DUMPLING.get()) {
				giveFortune(player);
				FestivalProgress.trigger(player, "dumpling_luck");
			} else if (this == ModItems.TANGYUAN.get() || this == ModItems.YUANXIAO.get()) {
				FestivalProgress.trigger(player, "eat_yuanxiao");
			}
		}
		return remaining;
	}

	private static void giveFortune(ServerPlayer player) {
		Item prize;
		MobEffectInstance blessing;
		switch (player.getRandom().nextInt(3)) {
			case 0 -> {
				prize = ModItems.COPPER_COIN.get();
				blessing = new MobEffectInstance(MobEffects.LUCK, 1200);
			}
			case 1 -> {
				prize = ModItems.CANDY.get();
				blessing = new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600);
			}
			default -> {
				prize = ModItems.RED_DATE.get();
				blessing = new MobEffectInstance(MobEffects.REGENERATION, 200);
			}
		}
		player.addEffect(blessing);
		player.displayClientMessage(Component.translatable("message.yearecho.dumpling.fortune",
				prize.getDefaultInstance().getHoverName(), Component.translatable(blessing.getDescriptionId())), true);
	}
}
