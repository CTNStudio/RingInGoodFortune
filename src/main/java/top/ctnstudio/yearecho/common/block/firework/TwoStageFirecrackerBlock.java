package top.ctnstudio.yearecho.common.block.firework;

import top.ctnstudio.yearecho.common.decoration.IncenseItem;
import top.ctnstudio.yearecho.server.firecracker.PyroProgress;
import top.ctnstudio.yearecho.registry.YearEchoSounds;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.ctnstudio.yearecho.common.blockentity.geo.GeoPropBlockEntity;
import top.ctnstudio.yearecho.common.entity.firework.TwoStageFirecrackerEntity;
import top.ctnstudio.yearecho.registry.YearEchoEntityTypes;
import top.ctnstudio.yearecho.util.firecracker.FirecrackerWaterproof;
import top.ctnstudio.yearecho.util.firecracker.FuseIgnitionUtil;

public class TwoStageFirecrackerBlock extends Block implements EntityBlock {
	public static final MapCodec<TwoStageFirecrackerBlock> CODEC = simpleCodec(TwoStageFirecrackerBlock::new);
	private static final VoxelShape SHAPE = Block.box(5.5, 0.0, 5.5, 10.5, 11.5, 10.5);

	public TwoStageFirecrackerBlock(BlockBehaviour.Properties properties) {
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
	protected @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
		return RenderShape.ENTITYBLOCK_ANIMATED;
	}

	@Override
	@Nullable
	public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
		return new GeoPropBlockEntity(pos, state);
	}

	@Override
	protected @NotNull VoxelShape getShape(
			@NotNull BlockState state,
			@NotNull BlockGetter level,
			@NotNull BlockPos pos,
			@NotNull CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected @NotNull VoxelShape getCollisionShape(
			@NotNull BlockState state,
			@NotNull BlockGetter level,
			@NotNull BlockPos pos,
			@NotNull CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean canSurvive(@NotNull BlockState state, @NotNull LevelReader level, BlockPos pos) {
		return Block.canSupportCenter(level, pos.below(), Direction.UP);
	}

	@Override
	protected @NotNull BlockState updateShape(
			@NotNull BlockState state,
			@NotNull Direction direction,
			@NotNull BlockState neighborState,
			@NotNull LevelAccessor level,
			@NotNull BlockPos pos,
			@NotNull BlockPos neighborPos) {
		if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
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
		if (!FuseIgnitionUtil.isIgniter(stack)) {
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		}

		if (level instanceof ServerLevel server) {
			TwoStageFirecrackerEntity firecracker = new TwoStageFirecrackerEntity(
					YearEchoEntityTypes.FIRECRACKER_TWO_STAGE.get(), server);
			firecracker.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
			firecracker.setWaterproof(state.getValue(FirecrackerWaterproof.COATED));
			if (server.getBlockEntity(pos) instanceof GeoPropBlockEntity propBlock) {
				firecracker.setFireworks(propBlock.getFireworks());
			}
			firecracker.ignite(player.getUUID());
			if (firecracker.replaceBlockAndClaimBasin(server, pos, state)) {
				PyroProgress.entityLit(firecracker, player.getUUID());
				if (IncenseItem.isLit(stack)) IncenseItem.litCracker(player);
				FuseIgnitionUtil.consumeIgniter(player, hand, stack);
				YearEchoSounds.ignite(server, pos);
			}
		}

		return ItemInteractionResult.sidedSuccess(level.isClientSide);
	}
}
