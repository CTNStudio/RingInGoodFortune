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
import net.minecraft.util.Mth;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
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

    public static final EnumProperty<RedstoneSide> NORTH = BlockStateProperties.NORTH_REDSTONE;
    public static final EnumProperty<RedstoneSide> SOUTH = BlockStateProperties.SOUTH_REDSTONE;
    public static final EnumProperty<RedstoneSide> EAST = BlockStateProperties.EAST_REDSTONE;
    public static final EnumProperty<RedstoneSide> WEST = BlockStateProperties.WEST_REDSTONE;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final float MODEL_HALF_WIDTH = 1.25F;
    public static final float MODEL_HEIGHT = 1.2F;
    public static final float MODEL_BASE_Y = 0.006F * 16.0F;

    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 1.5, 16.0);
    private final Tier tier;

    public FuseWireBlock(BlockBehaviour.Properties properties, Tier tier) {
        super(properties);
        this.tier = tier;
        registerDefaultState(stateDefinition.any()
                .setValue(NORTH, RedstoneSide.NONE)
                .setValue(SOUTH, RedstoneSide.NONE)
                .setValue(EAST, RedstoneSide.NONE)
                .setValue(WEST, RedstoneSide.NONE)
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
        return state.getValue(LIT) ? RenderShape.INVISIBLE : RenderShape.MODEL;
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
        // 已点燃的引线锁定连接形态，避免邻格燃尽移除触发方块更新导致入口臂瞬间断开
        if (state.getValue(LIT)
                || (level.isClientSide() && level.getBlockEntity(pos) instanceof FuseWireBlockEntity wire && wire.isBurning())) {
            return state;
        }
        if (direction == Direction.UP) {
            return updateConnections(level, pos, state);
        }
        if (direction.getAxis().isHorizontal()) {
            boolean openAbove = !isConductor(level, pos.above());
            return state.setValue(propertyFor(direction), getConnectingSide(level, pos, direction, openAbove));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected void updateIndirectNeighbourShapes(BlockState state, LevelAccessor level, BlockPos pos,
                                                 int flags, int recursionLeft) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            cursor.setWithOffset(pos, dir);
            if (!(level.getBlockState(cursor).getBlock() instanceof FuseWireBlock)) {
                cursor.move(Direction.UP);
                BlockState upState = level.getBlockState(cursor);
                if (upState.getBlock() instanceof FuseWireBlock && !upState.getValue(LIT)) {
                    level.neighborShapeChanged(dir.getOpposite(), state, cursor, pos, flags, recursionLeft);
                }
                cursor.setWithOffset(pos, dir).move(Direction.DOWN);
                BlockState downState = level.getBlockState(cursor);
                if (downState.getBlock() instanceof FuseWireBlock && !downState.getValue(LIT)) {
                    level.neighborShapeChanged(dir.getOpposite(), state, cursor, pos, flags, recursionLeft);
                }
            }
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!oldState.is(state.getBlock()) && !level.isClientSide) {
            updateDiagonalNeighbors(level, pos);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!movedByPiston && !state.is(newState.getBlock())) {
            super.onRemove(state, level, pos, newState, false);
            if (!level.isClientSide) {
                updateDiagonalNeighbors(level, pos);
            }
        }
    }

    private static void updateDiagonalNeighbors(Level level, BlockPos pos) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos sidePos = pos.relative(dir);
            refreshIfUnlitWire(level, sidePos.above());
            refreshIfUnlitWire(level, sidePos.below());
        }
    }

    private static void refreshIfUnlitWire(Level level, BlockPos pos) {
        BlockState target = level.getBlockState(pos);
        if (target.getBlock() instanceof FuseWireBlock && !target.getValue(LIT)) {
            BlockState updated = updateConnections(level, pos, target);
            if (updated != target) {
                level.setBlock(pos, updated, Block.UPDATE_CLIENTS);
            }
        }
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
            Vec3 loc = hit.getLocation();
            float hitX = Mth.clamp((float) (loc.x - pos.getX()), 0.05F, 0.95F);
            float hitZ = Mth.clamp((float) (loc.z - pos.getZ()), 0.05F, 0.95F);
            if (igniteAtPoint(server, pos, hitX, hitZ, player.getUUID())) {
                FuseIgnitionUtil.consumeIgniter(player, hand, stack);
                server.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.85F, 1.3F);
            }
        } else if (level.getBlockEntity(pos) instanceof FuseWireBlockEntity wire) {
            wire.startBurningClientLocal(null);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    public static boolean ignite(ServerLevel server, BlockPos pos, @Nullable Direction entryDir, @Nullable UUID owner) {
        BlockState state = server.getBlockState(pos);
        if (!(state.getBlock() instanceof FuseWireBlock)) {
            return false;
        }
        if (!(server.getBlockEntity(pos) instanceof FuseWireBlockEntity wire)) {
            return false;
        }
        if (state.getValue(LIT)) {
            return entryDir != null && wire.addEdgeEntry(server, entryDir);
        }
        return wire.startBurningFromEdge(server, entryDir, owner);
    }

    public static boolean igniteAtPoint(ServerLevel server, BlockPos pos, float hitX, float hitZ, @Nullable UUID owner) {
        BlockState state = server.getBlockState(pos);
        if (!(state.getBlock() instanceof FuseWireBlock) || state.getValue(LIT)) {
            return false;
        }
        if (!(server.getBlockEntity(pos) instanceof FuseWireBlockEntity wire)) {
            return false;
        }
        return wire.startBurningAtPoint(server, hitX, hitZ, owner);
    }

    private static BlockState updateConnections(BlockGetter level, BlockPos pos, BlockState state) {
        boolean openAbove = !isConductor(level, pos.above());
        return state
                .setValue(NORTH, getConnectingSide(level, pos, Direction.NORTH, openAbove))
                .setValue(SOUTH, getConnectingSide(level, pos, Direction.SOUTH, openAbove))
                .setValue(EAST, getConnectingSide(level, pos, Direction.EAST, openAbove))
                .setValue(WEST, getConnectingSide(level, pos, Direction.WEST, openAbove));
    }

    public static RedstoneSide getConnectingSide(BlockGetter level, BlockPos pos, Direction dir, boolean openAbove) {
        BlockPos sidePos = pos.relative(dir);
        BlockState sideState = level.getBlockState(sidePos);
        if (openAbove) {
            boolean sturdyTop = sideState.isFaceSturdy(level, sidePos, Direction.UP) || sideState.is(Blocks.HOPPER);
            if (sturdyTop && canConnectWireOrTargetUp(level.getBlockState(sidePos.above()))) {
                return sideState.isFaceSturdy(level, sidePos, dir.getOpposite())
                        ? RedstoneSide.UP : RedstoneSide.SIDE;
            }
        }
        if (canConnectTo(sideState)) {
            return RedstoneSide.SIDE;
        }
        if (!sideState.isRedstoneConductor(level, sidePos)
                && canConnectWireOrTargetDown(level.getBlockState(sidePos.below()))) {
            return RedstoneSide.SIDE;
        }
        return RedstoneSide.NONE;
    }

    public static boolean isConductor(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos).isRedstoneConductor(level, pos);
    }

    private static boolean canConnectWireOrTargetUp(BlockState state) {
        return state.getBlock() instanceof FuseWireBlock || canConnectTo(state);
    }

    private static boolean canConnectWireOrTargetDown(BlockState state) {
        return state.getBlock() instanceof FuseWireBlock;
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

    public static EnumProperty<RedstoneSide> propertyFor(Direction direction) {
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
        if (level instanceof ServerLevel server) {
            if (!state.getValue(LIT)) {
                return null;
            }
            return createTickerHelper(type, ModBlockEntityTypes.FUSE_WIRE.get(),
                    (world, pos, blockState, blockEntity) -> blockEntity.tickServer(server));
        }
        return createTickerHelper(type, ModBlockEntityTypes.FUSE_WIRE.get(),
                (world, pos, blockState, blockEntity) -> blockEntity.tickClient(world));
    }

    public enum Tier implements StringRepresentable {
        STANDARD("fuse", 20, 5, 0x45B36B),
        FAST("fast_fuse", 10, 5, 0xF2C94C),
        STRONG("strong_fuse", 4, 5, 0xE63946);

        public static final Codec<Tier> CODEC = StringRepresentable.fromEnum(Tier::values);

        private final String serializedName;
        private final int burnTicks;
        private final int blastFuseTicks;
        private final int colorRgb;

        Tier(String serializedName, int burnTicks, int blastFuseTicks, int colorRgb) {
            this.serializedName = serializedName;
            this.burnTicks = burnTicks;
            this.blastFuseTicks = blastFuseTicks;
            this.colorRgb = colorRgb;
        }

        public int burnTicks() {
            return burnTicks;
        }

        public int blastFuseTicks() {
            return blastFuseTicks;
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
