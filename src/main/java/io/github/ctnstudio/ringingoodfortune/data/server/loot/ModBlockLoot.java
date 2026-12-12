package io.github.ctnstudio.ringingoodfortune.data.server.loot;

import net.minecraft.advancements.criterion.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import org.jetbrains.annotations.NotNull;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;

import java.util.Set;

public final class ModBlockLoot extends BlockLootSubProvider {
	public ModBlockLoot(HolderLookup.Provider registries) {
		super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
	}

	@Override
	protected void generate() {
		dropFirecracker(ModBlocks.FIRECRACKER.get(), ModItems.FIRECRACKER.get());
		dropFirecracker(ModBlocks.WATER_FIRECRACKER.get(), ModItems.WATER_FIRECRACKER.get());
		dropFirecracker(ModBlocks.MATCH_CRACKER.get(), ModItems.MATCH_CRACKER.get());
		dropFirework(ModBlocks.FESTIVAL_FIREWORK.get());
		dropFirework(ModBlocks.TWO_STAGE_FIRECRACKER.get());
		dropFirework(ModBlocks.BIG_FIREWORK.get());
		dropSelf(ModBlocks.LIGHTER.get());
		dropSelf(ModBlocks.FIRECRACKER_STRING.get());
		dropSelf(ModBlocks.EXPLOSIVE_BAMBOO.get());
		dropSelf(ModBlocks.FUSE.get());
		dropSelf(ModBlocks.FAST_FUSE.get());
		dropSelf(ModBlocks.STRONG_FUSE.get());
		dropSelf(ModBlocks.BIG_RED_CRACKER.get());
		dropSelf(ModBlocks.RED_LANTERN.get());
		dropSelf(ModBlocks.PAPER_CUT.get());
		dropSelf(ModBlocks.COUPLET_UPPER.get());
		dropSelf(ModBlocks.COUPLET_LOWER.get());
		dropSelf(ModBlocks.COUPLET_BANNER.get());
		dropSelf(ModBlocks.FU.get());
		dropSelf(ModBlocks.INVERTED_FU.get());
		dropSelf(ModBlocks.QIN_QIONG_PRINT.get());
		dropSelf(ModBlocks.YUCHI_GONG_PRINT.get());
		dropSelf(ModBlocks.ZHONG_KUI_PRINT.get());
		dropSelf(ModBlocks.CAISHEN_PRINT.get());
		dropSelf(ModBlocks.WHOLE_FISH.get());
		dropSelf(ModBlocks.POON_CHOI.get());
		dropSelf(ModBlocks.RICE_CAKE.get());
		dropSelf(ModBlocks.KITCHEN_GOD_ALTAR.get());
		dropSelf(ModBlocks.CAISHEN_STATUE.get());
		dropSelf(ModBlocks.GUZHENG_STAND.get());
		dropSelf(ModBlocks.FESTIVAL_LANTERN.get());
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
				.apply(SetComponentsFunction.setComponent(ModDataComponents.HONEYCOMB_WATERPROOF.get(), true)
						.when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
								.setProperties(StatePropertiesPredicate.Builder.properties()
										.hasProperty(FirecrackerWaterproof.COATED, true)))));
	}

	@Override
	protected @NotNull Iterable<Block> getKnownBlocks() {
		return BuiltInRegistries.BLOCK.stream()
				.filter(block -> BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(RingInGoodFortune.MOD_ID))
				.toList();
	}
}
