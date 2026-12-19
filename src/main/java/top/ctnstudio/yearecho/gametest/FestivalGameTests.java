package top.ctnstudio.yearecho.gametest;

import java.util.UUID;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.Connection;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.gameplay.festival.FestivalProgress;
import top.ctnstudio.yearecho.registry.ModEntityTypes;
import top.ctnstudio.yearecho.common.entity.festival.FestivalChild;
import top.ctnstudio.yearecho.common.entity.festival.Caishen;
import top.ctnstudio.yearecho.common.entity.festival.NianBeast;
import top.ctnstudio.yearecho.common.blockentity.firecracker.FuseWireBlockEntity;
import top.ctnstudio.yearecho.common.block.firecracker.BigRedCrackerBlock;
import top.ctnstudio.yearecho.common.block.festival.GuzhengStandBlock;
import top.ctnstudio.yearecho.common.block.festival.FeastBlock;
import top.ctnstudio.yearecho.common.item.festival.RedEnvelopeItem;
import net.minecraft.world.level.block.Block;
import top.ctnstudio.yearecho.common.entity.firecracker.FlyingBasinEntity;
import net.minecraft.world.phys.Vec3;
import top.ctnstudio.yearecho.common.gameplay.firework.Fireworks;
import net.minecraft.world.item.FireworkRocketItem;
import it.unimi.dsi.fastutil.ints.IntList;
import top.ctnstudio.yearecho.common.decoration.ClusterLantern;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import top.ctnstudio.yearecho.registry.ModDataComponents;
import top.ctnstudio.yearecho.common.item.firecracker.SparklerItem;
import top.ctnstudio.yearecho.common.gameplay.firecracker.fuse.FuseState;
import top.ctnstudio.yearecho.util.firecracker.FirecrackerWaterproof;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import top.ctnstudio.yearecho.common.decoration.FestivalFixture;
import top.ctnstudio.yearecho.common.decoration.IncenseItem;
import top.ctnstudio.yearecho.common.entity.firework.FireworkTubeEntity;
import top.ctnstudio.yearecho.common.entity.projectile.firecracker.ThrownFirecracker;
import top.ctnstudio.yearecho.common.entity.projectile.firecracker.ThrownSnapCracker;
import top.ctnstudio.yearecho.common.gameplay.placement.PropPlacement;
import top.ctnstudio.yearecho.common.item.firecracker.FirecrackerItem;
import top.ctnstudio.yearecho.registry.ModBlocks;
import top.ctnstudio.yearecho.registry.ModItems;
import top.ctnstudio.yearecho.server.firecracker.FirecrackerExplosion;
import top.ctnstudio.yearecho.util.firecracker.FuseIgnitionUtil;
import top.ctnstudio.yearecho.util.server.firecracker.FuseStackUtil;

import java.util.List;

@GameTestHolder("yearecho")
@PrefixGameTestTemplate(false)
public final class FestivalGameTests {
	@GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", batch = "festival")
	public static void festivalSettlement(GameTestHelper helper) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(new BlockPos(0, 28, 0));
		var blank = new ItemStack(ModItems.RED_ENVELOPE.get(), 2);
		var gift = new ItemStack(ModItems.COPPER_COIN.get(), 6);
		var sealed = RedEnvelopeItem.seal(blank, gift, "新春快乐");
		helper.assertTrue(!RedEnvelopeItem.sealed(blank) && sealed.getCount() == 1
				&& !RedEnvelopeItem.accepts(sealed), "Envelope mutated its template or allowed nesting");
		var taken = RedEnvelopeItem.gift(sealed);
		helper.assertTrue(taken.is(ModItems.COPPER_COIN.get()) && taken.getCount() == 6, "Wrong envelope contents");
		taken.shrink(1);
		helper.assertTrue(RedEnvelopeItem.gift(sealed).getCount() == 6, "Gift aliases the sealed contents");
		for (var dish : List.of(ModBlocks.WHOLE_FISH.get(), ModBlocks.POON_CHOI.get(), ModBlocks.RICE_CAKE.get())) {
			var full = dish.defaultBlockState();
			helper.assertTrue(full.getValue(FeastBlock.SERVINGS) == 4 && Block.getDrops(full, level, pos, null).size() == 1,
					"Full platter must be recoverable");
			helper.assertTrue(Block.getDrops(full.setValue(FeastBlock.SERVINGS, 3), level, pos, null).isEmpty(),
					"A partly eaten dish must not yield a fresh one");
		}
		var stand = ModBlocks.GUZHENG_STAND.get().defaultBlockState();
		var fullStand = stand.setValue(GuzhengStandBlock.HAS_GUZHENG, true);
		helper.assertTrue(Block.getDrops(stand, level, pos, null).size() == 1 && Block.getDrops(fullStand, level, pos, null)
				.stream().filter(stack -> stack.is(ModItems.GUZHENG.get())).count() == 1, "Incorrect guzheng return");
		helper.assertTrue(new NianBeast(ModEntityTypes.NIAN_BEAST.get(), level).isAlive()
				&& new Caishen(ModEntityTypes.CAISHEN.get(), level).isAlive()
				&& new FestivalChild(ModEntityTypes.FESTIVAL_CHILD.get(), level).isAlive(), "Missing festival attributes");
		level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
		level.setBlockAndUpdate(pos, ModBlocks.GREEN_FUSE.get().defaultBlockState());
		var wire = (FuseWireBlockEntity) level.getBlockEntity(pos);
		helper.assertTrue(wire != null && wire.startBurningFromEdge(level, null, null) && wire.extinguish(level)
				&& !wire.isBurning() && !wire.extinguish(level), "Extinguishing a fuse must be idempotent");
		level.setBlockAndUpdate(pos, ModBlocks.FIRECRACKER_BIG_RED.get().defaultBlockState());
		helper.assertTrue(BigRedCrackerBlock.ignite(level, pos, null) && !BigRedCrackerBlock.ignite(level, pos, null),
				"Big Red was not lit exactly once");
		helper.assertTrue(Block.getDrops(level.getBlockState(pos), level, pos, null).isEmpty(), "Lit Big Red duplicated");
		helper.runAfterDelay(7, () -> helper.assertTrue(level.getBlockState(pos).getValue(BigRedCrackerBlock.SEGMENTS) == 3,
				"Big Red failed to consume the first segment"));
		helper.runAfterDelay(23, () -> {
			helper.assertTrue(level.isEmptyBlock(pos), "Big Red remained after four bursts");
			level.removeBlock(pos.below(), false);
			helper.succeed();
		});
	}

	@GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", batch = "festival")
	public static void festivalProgression(GameTestHelper helper) {
		// Forge reads the connection pipeline during login. The vanilla 1.20 helper leaves it null.
		var server = helper.getLevel().getServer();
		var player = new ServerPlayer(server, helper.getLevel(), new GameProfile(UUID.randomUUID(), "festival-test"));
		var connection = new Connection(PacketFlow.SERVERBOUND);
		var channel = new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection, player);
		ChainProgressChecks.verify(helper, player);
		var manager = helper.getLevel().getServer().getAdvancements();
		var finale = manager.getAdvancement(YearEcho.identifier("lantern_festival_finale"));
		var feast = YearEcho.identifier("reunion_dumpling_luck");
		helper.assertTrue(FestivalProgress.guidePage(player).equals("prepare"), "Unexpected starting page");
		var level = helper.getLevel();
		var dumpling = new ItemStack(ModItems.DUMPLING.get());
		dumpling.finishUsingItem(level, player);
		helper.assertTrue(!FestivalProgress.hasCompleted(player, feast), "Missing platter condition");
		var pos = helper.absolutePos(new BlockPos(0, 30, 0));
		level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
		var platter = ModBlocks.RICE_CAKE.get().defaultBlockState();
		level.setBlockAndUpdate(pos, platter);
		player.setPos(pos.east().getCenter());
		var hit = new BlockHitResult(pos.getCenter(), Direction.UP, pos, false);
		platter.use(level, player, InteractionHand.MAIN_HAND, hit);
		platter.use(level, player, InteractionHand.MAIN_HAND, hit);
		helper.assertTrue(level.getBlockState(pos).getValue(FeastBlock.SERVINGS) == 3, "A stale interaction consumed a second portion");
		level.removeBlock(pos, false);
		level.removeBlock(pos.below(), false);
		helper.assertTrue(FestivalProgress.hasCompleted(player, feast), "Reunion conditions did not combine");
		for (String path : List.of("watch_lantern", "solve_riddle", "eat_yuanxiao")) {
			if (path.equals("eat_yuanxiao")) new ItemStack(ModItems.YUANXIAO.get()).finishUsingItem(level, player);
			else FestivalProgress.trigger(player, path);
			helper.assertTrue(FestivalProgress.guidePage(player).equals("reunion"), "Finale failed for " + path);
			player.getAdvancements().revoke(finale, path);
			helper.assertTrue(!FestivalProgress.hasCompleted(player, finale.getId()), "Finale failed to reset");
		}
		server.getPlayerList().remove(player);
		channel.finishAndReleaseAll();
		helper.succeed();
	}

	@GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", batch = "festival")
	public static void lanternAndIncense(GameTestHelper helper) {
		var level = helper.getLevel();
		Player player = helper.makeMockSurvivalPlayer();
		var pos = helper.absolutePos(new BlockPos(0, 34, 0));
		var hand = InteractionHand.MAIN_HAND;
		player.setPos(pos.getCenter());
		level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
		level.removeBlock(pos.east(), false);
		for (var lantern : List.of(ModBlocks.RED_LANTERN.get(), ModBlocks.FESTIVAL_LANTERN.get())) {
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
		level.setBlockAndUpdate(pos, ModBlocks.INCENSE_BURNER.get().defaultBlockState());
		player.setItemInHand(hand, new ItemStack(ModItems.INCENSE.get(), 4));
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
		var incense = ModItems.INCENSE.get();
		player.setItemInHand(hand, new ItemStack(incense));
		player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TORCH));
		incense.use(level, player, hand);
		ItemStack litIncense = player.getItemInHand(hand).copy();
		helper.assertTrue(IncenseItem.isLit(litIncense) && !litIncense.isDamageableItem()
				&& !ModDataComponents.FUSE.has(litIncense), "Incense must have no burn timer or durability");
		player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(incense, 2));
		incense.use(level, player, InteractionHand.OFF_HAND);
		helper.assertTrue(IncenseItem.isLit(player.getOffhandItem()) && player.getOffhandItem().getCount() == 1
				&& IncenseItem.isLit(player.getItemInHand(hand)), "Incense failed to light one stick in the other hand");
		player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
		checkWorldIgnition(helper, player, litIncense, pos.above(4));
		checkClusters(helper, player, pos.above(14));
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
			for (var item : List.of(ModItems.FIRECRACKER_LARGE.get(), ModItems.FIRECRACKER_TWO_STAGE.get(),
					ModItems.FIRECRACKER_CHAIN.get(), ModItems.FIREWORK_TUBE_LARGE.get(),
					ModItems.FIREWORK_TUBE_NORMAL.get(), Items.FIREWORK_ROCKET)) {
				var prop = PropPlacement.createPreview(player, new ItemStack(item));
				prop.setPos(target.getCenter());
				helper.assertTrue(FuseIgnitionUtil.isTouchingFireHazard(level, prop), "Incense contact missed " + item);
			}
			checkIgnition(helper, player, target, litIncense);
			player.setItemInHand(hand, new ItemStack(incense));
		}
		helper.succeed();
	}

	private static void checkClusters(GameTestHelper helper, Player player, BlockPos origin) {
		var level = helper.getLevel();
		var hand = InteractionHand.MAIN_HAND;
		var support = origin.above();
		var hit = new BlockHitResult(support.getCenter(), Direction.DOWN, support, false);
		for (var cell : BlockPos.betweenClosed(origin.offset(-1, -2, -1), origin.offset(2, 0, 1))) {
			level.removeBlock(cell, false);
		}
		for (ClusterLantern lantern : List.of(ModBlocks.MEDIUM_RED_LANTERN.get(), ModBlocks.LARGE_RED_LANTERN.get(),
				ModBlocks.MEDIUM_FESTIVAL_LANTERN.get(), ModBlocks.LARGE_FESTIVAL_LANTERN.get())) {
			var stack = new ItemStack(lantern, 2);
			player.setItemInHand(hand, stack);
			var item = (BlockItem) stack.getItem();
			var corner = origin.offset(1, 1 - lantern.size, 1);
			var low = corner.offset(1 - lantern.size, 0, 1 - lantern.size);
			var high = origin.offset(1, 0, 1);
			level.setBlockAndUpdate(support, Blocks.STONE.defaultBlockState());
			level.setBlockAndUpdate(corner, Blocks.STONE.defaultBlockState());
			var blocked = new BlockPlaceContext(player, hand, stack, hit);
			helper.assertTrue(level.isEmptyBlock(origin) && level.getBlockState(corner).is(Blocks.STONE), "Invalid test space " + origin);
			helper.assertTrue(lantern.getStateForPlacement(blocked) == null, "Preview ignored obstruction " + lantern);
			item.place(blocked);
			helper.assertTrue(level.isEmptyBlock(origin), "Obstructed lantern placed " + level.getBlockState(origin));
			helper.assertTrue(stack.getCount() == 2, "Obstructed placement consumed item " + stack);
			level.removeBlock(corner, false);
			item.place(new BlockPlaceContext(player, hand, stack, hit));
			helper.assertTrue(stack.getCount() == 1 && level.getBlockEntity(origin) instanceof FestivalFixture.Display, "Missing cluster anchor");
			helper.assertTrue(IncenseItem.interact(level, corner, player, hand), "Corner switch failed");
			for (var cell : BlockPos.betweenClosed(low, high)) {
				var state = level.getBlockState(cell);
				helper.assertTrue(state.is(lantern) && lantern.anchor(cell, state).equals(origin) && FestivalFixture.light(state) == 15,
						"Incorrect lantern cell " + cell);
				helper.assertTrue((level.getBlockEntity(cell) != null) == origin.equals(cell), "Duplicate renderer host");
			}
			IncenseItem.interact(level, origin, player, hand);
			level.setBlockAndUpdate(corner.east(), Blocks.REDSTONE_BLOCK.defaultBlockState());
			helper.assertTrue(FestivalFixture.light(level.getBlockState(origin)) == 15, "Corner power missed");
			level.removeBlock(corner.east(), false);
			helper.assertTrue(FestivalFixture.light(level.getBlockState(low)) == 0, "Stale cluster power");
			level.destroyBlock(corner, true);
			for (var cell : BlockPos.betweenClosed(low, high)) helper.assertTrue(level.isEmptyBlock(cell), "Orphan part " + cell);
			var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(origin).inflate(4), drop -> drop.getItem().is(item));
			helper.assertTrue(drops.size() == 1 && drops.get(0).getItem().getCount() == 1, "Expected a single lantern drop");
			item.place(new BlockPlaceContext(player, hand, stack, hit));
			helper.assertTrue(level.getBlockState(corner).is(lantern), "Re-placement failed");
			level.removeBlock(support, false);
			for (var cell : BlockPos.betweenClosed(low, high)) helper.assertTrue(level.isEmptyBlock(cell), "Floating part " + cell);
		}
	}

	private static void checkWorldIgnition(GameTestHelper helper, Player player, ItemStack incense, BlockPos pos) {
		var level = helper.getLevel();
		var hand = InteractionHand.MAIN_HAND;
		level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
		var hit = new BlockHitResult(pos.getCenter(), Direction.UP, pos, false);
		for (var wire : List.of(ModBlocks.GREEN_FUSE.get(), ModBlocks.YELLOW_FUSE.get(), ModBlocks.RED_FUSE.get(), ModBlocks.WHITE_FUSE.get())) {
			level.setBlockAndUpdate(pos, wire.defaultBlockState());
			player.setItemInHand(hand, new ItemStack(ModItems.INCENSE.get()));
			level.getBlockState(pos).use(level, player, hand, hit);
			helper.assertTrue(!level.getBlockState(pos).getValue(BlockStateProperties.LIT), "Unlit incense started wire");
			player.setItemInHand(hand, incense);
			level.getBlockState(pos).use(level, player, hand, hit);
			helper.assertTrue(level.getBlockState(pos).getValue(BlockStateProperties.LIT), "Incense did not start " + wire);
			level.removeBlock(pos, false);
		}
		for (var item : List.of(ModItems.FIRECRACKER_NORMAL.get(), ModItems.FIRECRACKER_LARGE.get(), ModItems.FIREWORK_TUBE_NORMAL.get())) {
			var prop = PropPlacement.createPreview(player, new ItemStack(item));
			helper.assertTrue(prop != null, "Missing placed form " + item);
			prop.setPos(pos.getCenter());
			prop.interact(player, hand);
			boolean lit = prop instanceof ThrownFirecracker cracker ? cracker.isLit() : ((FireworkTubeEntity) prop).isIgnited();
			helper.assertTrue(lit, "Incense did not light placed " + item);
		}
		helper.assertTrue(IncenseItem.isLit(incense) && incense.getCount() == 1, "World interaction consumed incense");
	}

	private static void checkHeadArmor(GameTestHelper helper) {
		var position = helper.absolutePos(new BlockPos(0, 34, 0)).getCenter();
		var stand = new ArmorStand(helper.getLevel(), position.x, position.y, position.z);
		for (var item : List.of(ModItems.IRON_BASIN.get(), Items.BUCKET)) {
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
		for (var item : List.of(ModItems.FIRECRACKER_NORMAL.get(), ModItems.FIRECRACKER_MATCH.get())) {
			ItemStack stack = new ItemStack(item, 3);
			player.setItemInHand(hand, stack);
			helper.assertTrue(FuseIgnitionUtil.canIgnite(stack, incense), "Hand incense rejected " + item);
			helper.assertTrue(IncenseItem.interact(level, target, player, hand), "Placed incense rejected " + item);
			var fuse = FuseStackUtil.fuse(stack);
			int ticks = FirecrackerItem.isMatchCracker(stack) ? 20 : 100;
			helper.assertTrue(stack.getCount() == 3 && fuse != null && fuse.remaining(now) == ticks, "Stack ignition " + item);
		}
		for (var item : List.of(ModItems.FIRECRACKER_SNAP.get(), ModItems.FIRECRACKER_LARGE.get(), ModItems.FIREWORK_TUBE_LARGE.get(),
				ModItems.FIREWORK_TUBE_NORMAL.get(), ModItems.FIRECRACKER_TWO_STAGE.get(), Items.FIREWORK_ROCKET)) {
			ItemStack stack = new ItemStack(item);
			player.setItemInHand(hand, stack);
			helper.assertTrue(!FuseIgnitionUtil.canIgnite(stack, incense), "Hand incense accepted " + item);
			helper.assertTrue(!IncenseItem.interact(level, target, player, hand) && FuseStackUtil.fuse(stack) == null,
					"Placed incense accepted " + item);
		}
		var torch = new ItemStack(Items.TORCH);
		helper.assertTrue(!FuseIgnitionUtil.canIgnite(new ItemStack(ModItems.FIRECRACKER_SNAP.get()), torch), "Lit snap cracker");
		var sparkler = ModItems.FIREWORK_SPARKLER.get();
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

	@GameTest(templateNamespace = "minecraft", template = "bastion/mobs/empty", batch = "festival")
	public static void newPhysicalForms(GameTestHelper helper) {
		Player player = helper.makeMockSurvivalPlayer();
		var shooter = new ArmorStand(helper.getLevel(), 0, 0, 0);
		var release = helper.absolutePos(new BlockPos(0, 28, 0)).getCenter();
		var center = BlockPos.containing(release);
		for (var empty : BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(3, 2, 1))) {
			helper.getLevel().setBlockAndUpdate(empty, Blocks.AIR.defaultBlockState());
		}
		shooter.setPos(release);
		helper.assertTrue(helper.getLevel().addFreshEntity(shooter) && helper.getLevel().getEntity(shooter.getId()) == shooter,
				"Missing launch test entity");
		var thrown = (ThrownFirecracker) PropPlacement.createPreview(player, new ItemStack(ModItems.FIRECRACKER_NORMAL.get()));
		thrown.setPos(release.add(0, 0.8, 0));
		thrown.shootFromRotation(shooter, 0, 0, 0, 0.01F, 0);
		helper.assertTrue(thrown.ignoresLaunchContact(shooter) && !thrown.ignoresLaunchContact(player), "Incorrect launch exclusion");
		thrown.tick();
		helper.assertTrue(thrown.ignoresLaunchContact(shooter), "Throw collision enabled while overlapping: " + thrown.position() + " / " + release);
		thrown.setPos(release.add(2, 0.8, 0));
		thrown.tick();
		thrown.setPos(release.add(0, 0.8, 0));
		helper.assertTrue(!thrown.ignoresLaunchContact(shooter), "Return collision still suppressed");
		shooter.discard();
		checkSnapThrows(helper, player, release);
		checkHeadArmor(helper);
		FestivalInteractionChecks.verify(helper);
		checkBasinImpulse(helper, player, center);
		ItemStack lighter = new ItemStack(ModItems.LIGHTER.get());
		helper.assertTrue(!(lighter.getItem() instanceof BlockItem) && FuseIgnitionUtil.isIgniter(lighter), "Lighter is a tool only");
		ItemStack large = new ItemStack(ModItems.FIRECRACKER_LARGE.get());
		helper.assertTrue(!(large.getItem() instanceof FirecrackerItem) && PropPlacement.isPlaceable(large), "Large cracker throw path");
		var prop = (ThrownFirecracker) PropPlacement.createPreview(player, large);
		helper.assertTrue(prop.isLarge() && prop.getItem().is(large.getItem()), "Large cracker identity");
		helper.assertTrue(FirecrackerExplosion.DAMAGE_LARGE_CRACKER == 2 * FirecrackerExplosion.DAMAGE_STANDARD, "Damage ratio");
		ItemStack rocket = new ItemStack(Items.FIREWORK_ROCKET);
		helper.assertTrue(!PropPlacement.canPlace(player, rocket), "Normal vanilla rocket use intercepted");
		player.setShiftKeyDown(true);
		helper.assertTrue(PropPlacement.canPlace(player, rocket), "Sneak placement unavailable");
		var carrier = (FireworkTubeEntity) PropPlacement.createPreview(player, rocket);
		helper.assertTrue(carrier.isRocket() && carrier.getPickedResult(new EntityHitResult(carrier)).is(Items.FIREWORK_ROCKET), "Wrong rocket recovered");
		carrier.setPos(helper.absolutePos(new BlockPos(0, 32, 0)).getCenter());
		carrier.detonateNow(helper.getLevel(), null);
		helper.assertTrue(carrier.isRemoved(), "Vanilla burst left the carrier alive");
		var star = Fireworks.effect(FireworkRocketItem.Shape.STAR, IntList.of(0xFFE049), IntList.of(0xF03A31), true, true);
		var payload = new Fireworks(2, List.of(star));
		ModDataComponents.FIREWORKS.set(rocket, payload);
		var decorated = (FireworkTubeEntity) PropPlacement.createPreview(player, rocket);
		helper.assertTrue(payload.equals(decorated.getFireworks()), "Rocket lost flight duration or custom star");
		decorated.setPos(helper.absolutePos(new BlockPos(0, 60, 0)).getCenter());
		decorated.detonateNow(helper.getLevel(), null);
		helper.assertTrue(decorated.isRemoved(), "Custom star burst left the carrier alive");
		PotChecks.run(helper, helper.absolutePos(new BlockPos(0, 48, 0)));
		// Turning a mounted rocket towards the player can put it in the next chunk.
		PropPhysicsGameTests.inTickingArea(helper, new BlockPos(0, 40, 0), 3, 3, () -> {
			SalvoChecks.run(helper, player, center.above(12));
			helper.succeed();
		});
	}

	private static void checkSnapThrows(GameTestHelper helper, Player player, Vec3 origin) {
		var level = helper.getLevel();
		var snap = ModItems.FIRECRACKER_SNAP.get();
		var stack = new ItemStack(snap, 3);
		player.setPos(origin);
		player.setItemInHand(InteractionHand.MAIN_HAND, stack);
		for (int remaining = 2; remaining >= 1; remaining--) {
			snap.use(level, player, InteractionHand.MAIN_HAND);
			helper.assertTrue(!player.getCooldowns().isOnCooldown(snap), "Snap cracker added a cooldown");
			helper.assertTrue(stack.getCount() == remaining, "Snap cracker consumption");
		}
		var projectiles = level.getEntitiesOfClass(ThrownSnapCracker.class, new AABB(BlockPos.containing(origin)).inflate(3),
				projectile -> projectile.getOwner() == player);
		helper.assertTrue(projectiles.size() == 2, "Consecutive snap throws failed");
		for (var projectile : projectiles) {
			helper.assertTrue(Math.abs(projectile.getDeltaMovement().length() - 1.5) < 0.06, "Snap cracker launch speed");
			projectile.discard();
		}
		player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
	}

	private static void checkBasinImpulse(GameTestHelper helper, Player player, BlockPos center) {
		for (var item : List.of(ModItems.IRON_BASIN.get(), Items.BUCKET)) {
			var stack = new ItemStack(item);
			var origin = center.getCenter();
			var open = launchBasin(player, stack, origin);
			helper.assertTrue(open.y > 3 * open.horizontalDistance(), "Impulse from underneath should lift the basin");
			for (var side : Direction.Plane.HORIZONTAL) {
				helper.getLevel().setBlockAndUpdate(center.relative(side), Blocks.STONE.defaultBlockState());
			}
			var enclosed = launchBasin(player, stack, origin);
			helper.assertTrue(enclosed.y > open.y, "Surrounding walls did not increase lift");
			for (var side : Direction.Plane.HORIZONTAL) {
				helper.getLevel().removeBlock(center.relative(side), false);
			}
		}
	}

	private static Vec3 launchBasin(Player player, ItemStack stack, Vec3 origin) {
		var basin = (FlyingBasinEntity) PropPlacement.createPreview(player, stack);
		basin.setPos(origin.add(0, 0.5, 0));
		basin.launchFromBlast(origin, null, 3.0F);
		return basin.getDeltaMovement();
	}
}
