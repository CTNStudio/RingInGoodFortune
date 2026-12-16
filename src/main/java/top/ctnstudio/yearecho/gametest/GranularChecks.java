package top.ctnstudio.yearecho.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import top.ctnstudio.yearecho.server.firecracker.FirecrackerExplosion;
import top.ctnstudio.yearecho.server.firecracker.FuseExposure;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import top.ctnstudio.yearecho.common.entity.firecracker.FlyingBasinEntity;
import top.ctnstudio.yearecho.common.entity.granular.GranularPile;
import top.ctnstudio.yearecho.common.gameplay.granular.PilePhysics;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainSculpture;
import top.ctnstudio.yearecho.registry.ModEntityTypes;

public final class GranularChecks {
	public static void granularBasins(GameTestHelper helper) {
		if (Boolean.getBoolean("yearecho.granularLoad")) {
			PropPhysicsGameTests.inTickingArea(helper, new BlockPos(0, 66, 0), 16, 16, () -> GranularLoad.run(helper));
			return;
		}
		PropPhysicsGameTests.inTickingArea(helper, new BlockPos(0, 44, 0), 6, 6, () -> exercise(helper));
	}

	private static void exercise(GameTestHelper helper) {
		var block = GrainSculpture.solid(4096);
		for (int cut = 0; cut < 16; cut++) block = block.edit(-1, 8.5, 8.5, 18, 0, 0, false);
		helper.assertTrue(block.reserve() == 16 && block.edit(17, 8.5, 8.5, -18, 0, 0, false) == block, "Tunnel blocked");
		block = block.edit(8.5, 18, 8.5, 0, -20, 0, false).edit(8.5, 5.5, -2, 0, 0, 19, false);
		helper.assertTrue(block.reserve() == 18 && block.boxes().stream().mapToInt(box -> box.width() * box.depth() * box.height()).sum() == 4078, "Carved mesh volume");
		helper.assertTrue(GrainSculpture.decode(block.encode(), 12) == null, "Accepted impossible geometry");
		var world = helper.getLevel();
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		var origin = helper.absolutePos(new BlockPos(0, 44, 0));
		var bounds = new AABB(origin).inflate(6);
		for (var tile : BlockPos.betweenClosed(origin.offset(-5, 0, -5), origin.offset(5, 4, 5))) {
			world.setBlockAndUpdate(tile, Blocks.AIR.defaultBlockState());
		}
		for (var tile : BlockPos.betweenClosed(origin.offset(-5, -1, -5), origin.offset(5, -1, 5))) {
			world.setBlockAndUpdate(tile, Blocks.STONE.defaultBlockState());
		}
		var hand = InteractionHand.MAIN_HAND;
		player.setPos(origin.getCenter());
		var red = new ItemStack(Items.RED_SAND, 2);
		player.setItemInHand(hand, red);
		var basin = new FlyingBasinEntity(ModEntityTypes.FLYING_BASIN.get(), world);
		basin.setPos(origin.getCenter());
		basin.setBucket(true);
		helper.assertTrue(!GranularPile.fill(basin, player, hand) && red.getCount() == 2, "Bucket consumed sand");
		basin.setBucket(false);
		helper.assertTrue(!GranularPile.accepts(Blocks.SUSPICIOUS_SAND.defaultBlockState()), "Archaeology state allowed");
		helper.assertTrue(world.addFreshEntity(basin), "Basin not spawned");
		basin.interact(player, hand, Vec3.ZERO);
		helper.assertTrue(red.getCount() == 1 && !GranularPile.fill(basin, player, hand), "Basin dose not exclusive");
		var piles = world.getEntitiesOfClass(GranularPile.class, bounds);
		helper.assertTrue(piles.stream().mapToInt(GranularPile::units).sum() == 4096 && piles.stream().allMatch(pile -> pile.material().is(Blocks.RED_SAND)), "Overflow not conserved");
		var overflow = piles.stream().filter(pile -> pile.units() == 3596).findFirst().orElseThrow();
		helper.assertTrue(overflow.sourceId() == basin.getId() && overflow.motionRevision() > 0
				&& overflow.position().distanceTo(basin.position()) > .35 && overflow.visualVelocity().x > .08,
				"Missing rim or launch event for overflow");
		var right = PilePhysics.pour(new Quaternionf().rotateZ(1.13f), Vec3.ZERO, 500, false);
		var left = PilePhysics.pour(new Quaternionf().rotateZ(-1.13f), Vec3.ZERO, 500, false);
		helper.assertTrue(right.released > 0 && right.released == left.released && Math.abs(right.offset.x + left.offset.x) < .001, "Tilt asymmetric");
		helper.assertTrue(PilePhysics.pour(new Quaternionf(), Vec3.ZERO, 500, false).released == 0, "Stationary leak");
		var gentle = PilePhysics.pour(new Quaternionf().rotateZ(.65f), Vec3.ZERO, 500, false);
		helper.assertTrue(gentle.released > 0 && gentle.released < right.released, "Discharge did not follow tilt");
		player.setShiftKeyDown(true);
		player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.IRON_SHOVEL));
		player.setItemInHand(hand, new ItemStack(Items.SNOW));
		var hit = new BlockHitResult(origin.east(3).getBottomCenter(), Direction.UP, origin.east(3).below(), false);
		helper.assertTrue(GranularPile.heap(player, hand, hit) && player.getItemInHand(hand).isEmpty(), "Snow placement");
		helper.runAfterDelay(8, () -> {
			var contents = world.getEntitiesOfClass(GranularPile.class, bounds, pile -> pile.basinId() == basin.getId());
			helper.assertTrue(contents.size() == 1 && contents.get(0).units() == 500, "Horizontal basin leaked");
			basin.setPhysicsRotation(new Quaternionf().rotateX((float) Math.PI));
		});
		GranularPile[] impact = new GranularPile[1];
		helper.runAfterDelay(55, () -> {
			var rest = world.getEntitiesOfClass(GranularPile.class, bounds);
			for (var pile : rest) {
				helper.assertTrue(pile.resting() && !pile.isPushable() && !pile.canBeCollidedWith(null),
						"Pile not settled: ticks=" + pile.tickCount + " basin=" + pile.basinId() + " count=" + pile.units()
								+ " pos=" + pile.position() + " velocity=" + pile.getDeltaMovement() + " rest=" + pile.resting());
			}
			helper.assertTrue(rest.stream().mapToInt(GranularPile::units).sum() == 4608, "Lost materials after inversion");
			var snow = rest.stream().filter(pile -> pile.material().is(Blocks.SNOW)).findFirst().orElseThrow();
			player.setItemInHand(hand, new ItemStack(Items.STICK));
			player.setPos(snow.position().add(.02, 2, .02));
			player.setXRot(90);
			player.setShiftKeyDown(false);
			snow.interact(player, hand, Vec3.ZERO);
			helper.assertTrue(snow.sculpture() != null && snow.sculpture().reserve() == 1 && snow.units() == 512, "Carve failed");
			helper.assertTrue(FuseExposure.exposure(world, snow.position(), snow.getBoundingBox()) > 0, "Snow pile did not wet the fuse");
			GranularPile restored = new GranularPile(ModEntityTypes.GRANULAR_PILE.get(), world);
			var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, world.registryAccess());
			snow.saveWithoutId(output);
			restored.load(TagValueInput.create(ProblemReporter.DISCARDING, world.registryAccess(), output.buildResult()));
			helper.assertTrue(restored.resting() && restored.material() == snow.material() && restored.units() == 512, "Save/load lost snow");
			helper.assertTrue(restored.sculpture() != null && restored.sculpture().encode().equals(snow.sculpture().encode()), "Sculpture lost on load");
			player.setShiftKeyDown(true);
			snow.interact(player, hand, Vec3.ZERO);
			helper.assertTrue(snow.sculpture().reserve() == 0 && snow.units() == 512, "Refill duplicated material");
			player.setItemInHand(hand, ItemStack.EMPTY);
			restored.interact(player, hand, Vec3.ZERO);
			helper.assertTrue(restored.compacted() && restored.grainMode() == 3 && restored.units() == 512, "Packing lost material");
			var packed = new GranularPile(ModEntityTypes.GRANULAR_PILE.get(), world);
			var packedTag = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, world.registryAccess());
			restored.saveWithoutId(packedTag);
			packed.load(TagValueInput.create(ProblemReporter.DISCARDING, world.registryAccess(), packedTag.buildResult()));
			helper.assertTrue(packed.compacted() && packed.resting(), "Lost compaction on reload");
			packed.interact(player, hand, Vec3.ZERO);
			helper.assertTrue(!packed.resting() && packed.grainMode() == 5 && packed.getDeltaMovement().lengthSqr() > 0, "Snow clump not thrown");
			FirecrackerExplosion.burst(world, snow.position(), null, null);
			helper.assertTrue(!snow.resting() && snow.units() == 256, "Snow never scattered");
			world.setBlockAndUpdate(origin.east(4), Blocks.STONE.defaultBlockState());
			snow.setPos(origin.east(3).getCenter());
			snow.setDeltaMovement(.34, .01, 0);
			impact[0] = snow;
			var doubleLayer = new ItemStack(Items.SNOW);
			doubleLayer.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(SnowLayerBlock.LAYERS, 2));
			player.setItemInHand(hand, doubleLayer);
			var reserve = origin.west(4);
			helper.assertTrue(GranularPile.heap(player, hand, new BlockHitResult(reserve.getCenter().add(0, -.5, 0),
					Direction.UP, reserve.below(), false)), "Separate shovel fixture");
		});
		helper.runAfterDelay(62, () -> {
			var snow = impact[0];
			helper.assertTrue(snow.grainMode() == 4 && snow.surface() == Direction.WEST,
					"Wall adhesion: mode=" + snow.grainMode() + " pos=" + snow.position() + " face=" + snow.surface()
							+ " velocity=" + snow.getDeltaMovement() + " wall=" + world.getBlockState(origin.east(4)));
			world.removeBlock(origin.east(4), false);
		});
		helper.runAfterDelay(110, () -> {
			var rest = world.getEntitiesOfClass(GranularPile.class, bounds);
			helper.assertTrue(rest.stream().allMatch(GranularPile::resting) && rest.stream().mapToInt(GranularPile::units).sum() == 5632, "Redeposition");
			player.setItemInHand(hand, new ItemStack(Items.IRON_SHOVEL));
			int before = player.getInventory().countItem(Items.SNOW);
			var whole = rest.stream().filter(pile -> pile.material().is(Blocks.SNOW) && pile.units() == 1024
					&& pile.material().getValue(SnowLayerBlock.LAYERS) == 2).findFirst();
			helper.assertTrue(whole.isPresent(), "Missing recoverable layer");
			var pile = whole.orElseThrow();
			pile.interact(player, hand, Vec3.ZERO);
			pile.interact(player, hand, Vec3.ZERO);
			helper.assertTrue(pile.isRemoved() && player.getInventory().countItem(Items.SNOW) == before + 1, "Recovery duplicated or lost material");
			rest.forEach(GranularPile::discard);
			basin.discard();
			helper.succeed();
		});
	}
}
