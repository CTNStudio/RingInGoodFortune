package top.ctnstudio.yearecho.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.common.IOUtilities;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.blockentity.firecracker.FirecrackerBlockEntity;
import top.ctnstudio.yearecho.common.blockentity.firecracker.FuseWireBlockEntity;
import top.ctnstudio.yearecho.common.entity.projectile.firecracker.ThrownFirecracker;
import top.ctnstudio.yearecho.common.gameplay.festival.FestivalProgress;
import top.ctnstudio.yearecho.common.gameplay.firecracker.fuse.FuseState;
import top.ctnstudio.yearecho.network.clientbound.FirecrackerBurstPayload.Style;
import top.ctnstudio.yearecho.registry.YearEchoBlocks;
import top.ctnstudio.yearecho.registry.YearEchoDataComponents;
import top.ctnstudio.yearecho.registry.YearEchoEntityTypes;
import top.ctnstudio.yearecho.registry.YearEchoItems;
import top.ctnstudio.yearecho.server.firecracker.FirecrackerExplosion;
import top.ctnstudio.yearecho.server.firecracker.PyroProgress;
import top.ctnstudio.yearecho.util.server.firecracker.FuseStackUtil;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.UUID;

final class ChainProgressChecks {
	static void verify(GameTestHelper helper, ServerPlayer player) {
		ServerLevel level = helper.getLevel();
		var storage = level.getDataStorage();
		var original = PyroProgress.get(storage);
		storage.set(PyroProgress.DATA_KEY, new PyroProgress());
		BlockPos pos = helper.absolutePos(new BlockPos(0, 48, 0));
		try {
			wireAndBursts(helper, player, pos);
			ordinaryChain(helper, pos);
			containers(helper, player, pos);
		} finally {
			storage.set(PyroProgress.DATA_KEY, original);
			level.removeBlock(pos, false);
			level.removeBlock(pos.below(), false);
		}
	}

	private static void wireAndBursts(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
		ServerLevel level = helper.getLevel();
		UUID owner = player.getUUID();
		level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
		level.setBlockAndUpdate(pos, YearEchoBlocks.GREEN_FUSE.get().defaultBlockState());
		var wire = (FuseWireBlockEntity) level.getBlockEntity(pos);
		helper.assertTrue(wire != null && wire.startBurningFromEdge(level, null, owner), "Wire failed to light");
		// Forward the active branch through 31 steps; keep only its live endpoint at the save boundary.
		for (int i = 1; i < 31; i++) {
			PyroProgress.advanceWire(level, pos, owner, () -> PyroProgress.startWire(level, pos, owner));
		}
		var first = FuseState.ignite(level, owner);
		var second = FuseState.ignite(level, owner);
		PyroProgress.advanceWire(level, pos, owner, () -> {
			PyroProgress.fuseLit(level, first);
			PyroProgress.fuseLit(level, second);
		});
		reload(level);
		PyroProgress.fuseLit(level, first);
		helper.assertTrue(!done(player, "fuse_chain"), "A restored fuse was counted twice");
		PyroProgress.advanceWire(level, pos, owner, () -> PyroProgress.startWire(level, pos, owner));
		PyroProgress.advanceWire(level, pos, owner, () -> PyroProgress.redLit(level, pos, owner));
		helper.assertTrue(done(player, "fuse_chain"), "Wire activation count lost on reload");
		PyroProgress.redPop(level, pos, false);
		helper.assertTrue(done(player, "long_fuse_32"), "Wire length lost on reload");
		for (int i = 1; i <= 21; i++) {
			BlockPos next = pos.above(i);
			PyroProgress.advanceWire(level, pos, owner, () -> PyroProgress.redLit(level, next, owner));
			PyroProgress.redPop(level, next, true);
		}
		settle(level, first, null);
		settle(level, second, null);
		reload(level);
		helper.assertTrue(owner.equals(PyroProgress.redPop(level, pos, true)), "String owner lost on reload");
		PyroProgress.redLit(level, pos.above(), owner);
		PyroProgress.redPop(level, pos.above(), true);
		helper.assertTrue(!done(player, "chain_25_bursts"), "Duplicate pop or unrelated ignition counted");
		PyroProgress.advanceWire(level, pos, owner, () -> PyroProgress.redLit(level, pos.above(), owner));
		PyroProgress.redPop(level, pos.above(), true);
		helper.assertTrue(done(player, "chain_25_bursts"), "Shared chain did not reach burst 25");
		wire.extinguish(level);
	}

	private static void settle(ServerLevel level, FuseState fuse, BlockPos container) {
		PyroProgress.settle(level, fuse, true, container, () -> PyroProgress.stringPop(level, null, fuse.owner()));
	}

	private static void ordinaryChain(GameTestHelper helper, BlockPos pos) {
		ServerLevel level = helper.getLevel();
		long now = FuseState.now(level);
		level.setBlockAndUpdate(pos, YearEchoBlocks.FIRECRACKER_NORMAL.get().defaultBlockState());
		var block = (FirecrackerBlockEntity) level.getBlockEntity(pos);
		var thrown = new ThrownFirecracker(YearEchoEntityTypes.FIRECRACKER_NORMAL.get(), level);
		thrown.setPos(pos.east(2).getCenter());
		helper.assertTrue(level.addFreshEntity(thrown), "Missing chain target");
		try {
			var center = pos.east().getCenter();
			FirecrackerExplosion.burst(level, center, null, null);
			var placed = block.itemFuse(level);
			var projectile = FuseStackUtil.explosiveFuse(thrown.getItem());
			helper.assertTrue(placed != null && projectile != null && placed.remaining(now) == 1 && projectile.remaining(now) == 1
					&& FirecrackerExplosion.ordinaryStyle(placed) == Style.INSTANT
					&& FirecrackerExplosion.ordinaryStyle(projectile) == Style.INSTANT, "Unlit targets need one instant burst");
			FirecrackerExplosion.burst(level, center, null, null);
			helper.assertTrue(placed.equals(block.itemFuse(level)) && projectile.equals(FuseStackUtil.explosiveFuse(thrown.getItem())),
					"Repeated explosion replaced a pending fuse");

			var lastTick = FuseState.igniteAt(now - 99, null, 100);
			block.startFuse(level, lastTick);
			var lit = new ItemStack(YearEchoItems.FIRECRACKER_NORMAL.get());
			lit.set(YearEchoDataComponents.FUSE.get(), FuseState.ignite(level, null));
			thrown.setItem(lit);
			FirecrackerExplosion.burst(level, center, null, null);
			var accelerated = FuseStackUtil.explosiveFuse(thrown.getItem());
			helper.assertTrue(lastTick.id().equals(block.itemFuse(level).id()) && accelerated.remaining(now) == 1
					&& FirecrackerExplosion.ordinaryStyle(block.itemFuse(level)) == Style.STANDARD
					&& FirecrackerExplosion.ordinaryStyle(accelerated) == Style.STANDARD, "Already lit targets lost standard burst");
		} finally {
			thrown.discard();
		}
	}

	private static void containers(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
		ServerLevel level = helper.getLevel();
		level.setBlockAndUpdate(pos, Blocks.BARREL.defaultBlockState());
		var barrel = (BarrelBlockEntity) level.getBlockEntity(pos);
		for (int slot = 0; slot < 4; slot++) barrel.setItem(slot, new ItemStack(YearEchoItems.FIRECRACKER_NORMAL.get()));
		FirecrackerExplosion.burst(level, pos.getCenter(), null, player.getUUID());
		FuseState[] fuses = new FuseState[4];
		for (int slot = 0; slot < fuses.length; slot++) {
			fuses[slot] = FuseStackUtil.explosiveFuse(barrel.removeItemNoUpdate(slot));
			helper.assertTrue(FirecrackerExplosion.ordinaryStyle(fuses[slot]) == Style.INSTANT, "Explosion failed to ignite the barrel");
		}
		settle(level, fuses[0], pos);
		settle(level, fuses[1], pos.east());
		reload(level);
		settle(level, fuses[2], pos);
		helper.assertTrue(!done(player, "chain_container_blast"), "Same container counted twice");
		settle(level, fuses[3], pos.west());
		helper.assertTrue(done(player, "chain_container_blast"), "Distinct container count lost on reload");
	}

	private static boolean done(ServerPlayer player, String name) {
		return FestivalProgress.hasCompleted(player, YearEcho.id(name));
	}

	private static void reload(ServerLevel level) {
		var server = level.getServer();
		var live = level.getDataStorage();
		var progress = PyroProgress.get(live);
		if (!progress.isDirty()) throw new AssertionError("Progress changes must schedule a save");
		try {
			var path = Files.createTempDirectory(server.getWorldPath(LevelResource.ROOT), "chain-test-");
			var output = new DimensionDataStorage(path.toFile(), server.getFixerUpper(), level.registryAccess());
			output.set(PyroProgress.DATA_KEY, progress);
			output.save();
			// NeoForge 21.1 queues SavedData writes even for a standalone storage.
			IOUtilities.waitUntilIOWorkerComplete();
			var input = new DimensionDataStorage(path.toFile(), server.getFixerUpper(), level.registryAccess());
			live.set(PyroProgress.DATA_KEY, PyroProgress.get(input));
		} catch (IOException error) {
			throw new UncheckedIOException(error);
		}
	}
}
