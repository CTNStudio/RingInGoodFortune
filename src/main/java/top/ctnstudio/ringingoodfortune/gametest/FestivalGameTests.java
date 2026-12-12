package top.ctnstudio.ringingoodfortune.gametest;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import top.ctnstudio.ringingoodfortune.registry.RGFDataComponents;
import top.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;
import top.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import top.ctnstudio.ringingoodfortune.common.decoration.FestivalFixture;
import top.ctnstudio.ringingoodfortune.common.decoration.IncenseItem;
import top.ctnstudio.ringingoodfortune.common.entity.firework.FestivalFireworkEntity;
import top.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import top.ctnstudio.ringingoodfortune.common.gameplay.placement.PropPlacement;
import top.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerItem;
import top.ctnstudio.ringingoodfortune.registry.RGFBlocks;
import top.ctnstudio.ringingoodfortune.registry.RGFItems;
import top.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;
import top.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import top.ctnstudio.ringingoodfortune.util.server.firecracker.FuseStackUtil;

import java.util.List;

@GameTestHolder()
@PrefixGameTestTemplate(false)
public final class FestivalGameTests {
	@GameTest(template = "bastion/mobs/empty", batch = "festival")
	public static void lanternAndIncense(GameTestHelper helper) {
		var level = helper.getLevel();
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		var pos = helper.absolutePos(new BlockPos(0, 34, 0));
		var hand = InteractionHand.MAIN_HAND;
		player.setPos(pos.getCenter());
		level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
		level.removeBlock(pos.east(), false);
		for (var lantern : List.of(RGFBlocks.RED_LANTERN.get(), RGFBlocks.FESTIVAL_LANTERN.get())) {
			var lamp = new ItemStack(lantern);
			for (var face : Direction.values()) {
				var support = pos.relative(face.getOpposite());
				level.setBlockAndUpdate(support, Blocks.STONE.defaultBlockState());
				var context = new BlockPlaceContext(player, hand, lamp, new BlockHitResult(support.getCenter(), face, support, false));
				helper.assertTrue((lantern.getStateForPlacement(context) != null) == (face == Direction.DOWN), "Lamp face " + face);
			}
			level.removeBlock(pos.east(), false);
			level.setBlockAndUpdate(pos, lantern.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
			var state = level.getBlockState(pos);
			helper.assertTrue(state.getCollisionShape(level, pos).isEmpty() && FestivalFixture.light(state) == 0, "Lantern defaults");
			helper.assertTrue(level.getBlockEntity(pos) instanceof FestivalFixture.Display, "Missing lantern renderer host");
			IncenseItem.interact(level, pos, player, hand);
			helper.assertTrue(FestivalFixture.light(level.getBlockState(pos)) == 15, "Manual lamp switch");
			IncenseItem.interact(level, pos, player, hand);
			level.setBlockAndUpdate(pos.east(), Blocks.REDSTONE_BLOCK.defaultBlockState());
			helper.assertTrue(FestivalFixture.light(level.getBlockState(pos)) == 15, "Redstone lamp on");
			level.removeBlock(pos.east(), false);
			helper.assertTrue(FestivalFixture.light(level.getBlockState(pos)) == 0, "Redstone lamp off");
			level.removeBlock(pos.north(), false);
			helper.assertTrue(level.getBlockState(pos).is(lantern), "Side wall supported the lantern");
			level.removeBlock(pos.above(), false);
			helper.assertTrue(level.isEmptyBlock(pos), "Floating lamp after ceiling removal");
		}
		level.setBlockAndUpdate(pos, RGFBlocks.INCENSE_BURNER.get().defaultBlockState());
		player.setItemInHand(hand, new ItemStack(RGFItems.INCENSE.get(), 4));
		for (int count = 1; count <= 3; count++) {
			IncenseItem.interact(level, pos, player, hand);
			helper.assertTrue(level.getBlockState(pos).getValue(FestivalFixture.COUNT) == count, "Incense count " + count);
		}
		IncenseItem.interact(level, pos, player, hand);
		helper.assertTrue(player.getItemInHand(hand).getCount() == 1, "Burner consumed a fourth stick");
		player.setItemInHand(hand, new ItemStack(Items.TORCH));
		IncenseItem.interact(level, pos, player, hand);
		for (int count = 1; count <= 3; count++) {
			helper.assertTrue(FestivalFixture.light(level.getBlockState(pos).setValue(FestivalFixture.COUNT, count)) == 5 * count,
					"Lit burner brightness " + count);
		}
		level.removeBlock(pos, false);
		var incense = RGFItems.INCENSE.get();
		player.setItemInHand(hand, new ItemStack(incense));
		player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TORCH));
		incense.use(level, player, hand);
		ItemStack litIncense = player.getItemInHand(hand).copy();
		helper.assertTrue(IncenseItem.isLit(litIncense) && !litIncense.isDamageableItem()
				&& !litIncense.has(RGFDataComponents.FUSE.get()), "Incense must have no burn timer or durability");
		player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(incense, 2));
		incense.use(level, player, InteractionHand.OFF_HAND);
		helper.assertTrue(IncenseItem.isLit(player.getOffhandItem()) && player.getOffhandItem().getCount() == 1
				&& IncenseItem.isLit(player.getItemInHand(hand)), "Incense failed to light one stick in the other hand");
		player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
		checkWorldIgnition(helper, player, litIncense, pos.above(4));
		player.setItemInHand(hand, litIncense.copy());
		player.setShiftKeyDown(true);
		var support = pos.below();
		for (var face : List.of(Direction.UP, Direction.EAST)) {
			var target = support.relative(face);
			level.removeBlock(target, false);
			var hit = new BlockHitResult(support.getCenter(), face, support, false);
			incense.useOn(new BlockPlaceContext(player, hand, player.getItemInHand(hand), hit));
			var placed = level.getBlockState(target);
			helper.assertTrue(placed.is(incense.getBlock()) && placed.getValue(BlockStateProperties.FACING) == face, "Incense face " + face);
			if (face == Direction.UP) {
				helper.assertTrue(IncenseItem.isSource(placed), "Lit incense lost its flame when placed");
			} else {
				helper.assertTrue(!IncenseItem.isSource(placed), "Unlit wall incense lit itself");
				player.setItemInHand(hand, litIncense.copy());
				helper.assertTrue(IncenseItem.interact(level, target, player, hand) && IncenseItem.isSource(level.getBlockState(target))
						&& IncenseItem.isLit(player.getItemInHand(hand)), "Hand incense failed to light placed incense");
			}
			player.setItemInHand(hand, new ItemStack(incense));
			helper.assertTrue(IncenseItem.interact(level, target, player, hand) && IncenseItem.isLit(player.getItemInHand(hand)),
					"Placed incense failed to light held incense");
			helper.assertTrue(!IncenseItem.interact(level, target, player, hand), "Relit burning incense");
			checkIgnition(helper, player, target, litIncense);
			player.setItemInHand(hand, new ItemStack(incense));
		}
		helper.succeed();
	}

	private static void checkWorldIgnition(GameTestHelper helper, Player player, ItemStack incense, BlockPos pos) {
		var level = helper.getLevel();
		var hand = InteractionHand.MAIN_HAND;
		level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
		var hit = new BlockHitResult(pos.getCenter(), Direction.UP, pos, false);
		for (var wire : List.of(RGFBlocks.FUSE.get(), RGFBlocks.FAST_FUSE.get(), RGFBlocks.STRONG_FUSE.get())) {
			level.setBlockAndUpdate(pos, wire.defaultBlockState());
			player.setItemInHand(hand, new ItemStack(RGFItems.INCENSE.get()));
			level.getBlockState(pos).useItemOn(player.getItemInHand(hand), level, player, hand, hit);
			helper.assertTrue(!level.getBlockState(pos).getValue(BlockStateProperties.LIT), "Unlit incense started wire");
			player.setItemInHand(hand, incense);
			level.getBlockState(pos).useItemOn(player.getItemInHand(hand), level, player, hand, hit);
			helper.assertTrue(level.getBlockState(pos).getValue(BlockStateProperties.LIT), "Incense did not start " + wire);
			level.removeBlock(pos, false);
		}
		for (var item : List.of(RGFItems.FIRECRACKER.get(), RGFItems.BIG_FIRECRACKERS.get(), RGFItems.FESTIVAL_FIREWORK.get())) {
			var prop = PropPlacement.createPreview(player, new ItemStack(item));
			helper.assertTrue(prop != null, "Missing placed form " + item);
			prop.setPos(pos.getCenter());
			prop.interact(player, hand);
			boolean lit = prop instanceof ThrownFirecracker cracker ? cracker.isLit() : ((FestivalFireworkEntity) prop).isIgnited();
			helper.assertTrue(lit, "Incense did not light placed " + item);
		}
		helper.assertTrue(IncenseItem.isLit(incense) && incense.getCount() == 1, "World interaction consumed incense");
	}

	private static void checkHeadArmor(GameTestHelper helper) {
		var position = helper.absolutePos(new BlockPos(0, 34, 0)).getCenter();
		var stand = new ArmorStand(helper.getLevel(), position.x, position.y, position.z);
		for (var item : List.of(RGFItems.IRON_BASIN.get(), Items.BUCKET)) {
			stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(item));
			stand.tick();
			helper.assertTrue(stand.getArmorValue() == 0, "Hand armor bonus " + item);
			stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(item));
			stand.tick();
			helper.assertTrue(stand.getArmorValue() == 1, "Expected one point of head armor " + item);
			stand.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
			stand.tick();
			helper.assertTrue(stand.getArmorValue() == 0, "Armor remained after removal " + item);
		}
		stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.WATER_BUCKET));
		stand.tick();
		helper.assertTrue(stand.getArmorValue() == 0, "Water bucket granted armor");
	}

	private static void checkIgnition(GameTestHelper helper, Player player, BlockPos target, ItemStack incense) {
		var level = helper.getLevel();
		var hand = InteractionHand.MAIN_HAND;
		long now = FuseState.now(level);
		player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
		for (var item : List.of(RGFItems.FIRECRACKER.get(), RGFItems.WATER_FIRECRACKER.get(), RGFItems.MATCH_CRACKER.get())) {
			ItemStack stack = new ItemStack(item, 3);
			player.setItemInHand(hand, stack);
			helper.assertTrue(FuseIgnitionUtil.canIgnite(stack, incense), "Hand incense rejected " + item);
			helper.assertTrue(IncenseItem.interact(level, target, player, hand), "Placed incense rejected " + item);
			var fuse = FuseStackUtil.fuse(stack);
			int ticks = FirecrackerItem.isMatchCracker(stack) ? 20 : 100;
			helper.assertTrue(stack.getCount() == 3 && fuse != null && fuse.remaining(now) == ticks, "Stack ignition " + item);
		}
		for (var item : List.of(RGFItems.SNAP_CRACKER.get(), RGFItems.BIG_FIRECRACKERS.get(), RGFItems.BIG_FIREWORK.get(),
				RGFItems.FESTIVAL_FIREWORK.get(), RGFItems.TWO_STAGE_FIRECRACKER.get(), Items.FIREWORK_ROCKET)) {
			ItemStack stack = new ItemStack(item);
			player.setItemInHand(hand, stack);
			helper.assertTrue(!FuseIgnitionUtil.canIgnite(stack, incense), "Hand incense accepted " + item);
			helper.assertTrue(!IncenseItem.interact(level, target, player, hand) && FuseStackUtil.fuse(stack) == null,
					"Placed incense accepted " + item);
		}
		var torch = new ItemStack(Items.TORCH);
		helper.assertTrue(!FuseIgnitionUtil.canIgnite(new ItemStack(RGFItems.SNAP_CRACKER.get()), torch), "Lit snap cracker");
		var sparkler = RGFItems.SPARKLER.get();
		for (var source : List.of(torch, incense, incense)) {
			player.setItemInHand(hand, new ItemStack(sparkler, 2));
			player.setItemInHand(InteractionHand.OFF_HAND, source);
			sparkler.use(level, player, hand);
			helper.assertTrue(player.getOffhandItem().getCount() == 1 && IncenseItem.isLit(incense), "Consumed reusable igniter");
			var lit = player.getItemInHand(hand);
			helper.assertTrue(SparklerItem.isLit(lit) && lit.getCount() == 1 && SparklerItem.remaining(lit, now) == 300,
					"Single sparkler ignition " + source);
			helper.assertTrue(!IncenseItem.interact(level, target, player, hand), "Relit burning sparkler");
			SparklerItem.extinguish(lit, now + 120);
			helper.assertTrue(!SparklerItem.isLit(lit) && SparklerItem.remaining(lit, now + 500) == 180, "Lost saved burn time");
			helper.assertTrue(!FirecrackerWaterproof.canCoat(lit), "Waxable sparkler");
			player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
			helper.assertTrue(IncenseItem.interact(level, target, player, hand), "Placed incense refused sparkler");
			var resumed = player.getItemInHand(hand);
			helper.assertTrue(SparklerItem.isLit(resumed) && SparklerItem.remaining(resumed, now) == 180, "Sparkler restarted from full duration");
		}
		helper.assertTrue(IncenseItem.isSource(level.getBlockState(target)), "Repeated ignition extinguished incense");
	}

	@GameTest(template = "bastion/mobs/empty", batch = "festival")
	public static void newPhysicalForms(GameTestHelper helper) {
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		checkHeadArmor(helper);
		ItemStack lighter = new ItemStack(RGFItems.LIGHTER.get());
		helper.assertTrue(!(lighter.getItem() instanceof BlockItem) && FuseIgnitionUtil.isIgniter(lighter), "Lighter is a tool only");
		ItemStack large = new ItemStack(RGFItems.BIG_FIRECRACKERS.get());
		helper.assertTrue(!(large.getItem() instanceof FirecrackerItem) && PropPlacement.isPlaceable(large), "Large cracker throw path");
		var prop = (ThrownFirecracker) PropPlacement.createPreview(player, large);
		helper.assertTrue(prop.isLarge() && prop.getItem().is(large.getItem()), "Large cracker identity");
		helper.assertTrue(FirecrackerExplosion.DAMAGE_LARGE_CRACKER == 5 * FirecrackerExplosion.DAMAGE_STANDARD, "Damage ratio");
		ItemStack rocket = new ItemStack(Items.FIREWORK_ROCKET);
		helper.assertTrue(!PropPlacement.canPlace(player, rocket), "Normal vanilla rocket use intercepted");
		player.setShiftKeyDown(true);
		helper.assertTrue(PropPlacement.canPlace(player, rocket), "Sneak placement unavailable");
		var carrier = (FestivalFireworkEntity) PropPlacement.createPreview(player, rocket);
		helper.assertTrue(carrier.isRocket() && carrier.getPickedResult(new EntityHitResult(carrier)).is(Items.FIREWORK_ROCKET), "Wrong rocket recovered");
		helper.succeed();
	}
}
