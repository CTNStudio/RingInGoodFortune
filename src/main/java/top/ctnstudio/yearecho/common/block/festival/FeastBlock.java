package top.ctnstudio.yearecho.common.block.festival;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import top.ctnstudio.yearecho.common.gameplay.festival.FestivalProgress;
import top.ctnstudio.yearecho.registry.ModBlocks;

public final class FeastBlock extends Block {
	public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 1, 4);
	private static final MapCodec<FeastBlock> CODEC = simpleCodec(FeastBlock::new);
	private static final VoxelShape FISH = box(1, 0, 3, 15, 4, 13);
	private static final VoxelShape POT = box(1.75, 0, 1.75, 14.25, 5.5, 14.25);
	private static final VoxelShape CAKE = box(1, 0, 2, 15, 4.25, 14);

	public FeastBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(SERVINGS, 4));
	}

	@Override
	public MapCodec<FeastBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(SERVINGS);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		if (state.is(ModBlocks.WHOLE_FISH.get())) return FISH;
		return state.is(ModBlocks.POON_CHOI.get()) ? POT : CAKE;
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
			Direction side, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
		if (side == Direction.DOWN && !state.canSurvive(level, pos)) return Blocks.AIR.defaultBlockState();
		return super.updateShape(state, level, ticks, pos, side, neighborPos, neighbor, random);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!player.getMainHandItem().isEmpty() || player.isSpectator() || player.getCooldowns().isOnCooldown(asItem().getDefaultInstance())) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) return InteractionResult.SUCCESS;
		if (!(player instanceof ServerPlayer diner) || level.getBlockState(pos) != state) return InteractionResult.PASS;

		int remaining = state.getValue(SERVINGS) - 1;
		boolean served = remaining == 0 ? level.removeBlock(pos, false)
				: level.setBlockAndUpdate(pos, state.setValue(SERVINGS, remaining));
		if (!served) return InteractionResult.PASS;

		diner.getCooldowns().addCooldown(asItem().getDefaultInstance(), 12);
		diner.getFoodData().eat(4, 0.6F);
		level.gameEvent(diner, GameEvent.EAT, pos);
		level.playSound(null, pos, SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.45F, 1.2F);
		for (Player guest : level.players()) {
			if (guest.isAlive() && !guest.isSpectator() && pos.closerToCenterThan(guest.position(), 5)) {
				guest.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200));
			}
		}
		FestivalProgress.trigger(diner, "share_feast");
		return InteractionResult.SUCCESS;
	}
}
