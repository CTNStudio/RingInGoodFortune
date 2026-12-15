package top.ctnstudio.ringingoodfortune.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import top.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;

final class PotChecks {
	static void run(GameTestHelper helper, BlockPos pos) {
		var level = helper.getLevel();
		for (var cursor : BlockPos.betweenClosed(pos.offset(-3, -1, -3), pos.offset(3, 4, 3))) {
			level.setBlockAndUpdate(cursor, Blocks.AIR.defaultBlockState());
		}
		level.setBlockAndUpdate(pos, Blocks.DECORATED_POT.defaultBlockState());
		level.setBlockAndUpdate(pos.north(), Blocks.GLASS.defaultBlockState());
		level.setBlockAndUpdate(pos.east(), Blocks.RED_STAINED_GLASS_PANE.defaultBlockState());
		level.setBlockAndUpdate(pos.south(), Blocks.STONE.defaultBlockState());
		level.setBlockAndUpdate(pos.south(2), Blocks.GLASS.defaultBlockState());
		level.setBlockAndUpdate(pos.west(), Blocks.BARREL.defaultBlockState());
		FirecrackerExplosion.burst(level, pos.getCenter().add(0, 1, 0), null, null);
		helper.assertTrue(level.getBlockState(pos).isAir(), "Pot did not break");
		helper.assertTrue(level.getBlockState(pos.north()).isAir() && level.getBlockState(pos.east()).isAir(), "Glass or pane survived");
		helper.assertTrue(level.getBlockState(pos.west()).is(Blocks.BARREL) && level.getBlockState(pos.south()).is(Blocks.STONE)
				&& level.getBlockState(pos.south(2)).is(Blocks.GLASS), "Collateral damage or obstruction ignored");
		var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1));
		helper.assertTrue(drops.stream().allMatch(drop -> drop.getItem().is(Items.BRICK))
				&& drops.stream().mapToInt(drop -> drop.getItem().getCount()).sum() == 4, "Unexpected pot loot: " + drops);
		drops.forEach(ItemEntity::discard);
		level.setBlockAndUpdate(pos.west(), Blocks.AIR.defaultBlockState());
		level.setBlockAndUpdate(pos.south(), Blocks.AIR.defaultBlockState());
		level.setBlockAndUpdate(pos.south(2), Blocks.AIR.defaultBlockState());
	}
}
