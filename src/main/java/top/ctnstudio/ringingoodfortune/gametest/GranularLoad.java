package top.ctnstudio.ringingoodfortune.gametest;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import top.ctnstudio.ringingoodfortune.api.physics.BlastField;
import top.ctnstudio.ringingoodfortune.common.entity.granular.GranularPile;

import java.util.Arrays;

final class GranularLoad {
	private static final int TOTAL = 4 * 64 * 4096;

	static void run(GameTestHelper helper) {
		var level = helper.getLevel();
		var origin = helper.absolutePos(new BlockPos(0, 66, 0));
		var region = new AABB(origin).inflate(16, 7, 16);
		for (var tile : BlockPos.betweenClosed(origin.offset(-15, -1, -15), origin.offset(15, 5, 15))) {
			level.setBlock(tile, tile.getY() < origin.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
		}
		Vec3[] centers = new Vec3[4];
		for (int owner = 0; owner < centers.length; owner++) {
			int cornerX = (owner & 1) == 0 ? -10 : 2;
			int cornerZ = owner < 2 ? -10 : 2;
			var player = helper.makeMockPlayer(GameType.SURVIVAL);
			player.setShiftKeyDown(true);
			player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.IRON_SHOVEL));
			player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(owner < 2 ? Items.SAND : Items.RED_SAND, 64));
			centers[owner] = origin.offset(cornerX+4, 0, cornerZ+4).getCenter().add(-.5, -.5, -.5);
			for (int index = 0; index < 64; index++) {
				var tile = origin.offset(cornerX + index % 8, 0, cornerZ + index / 8);
				player.setPos(tile.getCenter());
				var hit = new BlockHitResult(tile.getCenter().add(0, -.5, 0), Direction.UP, tile.below(), false);
				helper.assertTrue(GranularPile.heap(player, InteractionHand.MAIN_HAND, hit), "Load placement failed");
			}
			helper.assertTrue(player.getMainHandItem().isEmpty(), "Did not consume 64 sand blocks");
		}
		for (int delay : new int[]{15, 58}) {
			helper.runAfterDelay(delay, () -> {
				for (Vec3 center : centers) GranularPile.scatter(level, new BlastField(level, center, 1.2f, 1), 5.5);
				var piles = level.getEntitiesOfClass(GranularPile.class, region);
				int active = piles.stream().filter(pile -> !pile.resting()).mapToInt(GranularPile::units).sum();
				LogUtils.getLogger().info("Granular load tick={} groups={} active={}", delay, piles.size(), active);
				helper.assertTrue(piles.stream().mapToInt(GranularPile::units).sum() == TOTAL, "Lost sand during burst");
				if (delay == 15) helper.assertTrue(active == TOTAL, "Incomplete initial wake");
			});
		}
		helper.runAfterDelay(105, () -> {
			var piles = level.getEntitiesOfClass(GranularPile.class, region);
			var timings = Arrays.stream(level.getServer().getTickTimesNanos()).filter(value -> value > 0).sorted().toArray();
			helper.assertTrue(timings.length >= 90, "Insufficient tick samples");
			LogUtils.getLogger().info("Granular server ticks={} groups={} p50ms={} p95ms={} maxms={} over50={}",
					timings.length, piles.size(), timings[timings.length / 2] / 1e6, timings[(timings.length * 95 - 1) / 100] / 1e6,
					timings[timings.length - 1] / 1e6, Arrays.stream(timings).filter(value -> value > 50_000_000).count());
			helper.assertTrue(piles.stream().allMatch(GranularPile::resting), "Load did not settle");
			helper.assertTrue(piles.stream().mapToInt(GranularPile::units).sum() == TOTAL, "Lost sand on settling");
			piles.forEach(GranularPile::discard);
			helper.succeed();
		});
	}
}
