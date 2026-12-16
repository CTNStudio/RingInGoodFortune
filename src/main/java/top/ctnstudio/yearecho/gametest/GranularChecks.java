package top.ctnstudio.yearecho.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainSnapshot;
import top.ctnstudio.yearecho.common.gameplay.granular.RegionLedger;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.phys.Vec3;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainMessage;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainCell;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainClear;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainTool;
import top.ctnstudio.yearecho.common.gameplay.granular.SweepArea;
import top.ctnstudio.yearecho.common.gameplay.granular.SweepPath;
import top.ctnstudio.yearecho.registry.YearEchoItems;
import net.minecraft.world.item.context.UseOnContext;
import top.ctnstudio.yearecho.common.entity.firecracker.FlyingBasinEntity;
import top.ctnstudio.yearecho.common.entity.granular.GranularPile;
import top.ctnstudio.yearecho.registry.YearEchoEntityTypes;

import java.util.List;

@GameTestHolder()
@PrefixGameTestTemplate(false)
public final class GranularChecks {
	@GameTest(template = "bastion/mobs/empty", batch = "granular", timeoutTicks = 160)
	public static void granularBasins(GameTestHelper helper) {
		if (Boolean.getBoolean("yearecho.granularLoad")) {
			PropPhysicsGameTests.inTickingArea(helper, new BlockPos(0, 66, 0), 16, 16, () -> GranularLoad.run(helper));
			return;
		}
		PropPhysicsGameTests.inTickingArea(helper, new BlockPos(0, 44, 0), 6, 6, () -> exercise(helper));
	}

	private static void exercise(GameTestHelper helper) {
		var world = helper.getLevel();
		var player = helper.makeMockPlayer(GameType.SURVIVAL);
		var origin = helper.absolutePos(new BlockPos(0,44,0));
		var hand = InteractionHand.MAIN_HAND;
		player.setPos(origin.north(2).getCenter());
		world.setBlockAndUpdate(origin.below(), Blocks.STONE.defaultBlockState());
		var hit = new BlockHitResult(origin.getBottomCenter(),Direction.UP,origin.below(),false);
		var snowball = new Snowball(world, player);
		var wallHit = new BlockHitResult(origin.getCenter(), Direction.WEST, origin, false);
		var burst = GrainMessage.snowImpactAction(snowball, wallHit);
		helper.assertTrue(burst != null && burst.kind() == GrainMessage.SNOW_IMPACT && burst.extra() > 0
				&& burst.direction().equals(new Vec3(-1, 0, 0)) && Block.stateById(burst.value()).is(Blocks.SNOW_BLOCK), "Snowball impact");
		snowball.setItem(new ItemStack(YearEchoItems.SKY_MONKEY.get()));
		helper.assertTrue(GrainMessage.snowImpactAction(snowball, wallHit) == null, "Custom projectile scattered snow");
		var wallSnow = new GrainSnapshot(List.of(new GrainSnapshot.Bin(2 << 26, Blocks.SNOW_BLOCK.defaultBlockState(), 18)));
		helper.assertTrue(wallSnow.equals(GrainSnapshot.load(wallSnow.save(), false)), "Wall normal lost on reload");
		var shovel = new ItemStack(YearEchoItems.GRAIN_SHOVEL.get());
		var powder = new ItemStack(Items.BLUE_CONCRETE_POWDER, 2);
		player.setItemInHand(hand,shovel);
		player.setItemInHand(InteractionHand.OFF_HAND,powder);
		GrainTool.configure(shovel, 10);
		GrainTool.configure(shovel, 99);
		helper.assertTrue(GrainTool.amount(shovel)==176,"Unsafe configuration");
		helper.assertTrue(GrainTool.output(player.getOffhandItem()).is(Blocks.BLUE_CONCRETE_POWDER), "Offhand powder lost its color");
		for (var item : List.of(Items.GRAVEL, Items.SAND, Items.SNOW_BLOCK, Items.RED_SAND, Items.WHITE_CONCRETE_POWDER)) {
			var sample = new ItemStack(item);
			helper.assertTrue(GrainTool.output(sample).is(Block.byItem(item)), "Offhand sample " + item);
		}
		helper.assertTrue(GrainTool.output(new ItemStack(Items.SNOW)).is(Blocks.SNOW_BLOCK)
				&& GrainTool.output(new ItemStack(Items.POWDER_SNOW_BUCKET)).is(Blocks.POWDER_SNOW)
				&& GrainTool.isPowder(Blocks.POWDER_SNOW.defaultBlockState())
				&& GrainTool.isSnow(Blocks.POWDER_SNOW.defaultBlockState()), "Snow samples");
		helper.assertTrue(GrainTool.output(ItemStack.EMPTY).isAir()
				&& GrainTool.output(new ItemStack(Items.STONE)).isAir()
				&& GrainTool.output(new ItemStack(Items.SUSPICIOUS_SAND)).isAir(), "Invalid sample changed selection");
		shovel.useOn(new UseOnContext(player,hand,hit));
		player.stopUsingItem();
		helper.assertTrue(powder.getCount()==2 && world.isEmptyBlock(origin),"Shovel consumed blocks or created a deposit");
		player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
		helper.assertTrue(!shovel.useOn(new UseOnContext(player, hand, hit)).consumesAction() && !player.isUsingItem(),
				"Empty offhand reused the last sample");
		var cargo = new GrainSnapshot(List.of(new GrainSnapshot.Bin(0, Blocks.SNOW_BLOCK.defaultBlockState(), 24),
				new GrainSnapshot.Bin(1, Blocks.BLUE_CONCRETE_POWDER.defaultBlockState(), 15),
				new GrainSnapshot.Bin(2, Blocks.SNOW_BLOCK.defaultBlockState(), 11),
				new GrainSnapshot.Bin(3, Blocks.AIR.defaultBlockState(), 5)));
		helper.assertTrue(GrainSnapshot.load(cargo.save(), true).equals(cargo) && cargo.total() == 55, "Layered cargo reload");
		helper.assertTrue(!new GrainSnapshot(List.of(new GrainSnapshot.Bin(0, Blocks.STONE.defaultBlockState(), 1))).valid(true), "Unknown material");
		helper.assertTrue(!new GrainSnapshot(List.of(new GrainSnapshot.Bin(4, Blocks.SAND.defaultBlockState(), 1))).valid(true), "Bad layer");
		var archive = new RegionLedger();
		var first = archive.update(42, 12, 0, cargo);
		helper.assertTrue(first.equals(archive.update(42, 14, 0, GrainSnapshot.EMPTY)), "Stale update overwrote a newer region");
		var restored = RegionLedger.read(archive.save(new CompoundTag(), world.registryAccess()), world.registryAccess());
		helper.assertTrue(restored.namespace().equals(archive.namespace()) && first.equals(restored.find(42, 15)), "Region lost on reload");
		helper.assertTrue(restored.find(42, 13 + RegionLedger.LIFETIME) == null, "Expired region returned");
		var mixed = new GrainSnapshot(List.of(new GrainSnapshot.Bin(2 << 26, Blocks.SNOW_BLOCK.defaultBlockState(), 7, 43),
				new GrainSnapshot.Bin(1, Blocks.BLUE_CONCRETE_POWDER.defaultBlockState(), 8, 74), cargo.bins().getLast()));
		helper.assertTrue(GrainSnapshot.load(mixed.save(), false).equals(mixed), "Lifetime lost on reload");
		var generation = archive.namespace();
		archive.update(43, 15, 0, mixed);
		archive.clear(GrainClear.SNOW);
		helper.assertTrue(!generation.equals(archive.namespace()) && archive.find(43, 16).snapshot().total() == 13, "Snow clear");
		archive.clear(GrainClear.PAPER);
		helper.assertTrue(archive.find(43, 16).snapshot().total() == 8, "Paper clear");
		archive.clear(GrainClear.SAND);
		helper.assertTrue(archive.find(43, 16) == null, "Powder clear");
		var commands = world.getServer().getCommands().getDispatcher();
		var source = world.getServer().createCommandSourceStack().withLevel(world);
		helper.assertTrue(!commands.parse("yearecho clear snow", source).getReader().canRead()
				&& commands.parse("yearecho clear", source.withPermission(0)).getReader().canRead(), "Clear permissions");
		var basin = new FlyingBasinEntity(YearEchoEntityTypes.FLYING_BASIN.get(),world);
		basin.setPos(origin.getBottomCenter());
		basin.vesselId(117);
		basin.cargo(cargo);
		world.addFreshEntity(basin);
		player.setItemInHand(hand,powder);
		basin.interact(player,hand);
		helper.assertTrue(powder.getCount()==2 && basin.isAlive(),"Filled basin from a vanilla stack");
		player.setItemInHand(hand,ItemStack.EMPTY);
		basin.interact(player,hand);
		helper.assertTrue(GrainTool.vesselId(player.getMainHandItem())==117 && !basin.isAlive(),"Basin handoff");
		helper.assertTrue(GrainSnapshot.read(player.getMainHandItem()).equals(cargo), "Basin lost cargo");
		var pan = new ItemStack(YearEchoItems.DUSTPAN.get());
		GrainTool.identify(pan,221);
		cargo.write(pan);
		player.setItemInHand(hand,pan);
		player.setShiftKeyDown(true);
		pan.useOn(new UseOnContext(player,hand,hit));
		helper.assertTrue(world.getBlockEntity(origin) instanceof GrainCell cell && cell.key()==221
				&& cell.cargo().equals(cargo) && cell.saveWithoutMetadata(world.registryAccess()).contains("PanLoad"),"Pan dropped cargo");
		helper.assertTrue(world.getBlockState(origin).getCollisionShape(world, origin).isEmpty(), "Placed pan blocks walking");
		var oldPan = new GrainCell(origin, world.getBlockState(origin));
		var saved = new CompoundTag();
		var contents = new CompoundTag();
		var layers = new ListTag();
		var layer = new CompoundTag();
		var material = new CompoundTag();
		material.putString("Name", "minecraft:sand");
		layer.put("State", material);
		layer.putInt("Amount", 25);
		layers.add(layer);
		contents.put("Layers", layers);
		contents.putInt("Paper", 4);
		saved.put("Contents", contents);
		oldPan.loadWithComponents(saved, world.registryAccess());
		helper.assertTrue(oldPan.cargo().total() == 29 && oldPan.cargo().bins().getLast().paper(), "Old pan load lost contents");
		player.setItemInHand(hand,ItemStack.EMPTY);
		player.setShiftKeyDown(false);
		var panHit = new BlockHitResult(origin.getBottomCenter().add(0, .16, 0), Direction.UP, origin, false);
		world.getBlockState(origin).useWithoutItem(world, player, panHit);
		helper.assertTrue(GrainTool.vesselId(player.getMainHandItem())==221 && world.isEmptyBlock(origin),"Pan handoff");
		helper.assertTrue(GrainSnapshot.read(player.getMainHandItem()).equals(cargo), "Pan pickup lost cargo");
		GrainSnapshot.EMPTY.write(player.getMainHandItem());
		helper.assertTrue(GrainSnapshot.read(player.getMainHandItem()).empty() && GrainTool.vesselId(player.getMainHandItem()) == 221, "Clear lost vessel identity");
		player.setItemInHand(hand, new ItemStack(YearEchoItems.BROOM.get()));
		player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(YearEchoItems.DUSTPAN.get()));
		player.setShiftKeyDown(true);
		Vec3 far = player.position().add(0, 0, 4);
		helper.assertTrue(SweepPath.target(player, far, 1).subtract(player.position()).horizontalDistance() <= 1.201,
				"Paired dustpan reached too far");
		player.setShiftKeyDown(false);
		helper.assertTrue(SweepPath.target(player, far, 1).equals(far), "Ordinary broom lost its target");
		var area = new SweepArea(player,origin.getBottomCenter(),1.5);
		helper.assertTrue(area.strength(area.center.add(1,0,0))>0 && area.strength(area.center.add(1.2,0,1.2))==0,"Sweep circle");
		helper.assertTrue(world.getEntitiesOfClass(GranularPile.class,new AABB(origin).inflate(6)).isEmpty(),"Server grain spawned");
		var sweep = new SweepPath(area.center, area.forward, area.radius, false, false);
		var reverse = new SweepPath(area.center, area.forward, area.radius, false, true);
		helper.assertTrue(sweep.point(1).distanceTo(reverse.point(0)) < .001 && sweep.tangent(.5).dot(reverse.tangent(.5)) < -.99,
				"Broom did not reverse across the same arc");
		var gather = new SweepPath(area.center, area.forward, area.radius, true, false);
		helper.assertTrue(gather.point(1).distanceTo(gather.pan()) < .35 && gather.point(0).distanceTo(gather.pan()) > 1,
				"Brush missed the mouth of the dustpan");
		helper.succeed();
	}
}
