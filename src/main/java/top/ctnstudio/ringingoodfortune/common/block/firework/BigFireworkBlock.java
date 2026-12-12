package top.ctnstudio.ringingoodfortune.common.block.firework;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import top.ctnstudio.ringingoodfortune.common.blockentity.geo.GeoPropBlockEntity;
import top.ctnstudio.ringingoodfortune.common.entity.firework.RideableFireworkEntity;
import top.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import top.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import top.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;

public class BigFireworkBlock extends Block implements EntityBlock {
	private static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 15.0, 13.0);

	public BigFireworkBlock(BlockBehaviour.Properties properties) {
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
			return hand == InteractionHand.MAIN_HAND ? tryRide(state, level, pos, player) : InteractionResult.PASS;
		}

		if (level instanceof ServerLevel server) {
			RideableFireworkEntity firework = new RideableFireworkEntity(ModEntityTypes.RIDEABLE_FIREWORK.get(), server);
			firework.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
			firework.setWaterproof(state.getValue(FirecrackerWaterproof.COATED));
			if (server.getBlockEntity(pos) instanceof GeoPropBlockEntity propBlock) {
				firework.setFireworks(propBlock.getFireworks());
			}
			firework.ignite(player.getUUID());
			if (firework.replaceBlockAndClaimBasin(server, pos, state)) {
				FuseIgnitionUtil.consumeIgniter(player, hand, stack);
				server.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
			}
		}

		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	private InteractionResult tryRide(BlockState state, Level level, BlockPos pos, Player player) {
		if (player.isShiftKeyDown()
				|| !player.getMainHandItem().isEmpty()
				|| FuseIgnitionUtil.isIgniter(player.getOffhandItem())) {
			return InteractionResult.PASS;
		}

		if (level instanceof ServerLevel server) {
			RideableFireworkEntity firework = new RideableFireworkEntity(ModEntityTypes.RIDEABLE_FIREWORK.get(), server);
			firework.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
			firework.setWaterproof(state.getValue(FirecrackerWaterproof.COATED));
			if (server.getBlockEntity(pos) instanceof GeoPropBlockEntity propBlock) {
				firework.setFireworks(propBlock.getFireworks());
			}
			if (firework.replaceBlockAndClaimBasin(server, pos, state)) {
				player.startRiding(firework);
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
