package io.github.ctnstudio.ringingoodfortune.registry;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.BigFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.FestivalFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.TwoStageFirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.geo.GeoPropBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RingInGoodFortune.MOD_ID);

    public static final DeferredBlock<FirecrackerBlock> FIRECRACKER = BLOCKS.register("firecracker", () ->
            new FirecrackerBlock(BlockBehaviour.Properties.of().strength(0.2F).sound(SoundType.BAMBOO).noOcclusion()));
    public static final DeferredBlock<FirecrackerBlock> WATER_FIRECRACKER = BLOCKS.register("water_firecracker", () ->
            new FirecrackerBlock(BlockBehaviour.Properties.of().strength(0.2F).sound(SoundType.BAMBOO).noOcclusion()));
    public static final DeferredBlock<FirecrackerBlock> MATCH_CRACKER = BLOCKS.register("match_cracker", () ->
            new FirecrackerBlock(BlockBehaviour.Properties.of().strength(0.2F).sound(SoundType.BAMBOO).noOcclusion()));
    public static final DeferredBlock<TwoStageFirecrackerBlock> TWO_STAGE_FIRECRACKER = BLOCKS.register("two_stage_firecracker", () ->
            new TwoStageFirecrackerBlock(BlockBehaviour.Properties.of().strength(0.25F).sound(SoundType.BAMBOO).noOcclusion()));
    public static final DeferredBlock<FestivalFireworkBlock> FESTIVAL_FIREWORK = BLOCKS.register("festival_firework", () ->
            new FestivalFireworkBlock(BlockBehaviour.Properties.of().strength(0.3F).sound(SoundType.BAMBOO).noOcclusion()));
    public static final DeferredBlock<BigFireworkBlock> BIG_FIREWORK = BLOCKS.register("big_firework", () ->
            new BigFireworkBlock(BlockBehaviour.Properties.of().strength(0.5F).sound(SoundType.BAMBOO).noOcclusion()));
    public static final DeferredBlock<GeoPropBlock> LIGHTER = BLOCKS.register("lighter", () ->
            new GeoPropBlock(BlockBehaviour.Properties.of().strength(0.5F).sound(SoundType.METAL).noOcclusion(),
                    Block.box(6.0, 0.0, 6.0, 10.0, 6.0, 10.0)));
    public static final DeferredBlock<SimpleFireworkBlock> FIRECRACKER_STRING = BLOCKS.register("firecracker_string", () ->
            new SimpleFireworkBlock(BlockBehaviour.Properties.of().strength(0.25F).sound(SoundType.BAMBOO).noOcclusion(),
                    SimpleFireworkBlock.Kind.FIRECRACKER_STRING));
    public static final DeferredBlock<SimpleFireworkBlock> EXPLOSIVE_BAMBOO = BLOCKS.register("explosive_bamboo", () ->
            new SimpleFireworkBlock(BlockBehaviour.Properties.of().strength(0.3F).sound(SoundType.BAMBOO).noOcclusion(),
                    SimpleFireworkBlock.Kind.EXPLOSIVE_BAMBOO));
    public static final DeferredBlock<FuseWireBlock> FUSE = BLOCKS.register("fuse", () ->
            new FuseWireBlock(BlockBehaviour.Properties.of().noCollission().instabreak().sound(SoundType.WOOL).noOcclusion(),
                    FuseWireBlock.Tier.STANDARD));
    public static final DeferredBlock<FuseWireBlock> FAST_FUSE = BLOCKS.register("fast_fuse", () ->
            new FuseWireBlock(BlockBehaviour.Properties.of().noCollission().instabreak().sound(SoundType.WOOL).noOcclusion(),
                    FuseWireBlock.Tier.FAST));
    public static final DeferredBlock<FuseWireBlock> STRONG_FUSE = BLOCKS.register("strong_fuse", () ->
            new FuseWireBlock(BlockBehaviour.Properties.of().noCollission().instabreak().sound(SoundType.WOOL).noOcclusion(),
                    FuseWireBlock.Tier.STRONG));

    private ModBlocks() {}

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
