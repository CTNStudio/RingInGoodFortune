package top.ctnstudio.ringingoodfortune.data.server.loot;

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
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.registry.RGFBlocks;
import top.ctnstudio.ringingoodfortune.registry.RGFDataComponents;
import top.ctnstudio.ringingoodfortune.registry.RGFItems;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;

import java.util.Set;

public final class ModBlockLoot extends BlockLootSubProvider {
	public ModBlockLoot(HolderLookup.Provider registries) {
		super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
	}

	@Override
	protected void generate() {
		dropFirecracker(RGFBlocks.FIRECRACKER_NORMAL.get(), RGFItems.FIRECRACKER_NORMAL.get());
		dropFirecracker(RGFBlocks.FIRECRACKER_MATCH.get(), RGFItems.FIRECRACKER_MATCH.get());
		dropSelf(RGFBlocks.FIREWORK_RACK.get());
		dropSelf(RGFBlocks.FIREWORK_WORKBENCH.get());
		dropFirework(RGFBlocks.FIREWORK_TUBE_NORMAL.get());
		dropFirework(RGFBlocks.FIRECRACKER_TWO_STAGE.get());
		dropFirework(RGFBlocks.FIREWORK_TUBE_LARGE.get());
		dropSelf(RGFBlocks.FIRECRACKER_CHAIN.get());
		dropSelf(RGFBlocks.FUSE.get());
		dropSelf(RGFBlocks.FAST_FUSE.get());
		dropSelf(RGFBlocks.STRONG_FUSE.get());
		dropCoatable(RGFBlocks.FIRECRACKER_BIG_RED.get());
		dropSelf(RGFBlocks.RED_LANTERN.get());
		dropSelf(RGFBlocks.INCENSE_BURNER.get());
		dropSelf(RGFBlocks.INCENSE.get());
		dropSelf(RGFBlocks.PAPER_CUT.get());
		dropSelf(RGFBlocks.VERTICAL_COUPLET.get());
		dropSelf(RGFBlocks.COUPLET_BANNER.get());
		dropSelf(RGFBlocks.FU.get());
		dropSelf(RGFBlocks.DIAMOND_PAINTING.get());
		add(RGFBlocks.QIN_QIONG_PRINT.get(), this::createDoorTable);
		add(RGFBlocks.YUCHI_GONG_PRINT.get(), this::createDoorTable);
		dropSelf(RGFBlocks.ZHONG_KUI_PRINT.get());
		dropSelf(RGFBlocks.CAISHEN_PRINT.get());
		dropSelf(RGFBlocks.WHOLE_FISH.get());
		dropSelf(RGFBlocks.POON_CHOI.get());
		dropSelf(RGFBlocks.RICE_CAKE.get());
		dropSelf(RGFBlocks.KITCHEN_GOD_ALTAR.get());
		dropSelf(RGFBlocks.CAISHEN_STATUE.get());
		dropSelf(RGFBlocks.GUZHENG_STAND.get());
		dropSelf(RGFBlocks.FESTIVAL_LANTERN.get());
		dropSelf(RGFBlocks.MEDIUM_RED_LANTERN.get());
		dropSelf(RGFBlocks.LARGE_RED_LANTERN.get());
		dropSelf(RGFBlocks.MEDIUM_FESTIVAL_LANTERN.get());
		dropSelf(RGFBlocks.LARGE_FESTIVAL_LANTERN.get());
	}

	private void dropFirecracker(Block block, Item item) {
		add(block, createSingleItemTable(item)
				.apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
						.include(RGFDataComponents.FUSE.get())
						.include(RGFDataComponents.HONEYCOMB_WATERPROOF.get())));
	}

	private void dropFirework(Block block) {
		add(block, createSingleItemTable(block)
				.apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
						.include(DataComponents.FIREWORKS))
				.apply(copyCoating(block)));
	}

	private void dropCoatable(Block block) {
		add(block, createSingleItemTable(block).apply(copyCoating(block)));
	}

	private static LootItemFunction.Builder copyCoating(Block block) {
		return SetComponentsFunction.setComponent(RGFDataComponents.HONEYCOMB_WATERPROOF.get(), true)
				.when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
						.setProperties(StatePropertiesPredicate.Builder.properties()
								.hasProperty(FirecrackerWaterproof.COATED, true)));
	}

	@Override
	protected @NotNull Iterable<Block> getKnownBlocks() {
		return BuiltInRegistries.BLOCK.stream()
				.filter(block -> BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(RingInGoodFortune.MOD_ID))
				.toList();
	}
}
