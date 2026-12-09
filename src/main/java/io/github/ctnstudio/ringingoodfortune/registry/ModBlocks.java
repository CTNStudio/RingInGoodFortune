package io.github.ctnstudio.ringingoodfortune.registry;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.BigFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.FestivalFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.TwoStageFirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.geo.GeoPropBlock;
import java.util.List;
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

    public static final DeferredBlock<Block> BIG_RED_CRACKER = planned("big_red_cracker");
    public static final DeferredBlock<Block> RED_LANTERN = planned("red_lantern");
    public static final DeferredBlock<Block> PAPER_CUT = planned("paper_cut");
    public static final DeferredBlock<Block> COUPLET_UPPER = planned("couplet_upper");
    public static final DeferredBlock<Block> COUPLET_LOWER = planned("couplet_lower");
    public static final DeferredBlock<Block> COUPLET_BANNER = planned("couplet_banner");
    public static final DeferredBlock<Block> FU = planned("fu");
    public static final DeferredBlock<Block> INVERTED_FU = planned("inverted_fu");
    public static final DeferredBlock<Block> QIN_QIONG_PRINT = planned("qin_qiong_print");
    public static final DeferredBlock<Block> YUCHI_GONG_PRINT = planned("yuchi_gong_print");
    public static final DeferredBlock<Block> ZHONG_KUI_PRINT = planned("zhong_kui_print");
    public static final DeferredBlock<Block> CAISHEN_PRINT = planned("caishen_print");
    public static final DeferredBlock<Block> WHOLE_FISH = planned("whole_fish");
    public static final DeferredBlock<Block> POON_CHOI = planned("poon_choi");
    public static final DeferredBlock<Block> RICE_CAKE = planned("rice_cake");
    public static final DeferredBlock<Block> KITCHEN_GOD_ALTAR = planned("kitchen_god_altar");
    public static final DeferredBlock<Block> CAISHEN_STATUE = planned("caishen_statue");
    public static final DeferredBlock<Block> GUZHENG_STAND = planned("guzheng_stand");
    public static final DeferredBlock<Block> FESTIVAL_LANTERN = planned("festival_lantern");

    public static final List<DeferredBlock<Block>> PLANNED_BLOCKS = List.of(
            BIG_RED_CRACKER, RED_LANTERN, PAPER_CUT, COUPLET_UPPER, COUPLET_LOWER, COUPLET_BANNER, FU, INVERTED_FU,
            QIN_QIONG_PRINT, YUCHI_GONG_PRINT, ZHONG_KUI_PRINT, CAISHEN_PRINT, WHOLE_FISH, POON_CHOI, RICE_CAKE,
            KITCHEN_GOD_ALTAR, CAISHEN_STATUE, GUZHENG_STAND, FESTIVAL_LANTERN);

    private ModBlocks() {}

    private static DeferredBlock<Block> planned(String name) {
        return BLOCKS.register(name,
                () -> new Block(BlockBehaviour.Properties.of().strength(0.3F).noOcclusion()));
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
