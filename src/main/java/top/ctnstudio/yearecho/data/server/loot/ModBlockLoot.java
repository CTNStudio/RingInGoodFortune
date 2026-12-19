package top.ctnstudio.yearecho.data.server.loot;

import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.LootPool;
import top.ctnstudio.yearecho.common.block.firecracker.BigRedCrackerBlock;
import top.ctnstudio.yearecho.common.block.festival.FeastBlock;
import top.ctnstudio.yearecho.common.block.festival.GuzhengStandBlock;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.registry.YearEchoBlocks;
import top.ctnstudio.yearecho.registry.YearEchoDataComponents;
import top.ctnstudio.yearecho.registry.YearEchoItems;
import top.ctnstudio.yearecho.util.firecracker.FirecrackerWaterproof;

import java.util.Set;

public final class ModBlockLoot extends BlockLootSubProvider {
	public ModBlockLoot(HolderLookup.Provider registries) {
		super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
	}

	@Override
	protected void generate() {
		dropFirecracker(YearEchoBlocks.FIRECRACKER_NORMAL.get(), YearEchoItems.FIRECRACKER_NORMAL.get());
		dropFirecracker(YearEchoBlocks.FIRECRACKER_MATCH.get(), YearEchoItems.FIRECRACKER_MATCH.get());
		dropSelf(YearEchoBlocks.FIREWORK_RACK.get());
		dropSelf(YearEchoBlocks.TRASH_BIN.get());
		add(YearEchoBlocks.DUSTPAN.get(), noDrop());
		dropSelf(YearEchoBlocks.FIREWORK_WORKBENCH.get());
		dropFirework(YearEchoBlocks.FIREWORK_TUBE_NORMAL.get());
		dropFirework(YearEchoBlocks.FIRECRACKER_TWO_STAGE.get());
		dropFirework(YearEchoBlocks.FIREWORK_TUBE_LARGE.get());
		dropSelf(YearEchoBlocks.FIRECRACKER_CHAIN.get());
		dropSelf(YearEchoBlocks.GREEN_FUSE.get());
		dropSelf(YearEchoBlocks.YELLOW_FUSE.get());
		dropSelf(YearEchoBlocks.RED_FUSE.get());
		dropSelf(YearEchoBlocks.WHITE_FUSE.get());
		dropCoatable(YearEchoBlocks.FIRECRACKER_BIG_RED.get());
		dropSelf(YearEchoBlocks.RED_LANTERN.get());
		dropSelf(YearEchoBlocks.INCENSE_BURNER.get());
		dropSelf(YearEchoBlocks.INCENSE.get());
		dropSelf(YearEchoBlocks.PAPER_CUT.get());
		dropSelf(YearEchoBlocks.VERTICAL_COUPLET.get());
		dropSelf(YearEchoBlocks.COUPLET_BANNER.get());
		dropSelf(YearEchoBlocks.FU.get());
		dropSelf(YearEchoBlocks.DIAMOND_PAINTING.get());
		add(YearEchoBlocks.QIN_QIONG_PRINT.get(), this::createDoorTable);
		add(YearEchoBlocks.YUCHI_GONG_PRINT.get(), this::createDoorTable);
		add(YearEchoBlocks.ZHONG_KUI_PRINT.get(), this::createDoorTable);
		add(YearEchoBlocks.CAISHEN_PRINT.get(), this::createDoorTable);
		add(YearEchoBlocks.WHOLE_FISH.get(), this::intactDish);
		add(YearEchoBlocks.POON_CHOI.get(), this::intactDish);
		add(YearEchoBlocks.RICE_CAKE.get(), this::intactDish);
		dropSelf(YearEchoBlocks.KITCHEN_GOD_ALTAR.get());
		dropSelf(YearEchoBlocks.CAISHEN_STATUE.get());
		Block stand = YearEchoBlocks.GUZHENG_STAND.get();
		add(stand, createSingleItemTable(stand).withPool(LootPool.lootPool().add(LootItem.lootTableItem(YearEchoItems.GUZHENG.get()))
				.when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(stand)
						.setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(GuzhengStandBlock.HAS_GUZHENG, true)))));
		dropSelf(YearEchoBlocks.FESTIVAL_LANTERN.get());
		dropSelf(YearEchoBlocks.MEDIUM_RED_LANTERN.get());
		dropSelf(YearEchoBlocks.LARGE_RED_LANTERN.get());
		dropSelf(YearEchoBlocks.MEDIUM_FESTIVAL_LANTERN.get());
		dropSelf(YearEchoBlocks.LARGE_FESTIVAL_LANTERN.get());
	}

	private LootTable.Builder intactDish(Block block) {
		return LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(block))
				.when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
						.setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(FeastBlock.SERVINGS, 4))));
	}

	private void dropFirecracker(Block block, Item item) {
		add(block, createSingleItemTable(item)
				.apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
						.include(YearEchoDataComponents.FUSE.get())
						.include(YearEchoDataComponents.HONEYCOMB_WATERPROOF.get())));
	}

	private void dropFirework(Block block) {
		add(block, createSingleItemTable(block)
				.apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
						.include(DataComponents.FIREWORKS))
				.apply(copyCoating(block)));
	}

	private void dropCoatable(Block block) {
		add(block, LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(block))
				.when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
						.setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(BigRedCrackerBlock.LIT, false))))
				.apply(copyCoating(block)));
	}

	private static LootItemFunction.Builder copyCoating(Block block) {
		return SetComponentsFunction.setComponent(YearEchoDataComponents.HONEYCOMB_WATERPROOF.get(), true)
				.when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
						.setProperties(StatePropertiesPredicate.Builder.properties()
								.hasProperty(FirecrackerWaterproof.COATED, true)));
	}

	@Override
	protected @NotNull Iterable<Block> getKnownBlocks() {
		return BuiltInRegistries.BLOCK.stream()
				.filter(block -> BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(YearEcho.MOD_ID))
				.toList();
	}
}
