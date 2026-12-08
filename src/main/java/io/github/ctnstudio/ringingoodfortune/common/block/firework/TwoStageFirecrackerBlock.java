package io.github.ctnstudio.ringingoodfortune.common.block.firework;

import com.mojang.serialization.MapCodec;
import io.github.ctnstudio.ringingoodfortune.common.blockentity.geo.GeoPropBlockEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.TwoStageFirecrackerEntity;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import org.jetbrains.annotations.Nullable;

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
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GeoPropBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!FuseIgnitionUtil.isIgniter(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (level instanceof ServerLevel server) {
            TwoStageFirecrackerEntity firecracker = new TwoStageFirecrackerEntity(
                    ModEntityTypes.TWO_STAGE_FIRECRACKER.get(), server);
            firecracker.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            firecracker.setWaterproof(state.getValue(FirecrackerWaterproof.COATED));
            if (server.getBlockEntity(pos) instanceof GeoPropBlockEntity propBlock) {
                firecracker.setFireworks(propBlock.getFireworks());
            }
            firecracker.ignite(player.getUUID());
            if (firecracker.replaceBlockAndClaimBasin(server, pos, state)) {
                FuseIgnitionUtil.consumeIgniter(player, hand, stack);
                server.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 0.9F, 1.2F);
            }
        }

        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }
}
