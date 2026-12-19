package top.ctnstudio.yearecho.data.server.loot;

import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.LootPool;
import top.ctnstudio.yearecho.common.block.firecracker.BigRedCrackerBlock;
import top.ctnstudio.yearecho.common.block.festival.FeastBlock;
import top.ctnstudio.yearecho.common.block.festival.GuzhengStandBlock;
import net.minecraft.advancements.criterion.StatePropertiesPredicate;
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
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.registry.ModBlocks;
import top.ctnstudio.yearecho.registry.ModDataComponents;
import top.ctnstudio.yearecho.registry.ModItems;
import top.ctnstudio.yearecho.util.firecracker.FirecrackerWaterproof;

import java.util.Set;

public final class ModBlockLoot extends BlockLootSubProvider {
	public ModBlockLoot(HolderLookup.Provider registries) {
		super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
	}

	@Override
	protected void generate() {
		dropFirecracker(ModBlocks.FIRECRACKER_NORMAL.get(), ModItems.FIRECRACKER_NORMAL.get());
		dropFirecracker(ModBlocks.FIRECRACKER_MATCH.get(), ModItems.FIRECRACKER_MATCH.get());
		dropSelf(ModBlocks.TRASH_BIN.get());
		add(ModBlocks.DUSTPAN.get(), LootTable.lootTable());
		dropSelf(ModBlocks.FIREWORK_RACK.get());
		dropSelf(ModBlocks.FIREWORK_WORKBENCH.get());
		dropFirework(ModBlocks.FIREWORK_TUBE_NORMAL.get());
		dropFirework(ModBlocks.FIRECRACKER_TWO_STAGE.get());
		dropFirework(ModBlocks.FIREWORK_TUBE_LARGE.get());
		dropSelf(ModBlocks.FIRECRACKER_CHAIN.get());
		dropSelf(ModBlocks.GREEN_FUSE.get());
		dropSelf(ModBlocks.YELLOW_FUSE.get());
		dropSelf(ModBlocks.RED_FUSE.get());
		dropSelf(ModBlocks.WHITE_FUSE.get());
		dropCoatable(ModBlocks.FIRECRACKER_BIG_RED.get());
		dropSelf(ModBlocks.RED_LANTERN.get());
		dropSelf(ModBlocks.INCENSE_BURNER.get());
		dropSelf(ModBlocks.INCENSE.get());
		dropSelf(ModBlocks.PAPER_CUT.get());
		dropSelf(ModBlocks.VERTICAL_COUPLET.get());
		dropSelf(ModBlocks.COUPLET_BANNER.get());
		dropSelf(ModBlocks.FU.get());
		dropSelf(ModBlocks.DIAMOND_PAINTING.get());
		add(ModBlocks.QIN_QIONG_PRINT.get(), this::createDoorTable);
		add(ModBlocks.YUCHI_GONG_PRINT.get(), this::createDoorTable);
		add(ModBlocks.ZHONG_KUI_PRINT.get(), this::createDoorTable);
		add(ModBlocks.CAISHEN_PRINT.get(), this::createDoorTable);
		add(ModBlocks.WHOLE_FISH.get(), this::intactDish);
		add(ModBlocks.POON_CHOI.get(), this::intactDish);
		add(ModBlocks.RICE_CAKE.get(), this::intactDish);
		dropSelf(ModBlocks.KITCHEN_GOD_ALTAR.get());
		dropSelf(ModBlocks.CAISHEN_STATUE.get());
		Block stand = ModBlocks.GUZHENG_STAND.get();
		add(stand, createSingleItemTable(stand).withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.GUZHENG.get()))
				.when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(stand)
						.setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(GuzhengStandBlock.HAS_GUZHENG, true)))));
		dropSelf(ModBlocks.FESTIVAL_LANTERN.get());
		dropSelf(ModBlocks.MEDIUM_RED_LANTERN.get());
		dropSelf(ModBlocks.LARGE_RED_LANTERN.get());
		dropSelf(ModBlocks.MEDIUM_FESTIVAL_LANTERN.get());
		dropSelf(ModBlocks.LARGE_FESTIVAL_LANTERN.get());
	}

	private LootTable.Builder intactDish(Block block) {
		return LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(block))
				.when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
						.setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(FeastBlock.SERVINGS, 4))));
	}

	private void dropFirecracker(Block block, Item item) {
		add(block, createSingleItemTable(item)
				.apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
						.include(ModDataComponents.FUSE.get())
						.include(ModDataComponents.HONEYCOMB_WATERPROOF.get())));
	}

	private void dropFirework(Block block) {
		add(block, createSingleItemTable(block)
				.apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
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
		return SetComponentsFunction.setComponent(ModDataComponents.HONEYCOMB_WATERPROOF.get(), true)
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
