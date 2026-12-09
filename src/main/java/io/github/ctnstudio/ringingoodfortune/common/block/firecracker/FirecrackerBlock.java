package io.github.ctnstudio.ringingoodfortune.common.block.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseMode;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlockEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class FirecrackerBlock extends BaseEntityBlock {
    private static final Codec<FuseMode> FUSE_MODE_CODEC = Codec.STRING.comapFlatMap(
            FirecrackerBlock::parseFuseMode,
            mode -> mode.name().toLowerCase(Locale.ROOT));
    public static final MapCodec<FirecrackerBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            propertiesCodec(),
            FUSE_MODE_CODEC.optionalFieldOf("fuse_mode", FuseMode.DEADLINE).forGetter(FirecrackerBlock::fuseMode),
            Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("random_tick_reduction", 0)
                    .forGetter(block -> block.randomTickReduction)
    ).apply(instance, FirecrackerBlock::new));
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

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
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
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos position, CollisionContext context) {
        return isMatchCracker() ? MATCH_SHAPE : UPRIGHT_SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos position, CollisionContext context) {
        return isMatchCracker() ? MATCH_SHAPE : UPRIGHT_SHAPE;
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(LIT, context.getItemInHand().has(ModDataComponents.FUSE.get()));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new FirecrackerBlockEntity(position, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos position, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (level instanceof ServerLevel server && level.getBlockEntity(position) instanceof FirecrackerBlockEntity blockEntity) {
            FuseState fuse = stack.get(ModDataComponents.FUSE.get());
            if (fuse != null) {
                blockEntity.startFuse(server, fuse);
            }
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos position,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!state.getValue(LIT) && isMatchCracker() && !player.isShiftKeyDown()) {
            if (level instanceof ServerLevel server
                    && level.getBlockEntity(position) instanceof FirecrackerBlockEntity blockEntity
                    && blockEntity.ignite(server, player.getUUID())) {
                server.playSound(null, position, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.9F, 1.35F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (state.getValue(LIT) || !FuseIgnitionUtil.isIgniter(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (level instanceof ServerLevel server && level.getBlockEntity(position) instanceof FirecrackerBlockEntity blockEntity
                && blockEntity.ignite(server, player.getUUID())) {
            FuseIgnitionUtil.consumeIgniter(player, hand, stack);
        }

        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos position,
            Player player, BlockHitResult hit) {
        if (state.getValue(LIT) || !isMatchCracker() || player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }

        if (level instanceof ServerLevel server
                && level.getBlockEntity(position) instanceof FirecrackerBlockEntity blockEntity
                && blockEntity.ignite(server, player.getUUID())) {
            server.playSound(null, position, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.9F, 1.35F);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(LIT) && fuseMode == FuseMode.RANDOM_TICK_ACCELERATION;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos position, RandomSource random) {
        if (isRandomlyTicking(state) && level.getBlockEntity(position) instanceof FirecrackerBlockEntity blockEntity) {
            blockEntity.accelerateDeadline(level, randomTickReduction);
        }
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!(level instanceof ServerLevel server) || !state.getValue(LIT)) {
            return null;
        }

        return createTickerHelper(type, ModBlockEntityTypes.FIRECRACKER.get(),
                (world, position, blockState, blockEntity) -> blockEntity.advance(server));
    }
}
