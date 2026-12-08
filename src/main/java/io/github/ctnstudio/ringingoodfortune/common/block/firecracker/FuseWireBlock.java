package io.github.ctnstudio.ringingoodfortune.common.block.firecracker;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.BigFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.FestivalFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.TwoStageFirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FuseWireBlockEntity;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlockEntityTypes;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public final class FuseWireBlock extends BaseEntityBlock {
    public static final MapCodec<FuseWireBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            propertiesCodec(),
            Tier.CODEC.fieldOf("tier").forGetter(FuseWireBlock::tier)
    ).apply(instance, FuseWireBlock::new));

    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 1.5, 16.0);
    private final Tier tier;

    public FuseWireBlock(BlockBehaviour.Properties properties, Tier tier) {
        super(properties);
        this.tier = tier;
        registerDefaultState(stateDefinition.any()
                .setValue(NORTH, false)
                .setValue(SOUTH, false)
                .setValue(EAST, false)
                .setValue(WEST, false)
                .setValue(LIT, false));
    }

    public Tier tier() {
        return tier;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, SOUTH, EAST, WEST, LIT);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return updateConnections(context.getLevel(), context.getClickedPos(), defaultBlockState());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (direction.getAxis().isHorizontal()) {
            return state.setValue(propertyFor(direction), canConnectTo(neighborState));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (level instanceof ServerLevel server && !state.getValue(LIT)) {
            BlockState neighborState = server.getBlockState(neighborPos);
            if (neighborState.is(Blocks.FIRE) || neighborState.is(Blocks.SOUL_FIRE) || neighborState.is(Blocks.LAVA)) {
                Direction from = Direction.fromDelta(
                        neighborPos.getX() - pos.getX(),
                        0,
                        neighborPos.getZ() - pos.getZ());
                ignite(server, pos, from, null);
            }
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(LIT) || !FuseIgnitionUtil.isIgniter(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level instanceof ServerLevel server) {
            Direction entry = nearestHorizontalEdge(pos, hit.getLocation());
            if (ignite(server, pos, entry, player.getUUID())) {
                FuseIgnitionUtil.consumeIgniter(player, hand, stack);
                server.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.85F, 1.3F);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    public static boolean ignite(ServerLevel server, BlockPos pos, @Nullable Direction entryDir, @Nullable UUID owner) {
        BlockState state = server.getBlockState(pos);
        if (!(state.getBlock() instanceof FuseWireBlock) || state.getValue(LIT)) {
            return false;
        }
        if (!(server.getBlockEntity(pos) instanceof FuseWireBlockEntity wire)) {
            return false;
        }
        return wire.startBurning(server, entryDir, owner);
    }

    private static Direction nearestHorizontalEdge(BlockPos pos, Vec3 hitLocation) {
        double dx = hitLocation.x - (pos.getX() + 0.5);
        double dz = hitLocation.z - (pos.getZ() + 0.5);
        if (Math.abs(dx) < 0.08 && Math.abs(dz) < 0.08) {
            return null;
        }
        if (Math.abs(dx) >= Math.abs(dz)) {
            return dx >= 0.0 ? Direction.EAST : Direction.WEST;
        }
        return dz >= 0.0 ? Direction.SOUTH : Direction.NORTH;
    }

    private static BlockState updateConnections(LevelReader level, BlockPos pos, BlockState state) {
        return state
                .setValue(NORTH, canConnectTo(level.getBlockState(pos.north())))
                .setValue(SOUTH, canConnectTo(level.getBlockState(pos.south())))
                .setValue(EAST, canConnectTo(level.getBlockState(pos.east())))
                .setValue(WEST, canConnectTo(level.getBlockState(pos.west())));
    }

    public static boolean canConnectTo(BlockState state) {
        Block block = state.getBlock();
        return block instanceof FuseWireBlock
                || block instanceof FirecrackerBlock
                || block instanceof SimpleFireworkBlock
                || block instanceof FestivalFireworkBlock
                || block instanceof BigFireworkBlock
                || block instanceof TwoStageFirecrackerBlock
                || block instanceof TntBlock;
    }

    public static BooleanProperty propertyFor(Direction direction) {
        return switch (direction) {
            case NORTH -> NORTH;
            case SOUTH -> SOUTH;
            case EAST -> EAST;
            case WEST -> WEST;
            default -> NORTH;
        };
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FuseWireBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!(level instanceof ServerLevel server) || !state.getValue(LIT)) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntityTypes.FUSE_WIRE.get(),
                (world, pos, blockState, blockEntity) -> blockEntity.tickServer(server));
    }

    public enum Tier implements StringRepresentable {
        STANDARD("fuse", 20, 0x45B36B),
        FAST("fast_fuse", 10, 0xF2C94C),
        STRONG("strong_fuse", 4, 0xE63946);

        public static final Codec<Tier> CODEC = StringRepresentable.fromEnum(Tier::values);

        private final String serializedName;
        private final int burnTicks;
        private final int colorRgb;

        Tier(String serializedName, int burnTicks, int colorRgb) {
            this.serializedName = serializedName;
            this.burnTicks = burnTicks;
            this.colorRgb = colorRgb;
        }

        public int burnTicks() {
            return burnTicks;
        }

        public int colorRgb() {
            return colorRgb;
        }

        @Override
        public String getSerializedName() {
            return serializedName;
        }
    }
}
