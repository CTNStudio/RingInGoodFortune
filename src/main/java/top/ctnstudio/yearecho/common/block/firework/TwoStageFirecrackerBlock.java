package top.ctnstudio.yearecho.common.block.firework;

import top.ctnstudio.yearecho.server.firecracker.PyroProgress;
import top.ctnstudio.yearecho.common.decoration.IncenseItem;
import top.ctnstudio.yearecho.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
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
import top.ctnstudio.yearecho.registry.ModDataComponents;
import top.ctnstudio.yearecho.registry.ModEntityTypes;
import top.ctnstudio.yearecho.util.firecracker.FirecrackerWaterproof;
import top.ctnstudio.yearecho.util.firecracker.FuseIgnitionUtil;

public class TwoStageFirecrackerBlock extends Block implements EntityBlock {
	private static final VoxelShape SHAPE = Block.box(5.5, 0.0, 5.5, 10.5, 11.5, 10.5);

	public TwoStageFirecrackerBlock(BlockBehaviour.Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FirecrackerWaterproof.COATED, false));
	}

	@Override
	public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FirecrackerWaterproof.COATED);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FirecrackerWaterproof.COATED,
				FirecrackerWaterproof.hasCoating(context.getItemInHand()));
	}

	@Override
	public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
		return RenderShape.ENTITYBLOCK_ANIMATED;
	}

	@Override
	@Nullable
	public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
		return new GeoPropBlockEntity(pos, state);
	}

	@Override
	public @NotNull VoxelShape getShape(
			@NotNull BlockState state,
			@NotNull BlockGetter level,
			@NotNull BlockPos pos,
			@NotNull CollisionContext context) {
		return SHAPE;
	}

	@Override
	public @NotNull VoxelShape getCollisionShape(
			@NotNull BlockState state,
			@NotNull BlockGetter level,
			@NotNull BlockPos pos,
			@NotNull CollisionContext context) {
		return SHAPE;
	}

	@Override
	public boolean canSurvive(@NotNull BlockState state, @NotNull LevelReader level, BlockPos pos) {
		return Block.canSupportCenter(level, pos.below(), Direction.UP);
	}

	@Override
	public @NotNull BlockState updateShape(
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
	public @NotNull InteractionResult use(
			@NotNull BlockState state,
			@NotNull Level level,
			@NotNull BlockPos pos,
			@NotNull Player player,
			@NotNull InteractionHand hand,
			@NotNull BlockHitResult hit) {
		ItemStack stack = player.getItemInHand(hand);
		if (!FuseIgnitionUtil.isIgniter(stack)) {
			return InteractionResult.PASS;
		}

		if (level instanceof ServerLevel server) {
			TwoStageFirecrackerEntity firecracker = new TwoStageFirecrackerEntity(
					ModEntityTypes.FIRECRACKER_TWO_STAGE.get(), server);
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
				ModSounds.ignite(server, pos);
			}
		}

		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (!level.isClientSide && level.getBlockEntity(pos) instanceof GeoPropBlockEntity prop) {
			prop.setFireworks(ModDataComponents.FIREWORKS.get(stack));
		}
	}
}
