package top.ctnstudio.ringingoodfortune.common.item.firecracker;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownSnapCracker;
import top.ctnstudio.ringingoodfortune.registry.RGFEntityTypes;
import top.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;

public class SnapCrackerItem extends Item {
	private static final int THROW_COOLDOWN_TICKS = 6;
	private static final float THROW_SPEED = 1.4F;
	private static final float THROW_INACCURACY = 1.0F;

	public SnapCrackerItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, @NotNull InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL,
				0.5F, 0.6F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
		player.getCooldowns().addCooldown(this, THROW_COOLDOWN_TICKS);

		if (!level.isClientSide) {
			ThrownSnapCracker projectile = new ThrownSnapCracker(RGFEntityTypes.THROWN_SNAP_CRACKER.get(), level);
			projectile.setOwner(player);
			projectile.setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
			projectile.setItem(stack.copyWithCount(1));
			projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F,
					THROW_SPEED, THROW_INACCURACY);
			if (level.addFreshEntity(projectile)) {
				FuseIgnitionUtil.consumeLaunched(player, stack);
			}
		}

		player.awardStat(Stats.ITEM_USED.get(this));
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}
}
