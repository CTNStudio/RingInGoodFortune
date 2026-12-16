package top.ctnstudio.yearecho.common.item.festival;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import top.ctnstudio.yearecho.common.gameplay.festival.PerformanceParticles;
import top.ctnstudio.yearecho.registry.ModItems;

public final class FestivalPerformanceItem extends Item {
	public FestivalPerformanceItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResult.CONSUME;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity user) {
		return this == ModItems.IRON_FLOWER.get() ? 60 : 100;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return this == ModItems.IRON_FLOWER.get() ? ItemUseAnimation.BRUSH : ItemUseAnimation.TOOT_HORN;
	}

	@Override
	public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
		int tick = getUseDuration(stack, user) - remaining;
		boolean iron = this == ModItems.IRON_FLOWER.get();
		boolean dragon = this == ModItems.DRAGON_DANCE.get();
		if (level.isClientSide()) {
			if (iron) PerformanceParticles.ironFlower(level, user, tick);
			else if (dragon) PerformanceParticles.dragon(level, user, tick);
			else PerformanceParticles.lion(level, user, tick);
		} else if (iron && tick % 20 == 0) {
			level.playSound(null, user.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.6F, 1.25F);
		} else if (!iron && tick % (dragon ? 10 : 6) == 0) {
			float pitch = tick % (dragon ? 20 : 18) == 0 ? 0.65F : 1.1F;
			level.playSound(null, user.blockPosition(), SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.PLAYERS, 1, pitch);
		}
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
		if (user instanceof Player player && !level.isClientSide()) player.getCooldowns().addCooldown(stack, 20);
		return stack;
	}
}
