package top.ctnstudio.yearecho.gametest;

import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.network.chat.Component;
import top.ctnstudio.yearecho.registry.YearEchoDataComponents;
import net.minecraft.resources.ResourceLocation;
import top.ctnstudio.yearecho.YearEcho;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.Fireworks;
import org.joml.Vector3f;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import top.ctnstudio.yearecho.api.firework.BloomPattern;
import top.ctnstudio.yearecho.api.firework.FireworkProgram;
import top.ctnstudio.yearecho.api.firework.FireworkProgram.Shot;
import top.ctnstudio.yearecho.common.entity.firework.FireworkTubeEntity;
import top.ctnstudio.yearecho.common.entity.firework.FirecrackerChainEntity;
import top.ctnstudio.yearecho.common.entity.firework.FireworkCarrierEntity;
import top.ctnstudio.yearecho.common.entity.firework.LargeFireworkTubeEntity;
import top.ctnstudio.yearecho.common.firework.ShowBlock;
import top.ctnstudio.yearecho.common.firework.ShowEditing;
import top.ctnstudio.yearecho.common.firework.ShowItems;
import top.ctnstudio.yearecho.common.gameplay.placement.PropPlacement;
import top.ctnstudio.yearecho.registry.YearEchoBlocks;
import top.ctnstudio.yearecho.registry.YearEchoItems;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;

final class SalvoChecks {
	private static void checkLegacySalvo(GameTestHelper helper, Player player, BlockPos pos, int interval) {
		var level = helper.getLevel();
		var stack = new ItemStack(YearEchoItems.FIREWORK_TUBE_NORMAL.get());
		var tube = (FireworkTubeEntity) PropPlacement.create(level, stack, player);
		tube.setPos(pos.getCenter());
		tube.ignite(null);
		var legacy = tube.saveWithoutId(new CompoundTag());
		legacy.remove("ShowLoad");
		legacy.remove("Ignited");
		legacy.putInt("ShowFired", 1);
		legacy.putInt("FuseTicks", 0);
		if (interval != 20) {
			legacy.putString("ShowProgram", new FireworkProgram(3, interval, Collections.nCopies(4, Shot.festival())).encode());
		}
		tube.load(legacy);
		for (int tick = 1; tick <= 3 * interval; tick++) {
			tube.tick();
			var rockets = level.getEntitiesOfClass(FireworkRocketEntity.class, new AABB(pos).inflate(3));
			helper.assertTrue(rockets.size() == (tick % interval == 0 ? 1 : 0), "Legacy interval " + interval + " at " + tick);
			for (var rocket : rockets) rocket.discard();
			if (tick == interval + 2) tube.load(tube.saveWithoutId(new CompoundTag()));
		}
		helper.assertTrue(tube.isSpentTube(), "Legacy salvo did not finish");
	}

	static void run(GameTestHelper helper, Player player, BlockPos pos) {
		var level = helper.getLevel();
		var chain = (FirecrackerChainEntity) PropPlacement.create(level,
				new ItemStack(YearEchoItems.FIRECRACKER_CHAIN.get()), player);
		chain.setPos(pos.getCenter());
		var box = chain.localContactBounds();
		helper.assertTrue(box.getXsize() == 0.5 && box.getYsize() == 1 && box.getZsize() == 0.5,
				"Incorrect chain collision box");
		var target = new ArmorStand(level, pos.getX() + 1.5, pos.getY() + 0.5, pos.getZ() + 0.5);
		target.setNoGravity(true);
		helper.assertTrue(level.addFreshEntity(target), "Could not add chain knockback target");
		float health = target.getHealth();
		chain.ignite(level, player.getUUID());
		for (int tick = 1; tick <= 48; tick++) {
			chain.tick();
			if (tick == 2) {
				var motion = target.getDeltaMovement();
				helper.assertTrue(motion.x > 0 && motion.length() < 0.1, "Expected a small outward chain push");
				helper.assertTrue(target.getHealth() == health, "Chain caused damage");
				target.discard();
			}
			helper.assertTrue(chain.getPoppedCount() == tick / 2 && chain.isRemoved() == (tick == 48),
					"Unexpected chain progress at tick " + tick);
		}
		var recipes = level.getServer().getRecipeManager();
		for (String name : List.of("firework_rocket", "firework_rocket_simple", "firework_star", "firework_star_fade")) {
			helper.assertTrue(recipes.byKey(ResourceLocation.withDefaultNamespace(name)).isPresent(), "Missing vanilla recipe: " + name);
		}
		helper.assertTrue(recipes.byKey(YearEcho.id("firework_inheritance")).isEmpty(), "Legacy tube assembly is still registered");

		for (BlockPos cell : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(2, 3, 1))) {
			level.setBlockAndUpdate(cell, Blocks.AIR.defaultBlockState());
		}
		player.setShiftKeyDown(false);
		player.setPos(pos.getCenter().add(2, 0, 0));
		for (var shape : FireworkProgram.Shape.values()) {
			var shot = new Shot(shape, 0x123456, 0xffa040, 0x111111, true, true, 3, 20, 12, 64, 30,
					FireworkProgram.Trigger.TIMER, FireworkProgram.Action.BLOOM, -1L);
			var standard = new Shot(shape, 0xffffff, 0xffff00, -1, false, false, 1, 10, 10, 96, 40,
					FireworkProgram.Trigger.TIMER, FireworkProgram.Action.BLOOM, 0L);
			helper.assertTrue(standard.usesVanillaBloom() == (shape.ordinal() < 5) && !shot.usesVanillaBloom(), "Wrong bloom route: " + shape);
			for (int point = 0; point < BloomPattern.pointCount(standard); point++) {
				helper.assertTrue(Double.isFinite(BloomPattern.point(standard, point, 0.8).lengthSqr()), "Invalid preview: " + shape);
			}
			var test = new FireworkProgram(10, 5, Collections.nCopies(8, shot));
			helper.assertTrue(FireworkProgram.decode(test.encode()).shot(7).equals(shot), "Shot round trip " + shape);
			for (int index = 0; index < shot.density(); index++) {
				helper.assertTrue(Double.isFinite(BloomPattern.point(shot, index, 0.75).lengthSqr()), "Invalid bloom " + shape);
			}
		}
		helper.assertTrue(FireworkProgram.decode("v1;1;0;" + Shot.festival().encode()) == null, "Invalid interval accepted");
		helper.assertTrue(FireworkProgram.DEFAULT_INTERVAL == 20, "Expected one second between shots");
		checkLegacySalvo(helper, player, pos, 20);
		checkLegacySalvo(helper, player, pos, 5);
		for (var item : List.of(YearEchoItems.FIREWORK_TUBE_NORMAL.get(), YearEchoItems.FIREWORK_TUBE_LARGE.get(), YearEchoItems.FIREWORK_TUBE_LONG.get())) {
			var stack = new ItemStack(item);
			int count = stack.is(YearEchoItems.FIREWORK_TUBE_LARGE.get()) ? 8 : stack.is(YearEchoItems.FIREWORK_TUBE_LONG.get()) ? 6 : 4;
			helper.assertTrue(ShowItems.count(stack) == count, "Bad capacity");
			var tube = (FireworkCarrierEntity)PropPlacement.create(level, stack, player);
			tube.setPos(pos.getCenter());
			if (tube instanceof FireworkTubeEntity normal) normal.ignite(null);
			if (tube instanceof LargeFireworkTubeEntity large) large.ignite(null);
			int fuse = tube.getFuseTicks();
			int seen = 0;
			var ports = new HashSet<Vec3>();
			for (int tick = 1; tick <= fuse + (count - 1) * FireworkProgram.DEFAULT_INTERVAL; tick++) {
				tube.tick();
				var spawned = level.getEntitiesOfClass(FireworkRocketEntity.class, new AABB(pos).inflate(3));
				int expected = tick >= fuse && (tick - fuse) % FireworkProgram.DEFAULT_INTERVAL == 0 ? 1 : 0;
				helper.assertTrue(spawned.size() == expected, "Wrong volley at tick " + tick + " for " + item);
				for (var rocket : spawned) {
					helper.assertTrue(ports.add(rocket.position()), "Repeated launch position at shot " + seen);
					helper.assertTrue(rocket.getItem().has(YearEchoDataComponents.TUBE_LAUNCH.get()), "Missing tube-only launch marker");
					var colors = ShowItems.initial(rocket.getItem());
					helper.assertTrue(colors.primary() == FireworkProgram.RED && colors.secondary() == FireworkProgram.GOLD, "Default colors lost");
					rocket.discard();
					seen++;
				}
				helper.assertTrue(tube.position().distanceToSqr(pos.getCenter()) < 0.001, "Ground tube moved");
				if (tick == fuse + 2) {
					var restored = (FireworkCarrierEntity)PropPlacement.create(level, stack, player);
					restored.load(tube.saveWithoutId(new CompoundTag()));
					tube = restored;
				}
			}
			helper.assertTrue(seen == count && !tube.isRemoved() && !tube.isIgnited()
					&& ShowItems.isSpentTube(tube.recoveryStack()), "Expected a spent tube after the last shot");
			var empty = (FireworkCarrierEntity) PropPlacement.create(level, stack, player);
			empty.load(tube.saveWithoutId(new CompoundTag()));
			empty.armChainFuse(level, player.getUUID(), 0);
			helper.assertTrue(empty.isSpentTube() && !empty.isIgnited() && ShowItems.progress(empty.recoveryStack()) == count,
					"Spent tube lost its state on reload or chain ignition");
		}
		level.setBlockAndUpdate(pos, YearEchoBlocks.FIREWORK_WORKBENCH.get().defaultBlockState());
		var rocket = new ItemStack(Items.FIREWORK_ROCKET);
		var firstStar = ShowItems.effects(Shot.festival()).explosions().get(0);
		var stars = new Fireworks(3, List.of(firstStar, firstStar));
		rocket.set(DataComponents.FIREWORKS, stars);
		player.setItemInHand(InteractionHand.MAIN_HAND, rocket);
		String data = new FireworkProgram(3, 5, List.of(Shot.festival())).encode();
		ShowEditing.save(player, pos, ShowEditing.revision(rocket) + 1, data);
		helper.assertTrue(ShowItems.data(rocket).isEmpty(), "Stale edit accepted");
		ShowEditing.save(player, pos, ShowEditing.revision(rocket), data);
		helper.assertTrue(ShowItems.data(rocket).equals(data), "Workbench didn't apply");
		helper.assertTrue(ShowItems.inherited(rocket).explosions().size() == 2, "Workbench removed second star");
		for (var item : List.of(Items.FIREWORK_ROCKET, YearEchoItems.FIREWORK_TUBE_NORMAL.get(), YearEchoItems.FIREWORK_TUBE_LARGE.get(), YearEchoItems.FIREWORK_TUBE_LONG.get())) {
			var stack = new ItemStack(item, 2);
			stack.set(DataComponents.CUSTOM_NAME, Component.literal("Sample"));
			stack.set(DataComponents.FIREWORKS, stars);
			ShowItems.apply(stack, new FireworkProgram(3, 5, Collections.nCopies(ShowItems.count(stack), Shot.festival())));
			if (item != Items.FIREWORK_ROCKET) ShowItems.progress(stack, 2);
			var original = (FireworkCarrierEntity)PropPlacement.create(level, stack, player);
			original.setWaterproof(true);
			var restored = (FireworkCarrierEntity)PropPlacement.create(level, new ItemStack(item), player);
			restored.load(original.saveWithoutId(new CompoundTag()));
			var remote = (FireworkCarrierEntity)PropPlacement.create(level, new ItemStack(item), player);
			remote.getEntityData().assignValues(restored.getEntityData().getNonDefaultValues());
			var picked = remote.getPickedResult(new EntityHitResult(remote));
			helper.assertTrue(picked != null && picked.getCount() == 1 && ItemStack.isSameItemSameComponents(picked, original.recoveryStack())
					&& ShowItems.inherited(picked).explosions().size() == 2 && ShowItems.progress(picked) == ShowItems.progress(stack)
					&& picked.getHoverName().getString().equals("Sample") && ShowItems.data(picked).equals(ShowItems.data(stack)),
					"Synced pick differs from recovered item: " + item);
			restored.setWaterproof(false);
			helper.assertTrue(ItemStack.isSameItemSameComponents(stack, restored.recoveryStack()), "Stale coating in recovered stack");
		}
		level.setBlockAndUpdate(pos, YearEchoBlocks.FIREWORK_RACK.get().defaultBlockState());
		ShowBlock.interact(level, pos, player, InteractionHand.MAIN_HAND);
		var mounted = level.getEntitiesOfClass(FireworkCarrierEntity.class, new AABB(pos).inflate(2), holder -> holder.onRack(pos));
		helper.assertTrue(mounted.size() == 1 && rocket.isEmpty(), "Rack did not load: " + mounted.size() + " / " + rocket + " / " + level.getBlockState(pos.above()));
		var holder = mounted.get(0);
		player.setShiftKeyDown(true);
		ShowBlock.interact(level, pos, player, InteractionHand.MAIN_HAND);
		helper.assertTrue(holder.getPhysicsRotation(1.0F).transformUnitPositiveY(new Vector3f()).x > 0.4F, "Rack did not turn");
		player.setShiftKeyDown(false);
		ShowBlock.interact(level, pos, player, InteractionHand.MAIN_HAND);
		int recovered = 0;
		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
			if (ShowItems.data(player.getInventory().getItem(slot)).equals(data)) recovered++;
		}
		helper.assertTrue(holder.isRemoved() && recovered == 1, "Rack did not return a single configured rocket");
		var standalone = (FireworkTubeEntity)PropPlacement.create(level, holder.recoveryStack(), player);
		standalone.mount(pos, new Vec3(0, 1, 0));
		standalone.ignite(null);
		int fuseTicks = standalone.getFuseTicks();
		for (int tick = 0; tick < fuseTicks; tick++) standalone.tick();
		helper.assertTrue(!standalone.isRemoved() && !standalone.mounted() && !standalone.isSalvo()
				&& standalone.getDeltaMovement().y > 0.9, "Programmed rocket did not detach and launch");
		helper.assertTrue(level.getEntitiesOfClass(FireworkRocketEntity.class, new AABB(pos).inflate(3)).isEmpty(),
				"Physical rocket spawned a second projectile");
		standalone.tick();
		helper.assertTrue(standalone.getFlightTicks() == 1 && standalone.getY() > pos.getY() + 1, "Physical rocket did not fly");
		standalone.discard();
		var hand = InteractionHand.MAIN_HAND;
		var candle = YearEchoItems.FIREWORK_TUBE_LONG.get();
		ItemStack handheld = new ItemStack(candle);
		player.setItemInHand(hand, handheld);
		player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
		candle.use(level, player, hand);
		helper.assertTrue(!player.isUsingItem(), "Handheld started without an igniter");
		player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.FIRE_CHARGE, 2));
		for (int round = 0; round < 2; round++) {
			candle.use(level, player, hand);
			helper.assertTrue(player.isUsingItem() && player.getUsedItemHand() == hand, "Offhand ignition failed");
			for (int tick = 0; tick <= 56; tick++) {
				candle.onUseTick(level, player, handheld, 72000 - tick);
				int expected = tick < 16 ? 0 : 1 + (tick - 16) / 20;
				helper.assertTrue(ShowItems.progress(handheld) == round * 3 + expected, "Handheld timing at " + tick);
			}
			helper.assertTrue(player.getOffhandItem().getCount() == 1 - round, "Expected one fire charge per ignition");
			player.stopUsingItem();
			var rockets = level.getEntitiesOfClass(FireworkRocketEntity.class, new AABB(pos).inflate(5));
			helper.assertTrue(rockets.size() == 3, "Handheld fired wrong number of shots");
			for (var launch : rockets) launch.discard();
			if (round == 0) helper.assertTrue(ShowItems.progress(handheld) == 3, "Handheld lost remaining shots");
		}
		helper.assertTrue(ShowItems.isSpentTube(player.getItemInHand(hand)), "Missing spent handheld tube");
		player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.FIRE_CHARGE));
		candle.use(level, player, hand);
		helper.assertTrue(!player.isUsingItem() && player.getOffhandItem().getCount() == 1, "Spent tube used an igniter");
		player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
		player.setItemInHand(hand, new ItemStack(YearEchoItems.FIREWORK_TUBE_LARGE.get()));
		ShowBlock.interact(level, pos, player, hand);
		var large = level.getEntitiesOfClass(LargeFireworkTubeEntity.class, new AABB(pos).inflate(3)).get(0);
		helper.assertTrue(!player.startRiding(large), "Large tube still rideable");
		level.setBlockAndUpdate(pos.below(), Blocks.REDSTONE_BLOCK.defaultBlockState());
		large.tick();
		helper.assertTrue(large.isIgnited() && large.carriedBasin() == null, "Rack redstone did not start the salvo");
		int remaining = large.getFuseTicks() + 7 * FireworkProgram.DEFAULT_INTERVAL + 5;
		for (int tick = 0; tick < remaining; tick++) large.tick();
		helper.assertTrue(large.onRack(pos) && !large.isRemoved() && !large.isIgnited() && large.isSpentTube(),
				"Powered rack did not retain an empty tube");
		var launches = level.getEntitiesOfClass(FireworkRocketEntity.class, new AABB(pos).inflate(5));
		helper.assertTrue(launches.size() == 8, "Powered rack repeated the salvo");
		for (var launch : launches) launch.discard();
		ShowBlock.interact(level, pos, player, hand);
		boolean foundEmpty = false;
		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
			ItemStack recoveredTube = player.getInventory().getItem(slot);
			if (ShowItems.progress(recoveredTube) == 8) foundEmpty = true;
		}
		helper.assertTrue(large.isRemoved() && foundEmpty, "Unloading the rack lost the spent tube");
		level.setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
		level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
	}
}
