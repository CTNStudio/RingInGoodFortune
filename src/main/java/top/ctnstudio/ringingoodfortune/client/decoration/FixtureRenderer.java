package top.ctnstudio.ringingoodfortune.client.decoration;

import net.minecraft.world.phys.AABB;
import top.ctnstudio.ringingoodfortune.common.decoration.ClusterLantern;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import top.ctnstudio.ringingoodfortune.common.decoration.FestivalFixture;
import top.ctnstudio.ringingoodfortune.registry.ModBlocks;

import java.util.List;

public final class FixtureRenderer implements BlockEntityRenderer<FestivalFixture.Display, FixtureRenderer.State> {
	private static FixtureMesh lantern;
	private static FixtureMesh redLantern;
	private final FixtureMesh burner = new FixtureMesh("incense_burner");
	private final FixtureMesh ash = new FixtureMesh("incense");
	private final FixtureMesh stick = new FixtureMesh("incense");
	private final FixtureMesh[] sticks = new FixtureMesh[3];

	public FixtureRenderer() {
		var resources = Minecraft.getInstance().getResourceManager();
		lantern = new FixtureMesh("festival_lantern");
		redLantern = new FixtureMesh("lantern_round");
		lantern.bake(FixtureMesh.geometry(resources, "festival_lantern"), "bb_main", 0);
		redLantern.bake(FixtureMesh.geometry(resources, "red_lantern"), "bb_main", 0);
		var model = FixtureMesh.geometry(resources, "incense_burner");
		for (String group : List.of("jiao", "shen", "shen1", "top", "wo")) burner.bake(model, group, 0);
		ash.bake(model, "xiang", 0);
		stick.bake(model, "xiang0", -4.6F);
		for (int index = 0; index < sticks.length; index++) {
			sticks[index] = new FixtureMesh("incense");
			sticks[index].bake(model, "xiang" + index, 0);
		}
	}

	public static final class State extends BlockEntityRenderState {
		private BlockState fixture;
		private float sway;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(FestivalFixture.Display display, State state, float partialTick, Vec3 camera,
	                               ModelFeatureRenderer.CrumblingOverlay breaking) {
		BlockEntityRenderer.super.extractRenderState(display, state, partialTick, camera, breaking);
		state.fixture = display.getBlockState();
		state.sway = angle(display, partialTick);
	}

	@Override
	public void submit(State state, PoseStack poses, SubmitNodeCollector buffers, CameraRenderState camera) {
		draw(state.fixture, state.sway, poses, buffers, state.lightCoords);
	}

	@Override
	public AABB getRenderBoundingBox(FestivalFixture.Display display) {
		return display.bounds();
	}

	public static void preview(SubmitCustomGeometryEvent event) {
		Minecraft minecraft = Minecraft.getInstance();
		var player = minecraft.player;
		if (player == null || player.isSpectator() || minecraft.options.hideGui
				|| !(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
		var hand = player.getMainHandItem().getItem() instanceof ClusterLantern.Placement
				? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
		var stack = player.getItemInHand(hand);
		if (!(stack.getItem() instanceof ClusterLantern.Placement item)) return;
		var context = new BlockPlaceContext(player, hand, stack, hit);
		var state = item.getBlock().getStateForPlacement(context);
		int color = state == null ? 0xACFF3030 : 0x90FFFFFF;
		if (state == null) state = item.getBlock().defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite());
		var pos = context.getClickedPos();
		var camera = event.getLevelRenderState().cameraRenderState.pos;
		var poses = event.getPoseStack();
		poses.pushPose();
		poses.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
		drawLantern(state, 0, poses, event.getSubmitNodeCollector(), 0xF000F0, color);
		poses.popPose();
	}

	private static void drawLantern(BlockState state, float sway, PoseStack poses, SubmitNodeCollector buffers, int light, int color) {
		int size = state.getBlock() instanceof ClusterLantern cluster ? cluster.size : 1;
		double center = size == 2 ? 1.0 : 0.5;
		poses.translate(center, 1, center);
		rotate(poses, state.getValue(BlockStateProperties.HORIZONTAL_FACING));
		poses.mulPose(Axis.ZP.rotationDegrees(sway));
		poses.scale(size, size, size);
		poses.translate(0, -1, 0);
		boolean round = state.is(ModBlocks.RED_LANTERN.get()) || state.is(ModBlocks.MEDIUM_RED_LANTERN.get())
				|| state.is(ModBlocks.LARGE_RED_LANTERN.get());
		(round ? redLantern : lantern).draw(poses, buffers, state.getValue(FestivalFixture.LIT) ? 0xF000F0 : light, color);
	}

	private static float angle(FestivalFixture.Display display, float partialTick) {
		if (display.getLevel() == null || !display.getBlockState().hasProperty(FestivalFixture.POWERED)) return 0;
		double time = display.getLevel().getGameTime() + partialTick + (display.getBlockPos().asLong() & 255);
		return (float) (Math.sin(time * 0.065) * 4 + Math.sin(time * 0.031) * 1.5);
	}

	private void draw(BlockState state, float sway, PoseStack poses, SubmitNodeCollector buffers, int light) {
		poses.pushPose();
		if (state.hasProperty(FestivalFixture.POWERED)) {
			drawLantern(state, sway, poses, buffers, light, -1);
			poses.popPose();
			return;
		}
		poses.translate(0.5, 0, 0.5);
		if (state.getBlock() instanceof FestivalFixture.Burner) {
			rotate(poses, state.getValue(BlockStateProperties.HORIZONTAL_FACING));
			burner.draw(poses, buffers, light);
			ash.draw(poses, buffers, light);
			for (int index = 0; index < state.getValue(FestivalFixture.COUNT); index++) {
				sticks[index].draw(poses, buffers, light);
			}
		} else {
			Direction face = state.getValue(BlockStateProperties.FACING);
			if (face != Direction.UP) {
				rotate(poses, face);
				poses.translate(0, 0.15, -0.46 - FestivalFixture.Stick.WALL_INSET);
				poses.mulPose(Axis.XP.rotationDegrees(24));
			}
			stick.draw(poses, buffers, light);
		}
		poses.popPose();
	}

	private static void rotate(PoseStack poses, Direction face) {
		poses.mulPose(Axis.YP.rotationDegrees(switch (face) {
			case NORTH -> 180;
			case EAST -> 90;
			case WEST -> -90;
			default -> 0;
		}));
	}
}
