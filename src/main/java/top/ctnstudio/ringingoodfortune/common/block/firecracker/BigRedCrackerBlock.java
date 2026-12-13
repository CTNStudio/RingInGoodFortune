package top.ctnstudio.ringingoodfortune.common.block.firecracker;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;

public final class BigRedCrackerBlock extends Block {
	public static final MapCodec<BigRedCrackerBlock> CODEC = simpleCodec(BigRedCrackerBlock::new);

	public BigRedCrackerBlock(BlockBehaviour.Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FirecrackerWaterproof.COATED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FirecrackerWaterproof.COATED);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FirecrackerWaterproof.COATED,
				FirecrackerWaterproof.hasCoating(context.getItemInHand()));
	}

	@Override
	protected @NotNull MapCodec<? extends Block> codec() {
		return CODEC;
	}

	@Override
	protected @NotNull ItemInteractionResult useItemOn(
			@NotNull ItemStack stack,
			@NotNull BlockState state,
			@NotNull Level level,
			@NotNull BlockPos pos,
			@NotNull Player player,
			@NotNull InteractionHand hand,
			@NotNull BlockHitResult hit) {
		boolean waxing = stack.is(Items.HONEYCOMB);
		if (player.isSpectator() || state.getValue(FirecrackerWaterproof.COATED) == waxing
				|| !waxing && !FirecrackerWaterproof.isUnwaxTool(stack)) {
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		}
		if (level instanceof ServerLevel server) {
			if (!server.setBlockAndUpdate(pos, state.setValue(FirecrackerWaterproof.COATED, waxing))) {
				return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
			}
			if (waxing) {
				stack.consume(1, player);
			} else {
				stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
			}
			server.playSound(null, pos, waxing ? SoundEvents.HONEYCOMB_WAX_ON : SoundEvents.AXE_WAX_OFF,
					SoundSource.BLOCKS, 1.0F, 1.0F);
			server.sendParticles(waxing ? ParticleTypes.WAX_ON : ParticleTypes.WAX_OFF,
					pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.4, 0.4, 0.4, 0.0);
		}
		return ItemInteractionResult.sidedSuccess(level.isClientSide);
	}
}
