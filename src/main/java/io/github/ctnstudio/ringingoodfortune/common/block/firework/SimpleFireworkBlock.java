package io.github.ctnstudio.ringingoodfortune.common.block.firework;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.ctnstudio.ringingoodfortune.common.block.geo.GeoPropBlock;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FestivalFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerScheduler;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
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

    private static final int STRING_POP_COUNT = 3;
    private static final int STRING_POP_INTERVAL_TICKS = 5;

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
            switch (kind) {
                case FIREWORK -> triggerSimpleFirework(server, state, pos, player, hand, stack);
                case FIRECRACKER_STRING -> triggerFirecrackerString(server, pos, player, hand, stack);
                case EXPLOSIVE_BAMBOO -> triggerExplosiveBamboo(server, pos, player, hand, stack);
            }
        }

        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void triggerSimpleFirework(ServerLevel server, BlockState state, BlockPos pos,
            Player player, InteractionHand hand, ItemStack stack) {
        FestivalFireworkEntity firework = new FestivalFireworkEntity(ModEntityTypes.FESTIVAL_FIREWORK.get(), server);
        firework.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        firework.ignite(player.getUUID());
        if (firework.replaceBlockAndClaimBasin(server, pos, state)) {
            FuseIgnitionUtil.consumeIgniter(player, hand, stack);
            server.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 0.9F, 1.25F);
        }
    }

    private static void triggerFirecrackerString(ServerLevel server, BlockPos pos,
            Player player, InteractionHand hand, ItemStack stack) {
        if (!server.removeBlock(pos, false)) {
            return;
        }

        FuseIgnitionUtil.consumeIgniter(player, hand, stack);
        Vec3 origin = Vec3.atCenterOf(pos);
        UUID owner = player.getUUID();
        for (int index = 0; index < STRING_POP_COUNT; index++) {
            int delay = index * STRING_POP_INTERVAL_TICKS;
            int popIndex = index;
            scheduleDelayed(server, delay, () -> {
                double jitterX = (server.random.nextDouble() - 0.5) * 0.35;
                double jitterY = popIndex * 0.08;
                double jitterZ = (server.random.nextDouble() - 0.5) * 0.35;
                Vec3 popPos = origin.add(jitterX, jitterY, jitterZ);
                FirecrackerExplosion.burst(server, popPos, null, owner);
                server.playSound(null, popPos.x, popPos.y, popPos.z, SoundEvents.FIREWORK_ROCKET_BLAST,
                        SoundSource.BLOCKS, 1.4F, 1.25F + server.random.nextFloat() * 0.3F);
            });
        }
    }

    private static void triggerExplosiveBamboo(ServerLevel server, BlockPos pos,
            Player player, InteractionHand hand, ItemStack stack) {
        if (!server.removeBlock(pos, false)) {
            return;
        }

        FuseIgnitionUtil.consumeIgniter(player, hand, stack);
        Vec3 center = Vec3.atCenterOf(pos);
        server.playSound(null, center.x, center.y, center.z, SoundEvents.BAMBOO_BREAK,
                SoundSource.BLOCKS, 1.4F, 1.45F + server.random.nextFloat() * 0.2F);
        server.playSound(null, center.x, center.y, center.z, SoundEvents.FIREWORK_ROCKET_BLAST,
                SoundSource.BLOCKS, 1.1F, 1.65F + server.random.nextFloat() * 0.2F);
        server.sendParticles(ParticleTypes.FLAME, center.x, center.y + 0.15, center.z, 10, 0.2, 0.2, 0.2, 0.06);
        server.sendParticles(ParticleTypes.LAVA, center.x, center.y + 0.15, center.z, 6, 0.18, 0.15, 0.18, 0.04);
        server.sendParticles(ParticleTypes.SMOKE, center.x, center.y + 0.2, center.z, 8, 0.2, 0.2, 0.2, 0.03);
    }

    private static void scheduleDelayed(ServerLevel server, int delayTicks, Runnable action) {
        if (delayTicks <= 0) {
            action.run();
            return;
        }
        FirecrackerScheduler.queue(server, () -> scheduleDelayed(server, delayTicks - 1, action));
    }

    public enum Kind implements StringRepresentable {
        FIREWORK("firework", Block.box(5.0, 0.0, 5.0, 11.0, 11.0, 11.0)),
        FIRECRACKER_STRING("firecracker_string", Block.box(4.0, 0.0, 4.0, 12.0, 14.0, 12.0)),
        EXPLOSIVE_BAMBOO("explosive_bamboo", Block.box(5.5, 0.0, 5.5, 10.5, 12.0, 10.5));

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
