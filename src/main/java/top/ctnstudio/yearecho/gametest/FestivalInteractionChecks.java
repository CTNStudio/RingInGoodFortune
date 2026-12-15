package top.ctnstudio.yearecho.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import top.ctnstudio.yearecho.common.decoration.IncenseItem;
import top.ctnstudio.yearecho.common.entity.projectile.firecracker.ThrownFirecracker;
import top.ctnstudio.yearecho.common.entity.projectile.firecracker.ThrownSnapCracker;
import top.ctnstudio.yearecho.common.item.firecracker.FirecrackerItem;
import top.ctnstudio.yearecho.events.FirecrackerWorldEvents;
import top.ctnstudio.yearecho.registry.YearEchoItems;

import java.util.List;

public final class FestivalInteractionChecks {
	private static final InteractionHand MAIN = InteractionHand.MAIN_HAND;
	private static final InteractionHand OFF = InteractionHand.OFF_HAND;

	public static void verify(GameTestHelper helper) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(new BlockPos(0, 42, 0));
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		player.setPos(pos.south(2).getCenter());
		var original = level.getBlockState(pos);
		var above = level.getBlockState(pos.above());
		var below = level.getBlockState(pos.below());
		try {
			level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
			level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
			level.removeBlock(pos.above(), false);
			ItemStack incense = lightIncense(helper, player, pos);
			checkWallIncense(helper, player, pos, incense);
			checkDoorPriority(helper, player, pos, incense);
			checkIgniter(helper, player, pos, incense.copy());
			checkIgniter(helper, player, pos, new ItemStack(YearEchoItems.LIGHTER.get()));
		} finally {
			level.setBlockAndUpdate(pos.above(), above);
			level.setBlockAndUpdate(pos, original);
			level.setBlockAndUpdate(pos.below(), below);
		}
		Player creative = helper.makeMockPlayer(GameType.CREATIVE);
		creative.getAbilities().instabuild = true;
		for (Player shooter : List.of(player, creative)) {
			shooter.setPos(pos.getCenter());
			int unlitCount = shooter == creative ? 2 : 1;
			for (boolean bow : List.of(false, true)) {
				checkLaunch(helper, shooter, YearEchoItems.FIRECRACKER_NORMAL.get(), false, bow, unlitCount);
				checkLaunch(helper, shooter, YearEchoItems.FIRECRACKER_NORMAL.get(), true, bow, 1);
				checkLaunch(helper, shooter, YearEchoItems.FIRECRACKER_SNAP.get(), false, bow, unlitCount);
			}
			checkLaunch(helper, shooter, YearEchoItems.FIRECRACKER_MATCH.get(), false, true, unlitCount);
		}
	}

	private static BlockHitResult hit(BlockPos pos, Direction face) {
		return new BlockHitResult(pos.getCenter().relative(face, 0.5), face, pos, false);
	}

	private static InteractionResult click(Player player, BlockPos pos, Direction face) {
		return player.getMainHandItem().getItem().useOn(new UseOnContext(player, MAIN, hit(pos, face)));
	}

	private static ItemStack lightIncense(GameTestHelper helper, Player player, BlockPos pos) {
		var level = helper.getLevel();
		var incense = YearEchoItems.INCENSE.get();
		player.setItemInHand(MAIN, new ItemStack(incense));
		helper.assertTrue(click(player, pos, Direction.UP) == InteractionResult.PASS && level.isEmptyBlock(pos.above()),
				"Unlit incense used the block");
		player.setItemInHand(OFF, new ItemStack(Items.TORCH));
		incense.use(level, player, MAIN);
		player.setItemInHand(OFF, new ItemStack(incense));
		helper.assertTrue(click(player, pos, Direction.UP) == InteractionResult.PASS && level.isEmptyBlock(pos.above()),
				"Block ignition took priority over offhand incense");
		incense.use(level, player, OFF);
		helper.assertTrue(IncenseItem.isLit(player.getMainHandItem()) && IncenseItem.isLit(player.getOffhandItem()),
				"Incense did not light the other hand");
		player.setItemInHand(OFF, ItemStack.EMPTY);
		return player.getMainHandItem().copy();
	}

	private static void checkWallIncense(GameTestHelper helper, Player player, BlockPos pos, ItemStack incense) {
		var level = helper.getLevel();
		player.setShiftKeyDown(true);
		for (Direction face : List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.UP)) {
			var target = pos.relative(face);
			var original = level.getBlockState(target);
			try {
				level.removeBlock(target, false);
				player.setItemInHand(MAIN, incense.copy());
				helper.assertTrue(click(player, pos, face).consumesAction(), "Sneak placement failed: " + face);
				var state = level.getBlockState(target);
				helper.assertTrue(IncenseItem.isSource(state) && state.getValue(BlockStateProperties.FACING) == face,
						"Incorrect lit stick placement: " + face);
				var bounds = state.getShape(level, target).bounds();
				var expected = switch (face) {
					case NORTH -> new AABB(6, 2, 10, 10, 16, 17);
					case SOUTH -> new AABB(6, 2, -1, 10, 16, 6);
					case EAST -> new AABB(-1, 2, 6, 6, 16, 10);
					case WEST -> new AABB(10, 2, 6, 17, 16, 10);
					case UP -> new AABB(6, 0, 6, 10, 13, 10);
					case DOWN -> throw new AssertionError(face);
				};
				helper.assertTrue(expected.equals(new AABB(bounds.minX * 16, bounds.minY * 16, bounds.minZ * 16,
						bounds.maxX * 16, bounds.maxY * 16, bounds.maxZ * 16)), "Incorrect stick outline: " + face + " " + bounds);
			} finally {
				level.setBlockAndUpdate(target, original);
			}
		}
		player.setShiftKeyDown(false);
	}

	private static void checkDoorPriority(GameTestHelper helper, Player player, BlockPos pos, ItemStack incense) {
		var level = helper.getLevel();
		for (var block : List.of(Blocks.OAK_DOOR, Blocks.OAK_TRAPDOOR)) {
			level.setBlock(pos, block.defaultBlockState(), 18);
			for (var stack : List.of(incense.copy(), new ItemStack(YearEchoItems.LIGHTER.get()), new ItemStack(YearEchoItems.FU.get()))) {
				player.setItemInHand(MAIN, stack);
				var event = new PlayerInteractEvent.RightClickBlock(player, MAIN, pos, hit(pos, Direction.NORTH));
				FirecrackerWorldEvents.rightClickBlock(event);
				helper.assertTrue(!event.isCanceled() && (event.getUseBlock() == TriState.FALSE) == stack.is(YearEchoItems.FU.get()),
						"Door interaction priority: " + block + " / " + stack);
			}
		}
	}

	private static void checkIgniter(GameTestHelper helper, Player player, BlockPos pos, ItemStack stack) {
		var level = helper.getLevel();
		player.setItemInHand(MAIN, stack);
		level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
		level.setBlockAndUpdate(pos.above(), Blocks.STONE.defaultBlockState());
		boolean incense = IncenseItem.isLit(stack);
		var blocked = incense ? InteractionResult.PASS : InteractionResult.FAIL;
		helper.assertTrue(click(player, pos, Direction.UP) == blocked && stack.getDamageValue() == 0
				&& level.getBlockState(pos.above()).is(Blocks.STONE), "Blocked ignition used " + stack);
		level.removeBlock(pos.above(), false);
		var ignition = click(player, pos, Direction.UP);
		if (incense) {
			helper.assertTrue(ignition == InteractionResult.PASS && level.isEmptyBlock(pos.above()), "Incense placed fire");
		} else {
			helper.assertTrue(ignition.consumesAction() && level.getBlockState(pos.above()).is(Blocks.FIRE), "Lighter did not place fire");
			level.removeBlock(pos.above(), false);
		}
		for (var block : List.of(Blocks.CAMPFIRE, Blocks.CANDLE)) {
			level.setBlockAndUpdate(pos, block.defaultBlockState().setValue(BlockStateProperties.LIT, false));
			helper.assertTrue(click(player, pos, Direction.UP).consumesAction() && level.getBlockState(pos).getValue(BlockStateProperties.LIT)
					&& level.isEmptyBlock(pos.above()), "Did not light " + block + " in place with " + stack);
		}
		level.setBlockAndUpdate(pos, Blocks.TNT.defaultBlockState());
		var existing = level.getEntitiesOfClass(PrimedTnt.class, new AABB(pos));
		var result = click(player, pos, Direction.UP);
		var primed = level.getEntitiesOfClass(PrimedTnt.class, new AABB(pos), entity -> !existing.contains(entity));
		primed.forEach(PrimedTnt::discard);
		helper.assertTrue(result.consumesAction() && level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above()) && primed.size() == 1,
				"Expected exactly one primed TNT: " + stack);
		helper.assertTrue(stack.getCount() == 1 && (stack.is(YearEchoItems.LIGHTER.get()) ? stack.getDamageValue() == 4
				: IncenseItem.isLit(stack) && stack.getDamageValue() == 0), "Wrong igniter cost: " + stack);
	}

	private static void checkLaunch(GameTestHelper helper, Player player, Item item, boolean lit, boolean bow, int expectedCount) {
		var level = helper.getLevel();
		var ammo = new ItemStack(item, 2);
		player.setItemInHand(MAIN, bow ? new ItemStack(Items.BOW) : ammo);
		player.setItemInHand(OFF, bow ? ammo : ItemStack.EMPTY);
		if (lit) helper.assertTrue(FirecrackerItem.igniteStack(ammo, player), "Could not prepare lit ammo");
		var eye = player.getEyePosition();
		var area = new AABB(eye, eye).inflate(0.5);
		var existing = level.getEntities(player, area);
		String label = item + " creative=" + player.getAbilities().instabuild + " lit=" + lit + " bow=" + bow;
		if (bow) {
			var event = new ArrowLooseEvent(player, player.getMainHandItem(), level, 20, true);
			FirecrackerWorldEvents.arrowLoose(event);
			helper.assertTrue(event.isCanceled(), "Bow did not intercept " + item);
		} else {
			item.use(level, player, MAIN);
			if (item instanceof FirecrackerItem cracker) {
				helper.assertTrue(player.isUsingItem(), "Throw did not start charging: " + label);
				cracker.releaseUsing(ammo, level, player, cracker.getUseDuration(ammo, player) - FirecrackerItem.FULL_CHARGE_TICKS);
				player.stopUsingItem();
			}
		}
		var shots = level.getEntities(player, area, entity -> !existing.contains(entity)
				&& (entity instanceof ThrownFirecracker || entity instanceof ThrownSnapCracker));
		try {
			helper.assertTrue(shots.size() == 1, "Expected one projectile: " + label);
			if (shots.get(0) instanceof ThrownFirecracker shot) {
				helper.assertTrue(shot.getItem().is(item) && shot.getItem().getCount() == 1
						&& shot.isLit() == (lit || item == YearEchoItems.FIRECRACKER_MATCH.get()), "Wrong projectile: " + label);
			} else {
				helper.assertTrue(item == YearEchoItems.FIRECRACKER_SNAP.get(), "Unexpected snap cracker: " + label);
			}
			helper.assertTrue(player.getItemInHand(bow ? OFF : MAIN).getCount() == expectedCount, "Wrong ammo cost: " + label);
		} finally {
			shots.forEach(shot -> shot.discard());
		}
	}
}
