package io.github.ctnstudio.ringingoodfortune.common.block.firework;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.ctnstudio.ringingoodfortune.common.block.geo.GeoPropBlock;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.SimpleFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload.Style;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerScheduler;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SimpleFireworkBlock extends GeoPropBlock {
    public static final MapCodec<SimpleFireworkBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            propertiesCodec(),
            Kind.CODEC.fieldOf("kind").forGetter(SimpleFireworkBlock::kind)
    ).apply(instance, SimpleFireworkBlock::new));

    private static final int STRING_POP_COUNT = 7;
    private static final int STRING_POP_INTERVAL_TICKS = 3;

    private final Kind kind;

    public SimpleFireworkBlock(BlockBehaviour.Properties properties, Kind kind) {
        super(properties, kind.shape());
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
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
            if (!server.removeBlock(pos, false)) {
                return ItemInteractionResult.FAIL;
            }
            FuseIgnitionUtil.consumeIgniter(player, hand, stack);
            if (kind == Kind.FIRECRACKER_STRING) {
                spawnBurningString(server, Vec3.atBottomCenterOf(pos), player.getUUID());
            } else {
                trigger(kind, server, Vec3.atCenterOf(pos), player.getUUID());
            }
        }

        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    public static void spawnBurningString(ServerLevel server, Vec3 bottomCenter, UUID owner) {
        SimpleFireworkEntity entity = new SimpleFireworkEntity(ModEntityTypes.FIRECRACKER_STRING.get(), server);
        entity.setPos(bottomCenter.x, bottomCenter.y, bottomCenter.z);
        entity.setOldPosAndRot();
        if (server.addFreshEntity(entity)) {
            entity.ignite(server, owner);
        } else {
            triggerFirecrackerString(server, bottomCenter.add(0.0, 0.5, 0.0), owner);
        }
    }

    public static void trigger(Kind kind, ServerLevel server, Vec3 origin, UUID owner) {
        switch (kind) {
            case FIRECRACKER_STRING -> triggerFirecrackerString(server, origin, owner);
            case EXPLOSIVE_BAMBOO -> triggerExplosiveBamboo(server, origin, owner);
        }
    }

    private static void triggerFirecrackerString(ServerLevel server, Vec3 origin, UUID owner) {
        for (int index = 0; index < STRING_POP_COUNT; index++) {
            int delay = index * STRING_POP_INTERVAL_TICKS;
            int popIndex = index;
            boolean finale = index == STRING_POP_COUNT - 1;
            scheduleDelayed(server, delay, () -> {
                double jitterX = (server.random.nextDouble() - 0.5) * (finale ? 0.2 : 0.42);
                double jitterY = -0.35 + (popIndex / (double) (STRING_POP_COUNT - 1)) * 0.80;
                double jitterZ = (server.random.nextDouble() - 0.5) * (finale ? 0.2 : 0.42);
                Vec3 popPos = origin.add(jitterX, jitterY, jitterZ);
                FirecrackerExplosion.burst(server, popPos, null, owner,
                        finale ? Style.STRING_FINALE : Style.STRING_POP);
            });
        }
    }

    private static void triggerExplosiveBamboo(ServerLevel server, Vec3 center, UUID owner) {
        FirecrackerExplosion.burstLight(server, center, null, owner, Style.BAMBOO);
        server.playSound(null, center.x, center.y, center.z, SoundEvents.BAMBOO_BREAK,
                SoundSource.BLOCKS, 1.4F, 1.45F + server.random.nextFloat() * 0.2F);
        server.playSound(null, center.x, center.y, center.z, SoundEvents.FIREWORK_ROCKET_BLAST,
                SoundSource.BLOCKS, 1.1F, 1.65F + server.random.nextFloat() * 0.2F);
    }

    private static void scheduleDelayed(ServerLevel server, int delayTicks, Runnable action) {
        if (delayTicks <= 0) {
            action.run();
            return;
        }
        FirecrackerScheduler.queue(server, () -> scheduleDelayed(server, delayTicks - 1, action));
    }

    public enum Kind implements StringRepresentable {
        FIRECRACKER_STRING("firecracker_string", Block.box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0)),
        EXPLOSIVE_BAMBOO("explosive_bamboo", Block.box(4.65, 0.0, 4.65, 11.35, 12.0, 11.35));

        public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);

        private final String serializedName;
        private final VoxelShape shape;

        Kind(String serializedName, VoxelShape shape) {
            this.serializedName = serializedName;
            this.shape = shape;
        }

        public VoxelShape shape() {
            return shape;
        }

        @Override
        public String getSerializedName() {
            return serializedName;
        }
    }
}
