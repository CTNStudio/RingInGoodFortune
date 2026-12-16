package top.ctnstudio.yearecho.common.block.firecracker;

import top.ctnstudio.yearecho.common.decoration.IncenseItem;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.LevelAccessor;
import top.ctnstudio.yearecho.network.clientbound.FirecrackerBurstPayload.Style;
import top.ctnstudio.yearecho.registry.YearEchoSounds;
import top.ctnstudio.yearecho.server.firecracker.PyroProgress;
import top.ctnstudio.yearecho.server.firecracker.FirecrackerExplosion;
import top.ctnstudio.yearecho.util.firecracker.FuseIgnitionUtil;
import java.util.UUID;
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
import top.ctnstudio.yearecho.util.firecracker.FirecrackerWaterproof;

public final class BigRedCrackerBlock extends Block {
	public static final BooleanProperty HANGING = BlockStateProperties.HANGING;
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	public static final IntegerProperty SEGMENTS = IntegerProperty.create("segments", 1, 4);
	private static final int INTERVAL = 5;
	public static final MapCodec<BigRedCrackerBlock> CODEC = simpleCodec(BigRedCrackerBlock::new);

	public BigRedCrackerBlock(BlockBehaviour.Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FirecrackerWaterproof.COATED, false)
				.setValue(HANGING, false).setValue(LIT, false).setValue(SEGMENTS, 4));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FirecrackerWaterproof.COATED, HANGING, LIT, SEGMENTS);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = defaultBlockState().setValue(FirecrackerWaterproof.COATED,
				FirecrackerWaterproof.hasCoating(context.getItemInHand()));
		boolean hanging = context.getClickedFace() == Direction.DOWN;
		state = state.setValue(HANGING, hanging);
		if (state.canSurvive(context.getLevel(), context.getClickedPos())) return state;
		state = state.setValue(HANGING, !hanging);
		return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		Direction support = state.getValue(HANGING) ? Direction.UP : Direction.DOWN;
		return Block.canSupportCenter(level, pos.relative(support), support.getOpposite());
	}

	@Override
	protected @NotNull BlockState updateShape(
			@NotNull BlockState state,
			@NotNull Direction direction,
			@NotNull BlockState neighborState,
			@NotNull LevelAccessor level,
			@NotNull BlockPos pos,
			@NotNull BlockPos neighborPos) {
		if (direction == (state.getValue(HANGING) ? Direction.UP : Direction.DOWN) && !state.canSurvive(level, pos)) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		int remaining = state.getValue(SEGMENTS);
		return state.getValue(HANGING) ? Block.box(5, 16 - remaining * 4, 5, 11, 16, 11)
				: Block.box(1, 0, 5, 1 + remaining * 3.5, 3, 11);
	}

	public static boolean ignite(ServerLevel server, BlockPos pos, UUID owner) {
		BlockState state = server.getBlockState(pos);
		if (!(state.getBlock() instanceof BigRedCrackerBlock) || state.getValue(LIT)
				|| !server.setBlockAndUpdate(pos, state.setValue(LIT, true))) return false;
		PyroProgress.redLit(server, pos, owner);
		YearEchoSounds.ignite(server, pos);
		server.scheduleTick(pos, state.getBlock(), INTERVAL);
		return true;
	}

	@Override
	protected void tick(BlockState state, ServerLevel server, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT)) return;
		int remaining = state.getValue(SEGMENTS);
		boolean last = remaining == 1;
		Vec3 point = state.getValue(HANGING)
				? Vec3.atBottomCenterOf(pos).add(0, 1.125 - remaining * 0.25, 0)
				: Vec3.atBottomCenterOf(pos).add(remaining * 0.21875 - 0.546875, 0.12, 0);
		UUID owner = PyroProgress.redPop(server, pos, last);
		FirecrackerExplosion.burstLight(server, point, null, owner, last ? Style.STRING_FINALE : Style.STRING_POP);
		if (last) server.removeBlock(pos, false);
		else if (server.setBlockAndUpdate(pos, state.setValue(SEGMENTS, remaining - 1))) {
			server.scheduleTick(pos, this, INTERVAL);
		}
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
		if (player.isSpectator() || state.getValue(LIT)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		if (FuseIgnitionUtil.isIgniter(stack)) {
			if (level instanceof ServerLevel server) {
				if (!ignite(server, pos, player.getUUID())) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
				if (IncenseItem.isLit(stack)) IncenseItem.litCracker(player);
				FuseIgnitionUtil.consumeIgniter(player, hand, stack);
			}
			return ItemInteractionResult.sidedSuccess(level.isClientSide);
		}
		boolean waxing = stack.is(Items.HONEYCOMB);
		if (state.getValue(FirecrackerWaterproof.COATED) == waxing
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
