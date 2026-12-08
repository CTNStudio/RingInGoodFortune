package io.github.ctnstudio.ringingoodfortune.registry;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerPropItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.IronBasinItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.LighterItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.SnapCrackerItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RingInGoodFortune.MOD_ID);

    public static final DeferredItem<FirecrackerItem> FIRECRACKER = registerFirecrackerBlockItem(ModBlocks.FIRECRACKER);
    public static final DeferredItem<FirecrackerItem> WATER_FIRECRACKER = registerFirecrackerBlockItem(ModBlocks.WATER_FIRECRACKER);
    public static final DeferredItem<FirecrackerItem> MATCH_CRACKER = registerFirecrackerBlockItem(ModBlocks.MATCH_CRACKER);
    public static final DeferredItem<BlockItem> TWO_STAGE_FIRECRACKER = registerFirecrackerPropItem(ModBlocks.TWO_STAGE_FIRECRACKER);
    public static final DeferredItem<SnapCrackerItem> SNAP_CRACKER =
            ITEMS.register("snap_cracker", () -> new SnapCrackerItem(new Item.Properties()));
    public static final DeferredItem<SparklerItem> SPARKLER =
            ITEMS.register("sparkler", () -> new SparklerItem(new Item.Properties()));
    public static final DeferredItem<BlockItem> FESTIVAL_FIREWORK = registerFirecrackerPropItem(ModBlocks.FESTIVAL_FIREWORK);
    public static final DeferredItem<BlockItem> BIG_FIREWORK = registerFirecrackerPropItem(ModBlocks.BIG_FIREWORK);
    public static final DeferredItem<IronBasinItem> IRON_BASIN = ITEMS.register(
            "iron_basin", () -> new IronBasinItem(new Item.Properties()));
    public static final DeferredItem<LighterItem> LIGHTER = ITEMS.register(
            ModBlocks.LIGHTER.getId().getPath(),
            () -> new LighterItem(ModBlocks.LIGHTER.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> FIRECRACKER_STRING = registerFirecrackerPropItem(ModBlocks.FIRECRACKER_STRING);
    public static final DeferredItem<BlockItem> EXPLOSIVE_BAMBOO = registerFirecrackerPropItem(ModBlocks.EXPLOSIVE_BAMBOO);
    public static final DeferredItem<BlockItem> FUSE = registerPlainBlockItem(ModBlocks.FUSE);
    public static final DeferredItem<BlockItem> FAST_FUSE = registerPlainBlockItem(ModBlocks.FAST_FUSE);
    public static final DeferredItem<BlockItem> STRONG_FUSE = registerPlainBlockItem(ModBlocks.STRONG_FUSE);

    private ModItems() {}

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

    private static DeferredItem<FirecrackerItem> registerFirecrackerBlockItem(DeferredBlock<FirecrackerBlock> block) {
        return ITEMS.register(block.getId().getPath(), () -> new FirecrackerItem(block.get(), new Item.Properties()));
    }

    private static DeferredItem<BlockItem> registerFirecrackerPropItem(DeferredBlock<? extends Block> block) {
        return ITEMS.register(block.getId().getPath(), () -> new FirecrackerPropItem(block.get(), new Item.Properties()));
    }

    private static DeferredItem<BlockItem> registerPlainBlockItem(DeferredBlock<? extends Block> block) {
        return ITEMS.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
    }
}
