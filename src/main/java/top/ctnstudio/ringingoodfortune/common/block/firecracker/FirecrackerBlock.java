package top.ctnstudio.ringingoodfortune.common.block.firecracker;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
import top.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseMode;
import top.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import top.ctnstudio.ringingoodfortune.registry.ModBlockEntityTypes;
import top.ctnstudio.ringingoodfortune.registry.ModBlocks;
import top.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import top.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import top.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;

import java.util.List;
import java.util.Locale;

public class FirecrackerBlock extends BaseEntityBlock {
	private static final Codec<FuseMode> FUSE_MODE_CODEC = Codec.STRING.comapFlatMap(
			FirecrackerBlock::parseFuseMode,
			mode -> mode.name().toLowerCase(Locale.ROOT));

	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	private static final VoxelShape UPRIGHT_SHAPE = Shapes.create(ModEntityTypes.FIRECRACKER_BOUNDS.move(0.5, 0.0, 0.5));
	private static final VoxelShape MATCH_SHAPE = Block.box(6.0, 0.0, 3.0, 10.0, 4.0, 13.0);
	private final FuseMode fuseMode;
	private final int randomTickReduction;

	public FirecrackerBlock(BlockBehaviour.Properties properties) {
		this(properties, FuseMode.DEADLINE, 0);
	}

	public FirecrackerBlock(BlockBehaviour.Properties properties, FuseMode fuseMode, int randomTickReduction) {
		super(properties);
		if (fuseMode == FuseMode.RANDOM_TICK_ACCELERATION && randomTickReduction <= 0) {
			throw new IllegalArgumentException("randomTickReduction must be positive");
		}

		this.fuseMode = fuseMode;
		this.randomTickReduction = randomTickReduction;
		registerDefaultState(stateDefinition.any().setValue(LIT, false));
	}

	private static DataResult<FuseMode> parseFuseMode(String name) {
		try {
			return DataResult.success(FuseMode.valueOf(name.toUpperCase(Locale.ROOT)));
		} catch (IllegalArgumentException exception) {
			return DataResult.error(() -> "Unknown fuse mode: " + name);
		}
	}

	public FuseMode fuseMode() {
		return fuseMode;
	}

	public boolean isMatchCracker() {
		return this == ModBlocks.MATCH_CRACKER.get();
	}

	public int fuseDuration() {
		return isMatchCracker() ? FuseState.MATCH_CRACKER_DURATION : FuseState.STANDARD_DURATION;
	}

	@Override
	public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LIT);
	}

	@Override
	public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
		return RenderShape.ENTITYBLOCK_ANIMATED;
	}

	@Override
	public @NotNull VoxelShape getShape(
			@NotNull BlockState state,
			@NotNull BlockGetter level,
			@NotNull BlockPos position,
			@NotNull CollisionContext context) {
		return isMatchCracker() ? MATCH_SHAPE : UPRIGHT_SHAPE;
	}

	@Override
	public @NotNull VoxelShape getCollisionShape(
			@NotNull BlockState state,
			@NotNull BlockGetter level,
			@NotNull BlockPos position,
			@NotNull CollisionContext context) {
		return isMatchCracker() ? MATCH_SHAPE : UPRIGHT_SHAPE;
	}

	@Override
	@Nullable
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(LIT, ModDataComponents.FUSE.has(context.getItemInHand()));
	}

	@Override
	public BlockEntity newBlockEntity(@NotNull BlockPos position, @NotNull BlockState state) {
		return new FirecrackerBlockEntity(position, state);
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
		List<ItemStack> drops = super.getDrops(state, builder);
		if (builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof FirecrackerBlockEntity block) {
			FuseState fuse = block.itemFuse(builder.getLevel());
			for (ItemStack drop : drops) {
				if (!drop.is(asItem())) continue;
				if (fuse != null) ModDataComponents.FUSE.set(drop, fuse);
				if (block.isCoated()) ModDataComponents.HONEYCOMB_WATERPROOF.set(drop, true);
			}
		}
		return drops;
	}

	@Override
	public void setPlacedBy(
			@NotNull Level level,
			@NotNull BlockPos position,
			@NotNull BlockState state,
			@Nullable LivingEntity placer,
			@NotNull ItemStack stack) {
		if (level instanceof ServerLevel server && level.getBlockEntity(position) instanceof FirecrackerBlockEntity blockEntity) {
			blockEntity.setWaterproof(Boolean.TRUE.equals(ModDataComponents.HONEYCOMB_WATERPROOF.get(stack)));
			FuseState fuse = ModDataComponents.FUSE.get(stack);
			if (fuse != null) {
				blockEntity.startFuse(server, fuse);
			}
		}
	}

	@Override
	public @NotNull InteractionResult use(
			BlockState state,
			@NotNull Level level,
			@NotNull BlockPos position,
			@NotNull Player player,
			@NotNull InteractionHand hand,
			@NotNull BlockHitResult hit) {
		ItemStack stack = player.getItemInHand(hand);
		if (!state.getValue(LIT) && isMatchCracker() && !player.isShiftKeyDown()) {
			if (level instanceof ServerLevel server
					&& level.getBlockEntity(position) instanceof FirecrackerBlockEntity blockEntity
					&& blockEntity.ignite(server, player.getUUID())) {
				server.playSound(null, position, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.9F, 1.35F);
			}
			return InteractionResult.sidedSuccess(level.isClientSide);
		}

		if (state.getValue(LIT) || !FuseIgnitionUtil.isIgniter(stack)) {
			return InteractionResult.PASS;
		}

		if (level instanceof ServerLevel server && level.getBlockEntity(position) instanceof FirecrackerBlockEntity blockEntity
				&& blockEntity.ignite(server, player.getUUID())) {
			FuseIgnitionUtil.consumeIgniter(player, hand, stack);
		}

		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	@Override
	public boolean isRandomlyTicking(BlockState state) {
		return state.getValue(LIT) && fuseMode == FuseMode.RANDOM_TICK_ACCELERATION;
	}

	@Override
	public void randomTick(
			@NotNull BlockState state,
			@NotNull ServerLevel level,
			@NotNull BlockPos position,
			@NotNull RandomSource random) {
		if (isRandomlyTicking(state) && level.getBlockEntity(position) instanceof FirecrackerBlockEntity blockEntity) {
			blockEntity.accelerateDeadline(level, randomTickReduction);
		}
	}

	@Override
	@Nullable
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
			@NotNull Level level,
			@NotNull BlockState state,
			@NotNull BlockEntityType<T> type) {
		if (!(level instanceof ServerLevel server) || !state.getValue(LIT)) {
			return null;
		}

		return createTickerHelper(type, ModBlockEntityTypes.FIRECRACKER.get(),
				(world, position, blockState, blockEntity) -> blockEntity.advance(server));
	}
}
