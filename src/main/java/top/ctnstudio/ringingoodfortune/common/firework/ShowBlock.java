package top.ctnstudio.ringingoodfortune.common.firework;

import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import top.ctnstudio.ringingoodfortune.client.firework.WorkbenchScreen;
import top.ctnstudio.ringingoodfortune.common.entity.firework.FireworkCarrierEntity;
import top.ctnstudio.ringingoodfortune.common.gameplay.placement.PropPlacement;
import top.ctnstudio.ringingoodfortune.registry.ModBlocks;
import top.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;

public final class ShowBlock extends Block {
	private static final MapCodec<ShowBlock> CODEC = simpleCodec(ShowBlock::new);
	private static final VoxelShape RACK = box(1, 0, 1, 15, 10, 15);

	public ShowBlock(Properties properties) { super(properties); }

	@Override
	protected MapCodec<? extends Block> codec() { return CODEC; }

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.is(ModBlocks.FIREWORK_RACK.get()) ? RACK : super.getShape(state, level, pos, context);
	}

	public static boolean interact(Level level, BlockPos pos, Player player, InteractionHand hand) {
		if (player.isSpectator() || !player.mayBuild() || player.distanceToSqr(pos.getCenter()) > 36) return false;
		var stack = player.getItemInHand(hand);
		if (level.getBlockState(pos).is(ModBlocks.FIREWORK_WORKBENCH.get())) {
			if (hand != InteractionHand.MAIN_HAND) return false;
			if (level.isClientSide()) {
				if (ShowItems.count(stack) == 0) player.sendOverlayMessage(Component.translatable("show.ring_in_good_fortune.hold"));
				else WorkbenchScreen.open(pos, stack);
			}
			return true;
		}
		if (!level.getBlockState(pos).is(ModBlocks.FIREWORK_RACK.get())) return false;
		if (!(level instanceof ServerLevel server)) return true;
		for (var holder : server.getEntitiesOfClass(FireworkCarrierEntity.class, new AABB(pos).inflate(2))) {
			if (holder.onRack(pos)) {
				if (!player.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND && stack.isEmpty() && FuseIgnitionUtil.isIgniter(player.getOffhandItem())) {
					holder.interact(player, InteractionHand.OFF_HAND, Vec3.ZERO);
				} else holder.interact(player, hand, Vec3.ZERO);
				return true;
			}
		}
		if (ShowItems.count(stack) == 0) {
			player.sendOverlayMessage(Component.translatable("show.ring_in_good_fortune.mount"));
			return true;
		}
		if (PropPlacement.create(level, stack, player) instanceof FireworkCarrierEntity holder) {
			holder.mount(pos, new Vec3(0, 1, 0));
			if (server.noCollision(holder, holder.getBoundingBox()) && server.addFreshEntity(holder)) {
				if (!player.getAbilities().instabuild) stack.shrink(1);
				server.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
			}
		}
		return true;
	}
}
