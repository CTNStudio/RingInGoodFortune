package top.ctnstudio.yearecho.common.firework;

import net.minecraft.server.level.ServerLevel;
import top.ctnstudio.yearecho.common.resource.FireworkLocators;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.ctnstudio.yearecho.api.firework.FireworkProgram;
import top.ctnstudio.yearecho.registry.YearEchoSounds;
import top.ctnstudio.yearecho.util.firecracker.FuseIgnitionUtil;

public final class LongFireworkTubeItem extends Item {
	public LongFireworkTubeItem(Properties properties) {
		super(properties.stacksTo(1));
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		InteractionHand ignitionHand = FuseIgnitionUtil.findIgnitionHand(player, hand);
		if (ignitionHand == null || player.isUsingItem()) return InteractionResultHolder.pass(stack);
		player.startUsingItem(hand);
		if (!player.isUsingItem()) return InteractionResultHolder.fail(stack);
		if (level instanceof ServerLevel server) {
			FuseIgnitionUtil.consumeIgniter(player, ignitionHand, player.getItemInHand(ignitionHand));
			YearEchoSounds.ignite(server, player);
		}
		return InteractionResultHolder.consume(stack);
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity entity) {
		return 72000;
	}

	@Override
	public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
		if (!(level instanceof ServerLevel server) || !(user instanceof Player player)) return;
		int elapsed = 72000 - remaining;
		FireworkProgram program = FireworkProgram.decode(ShowItems.data(stack));
		int fuse = program == null ? 16 : program.fuse();
		int gap = program == null ? FireworkProgram.DEFAULT_INTERVAL : program.interval();
		if (elapsed < fuse || (elapsed - fuse) % gap != 0) return;
		int fired = ShowItems.progress(stack);
		var axis = player.getLookAngle();
		var local = FireworkLocators.launch("firework_tube_long", player.getUUID(), fired);
		var side = player.getUpVector(1.0F).cross(axis).normalize();
		var origin = player.getEyePosition().add(axis.scale(local.y - 0.425))
				.add(side.scale(local.x)).add(axis.cross(side).scale(local.z));
		if (!ShowItems.launch(server, player, origin, axis,
				ShowItems.inherited(stack), program, fired, player.getUsedItemHand())) return;
		if (fired + 1 < ShowItems.count(stack)) {
			ShowItems.progress(stack, fired + 1);
		} else {
			ShowItems.progress(stack, 0);
			player.stopUsingItem();
			if (!player.getAbilities().instabuild) stack.shrink(1);
		}
	}
}
