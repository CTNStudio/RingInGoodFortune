package io.github.ctnstudio.ringingoodfortune.firecracker;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;

public final class FirecrackerContent {
    private static final String MOD_ID = RingInGoodFortune.MOD_ID;
    private static final String NAME = "firecracker";
    public static final TagKey<EntityType<?>> FRIGHTENED_BY_FIRECRACKERS = TagKey.create(
            Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(MOD_ID, "frightened_by_firecrackers"));
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FuseState>> FUSE =
            COMPONENTS.registerComponentType("fuse", builder -> builder.persistent(FuseState.CODEC));
    public static final DeferredBlock<FirecrackerBlock> BLOCK = BLOCKS.register(NAME, () ->
            new FirecrackerBlock(BlockBehaviour.Properties.of().strength(0.2F).sound(SoundType.BAMBOO).noOcclusion()));
    public static final DeferredItem<FirecrackerItem> ITEM = ITEMS.register(NAME, () ->
            new FirecrackerItem(BLOCK.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FirecrackerBlockEntity>> BLOCK_ENTITY =
            BLOCK_ENTITIES.register(NAME, () -> BlockEntityType.Builder.of(FirecrackerBlockEntity::new, BLOCK.get()).build(null));
    public static final DeferredHolder<EntityType<?>, EntityType<ThrownFirecracker>> PROJECTILE = ENTITIES.register(NAME, () ->
            EntityType.Builder.<ThrownFirecracker>of(ThrownFirecracker::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(3).build(MOD_ID + ":" + NAME));

    private FirecrackerContent() {}

    public static void register(IEventBus bus) {
        COMPONENTS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        ENTITIES.register(bus);
        bus.addListener(FirecrackerContent::addToCreativeTab);
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ITEM.get());
        }
    }
}
