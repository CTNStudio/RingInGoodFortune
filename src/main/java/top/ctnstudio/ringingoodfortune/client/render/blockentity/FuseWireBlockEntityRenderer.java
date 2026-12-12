package top.ctnstudio.ringingoodfortune.client.render.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.phys.Vec3;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.client.effect.firecracker.FirecrackerEffects;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;
import top.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FuseWireBlockEntity;

import java.util.Map;
import java.util.WeakHashMap;

public final class FuseWireBlockEntityRenderer implements BlockEntityRenderer<FuseWireBlockEntity, FuseWireBlockEntityRenderer.State> {
	private static final Identifier TEXTURE = RingInGoodFortune.id("textures/block/fuse_wire.png");
	private static final float HALF_WIDTH = FuseWireBlock.MODEL_HALF_WIDTH / 16.0F;
	private static final float HEIGHT = FuseWireBlock.MODEL_HEIGHT / 16.0F;
	private static final float BASE_Y = FuseWireBlock.MODEL_BASE_Y / 16.0F;
	private static final float CLIMB_BOTTOM_Y = BASE_Y + HEIGHT;
	private static final float CLIMB_TOP_Y = 1.0F + BASE_Y + HEIGHT;
	private static final float EMBER_HALF = 1.65F / 16.0F;

	private final Map<FuseWireBlockEntity, Long> lastSparkTick = new WeakHashMap<>();

	public FuseWireBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
	}

	private static Vec3 armPoint(Direction dir, RedstoneSide side, float dist) {
		if (side == RedstoneSide.UP && dist > 0.5F) {
			float wallOffset = 0.5F - HEIGHT * 0.5F;
			float x = 0.5F + dir.getStepX() * wallOffset;
			float z = 0.5F + dir.getStepZ() * wallOffset;
			float frac = Math.min(1.0F, dist - 0.5F);
			float y = CLIMB_BOTTOM_Y + frac * (CLIMB_TOP_Y - CLIMB_BOTTOM_Y);
			return new Vec3(x, y, z);
		}
		float clamped = Math.min(dist, 0.5F);
		float x = 0.5F + dir.getStepX() * clamped;
		float z = 0.5F + dir.getStepZ() * clamped;
		return new Vec3(x, BASE_Y, z);
	}

	private static void drawEmberAndSpark(
			VertexConsumer consumer,
			PoseStack.Pose pose,
			Level level,
			FuseWireBlockEntity wire,
			float localX, float localY, float localZ,
			boolean emitParticles) {
		drawBox(consumer, pose,
				localX - EMBER_HALF, localY, localZ - EMBER_HALF,
				localX + EMBER_HALF, localY + HEIGHT + 0.02F, localZ + EMBER_HALF,
				1.0F, 0.72F, 0.18F, 0x00F000F0);
		if (emitParticles) {
			Vec3 worldPos = new Vec3(
					wire.getBlockPos().getX() + localX,
					wire.getBlockPos().getY() + localY + HEIGHT + 0.04,
					wire.getBlockPos().getZ() + localZ);
			FirecrackerEffects.spark(level, worldPos);
			level.addParticle(ParticleTypes.FLAME, worldPos.x, worldPos.y, worldPos.z, 0.0, 0.03, 0.0);
		}
	}

	private static void drawArmSegment(
			VertexConsumer consumer,
			PoseStack.Pose pose,
			Direction dir,
			RedstoneSide side,
			float startDist, float endDist,
			float r, float g, float b, int light) {
		float hStart = Math.max(0.0F, startDist);
		float hEnd = Math.min(0.5F, endDist);
		if (hEnd - hStart > 0.005F) {
			drawHorizontalArm(consumer, pose, dir, hStart, hEnd, r, g, b, light);
		}
		if (side == RedstoneSide.UP) {
			float vStart = Math.max(0.5F, startDist) - 0.5F;
			float vEnd = Math.min(1.5F, endDist) - 0.5F;
			if (vEnd - vStart > 0.005F) {
				float y0 = CLIMB_BOTTOM_Y + vStart * (CLIMB_TOP_Y - CLIMB_BOTTOM_Y);
				float y1 = CLIMB_BOTTOM_Y + vEnd * (CLIMB_TOP_Y - CLIMB_BOTTOM_Y);
				drawVerticalArm(consumer, pose, dir, y0, y1, r, g, b, light);
			}
		}
	}

	private static void drawHorizontalArm(
			VertexConsumer consumer,
			PoseStack.Pose pose,
			Direction dir,
			float startDist, float endDist,
			float r, float g, float b, int light) {
		float minX;
		float maxX;
		float minZ;
		float maxZ;
		if (dir == Direction.NORTH) {
			minX = 0.5F - HALF_WIDTH;
			maxX = 0.5F + HALF_WIDTH;
			minZ = 0.5F - endDist;
			maxZ = 0.5F - startDist;
		} else if (dir == Direction.SOUTH) {
			minX = 0.5F - HALF_WIDTH;
			maxX = 0.5F + HALF_WIDTH;
			minZ = 0.5F + startDist;
			maxZ = 0.5F + endDist;
		} else if (dir == Direction.WEST) {
			minX = 0.5F - endDist;
			maxX = 0.5F - startDist;
			minZ = 0.5F - HALF_WIDTH;
			maxZ = 0.5F + HALF_WIDTH;
		} else {
			minX = 0.5F + startDist;
			maxX = 0.5F + endDist;
			minZ = 0.5F - HALF_WIDTH;
			maxZ = 0.5F + HALF_WIDTH;
		}
		drawBox(consumer, pose, minX, BASE_Y, minZ, maxX, BASE_Y + HEIGHT, maxZ, r, g, b, light);
	}

	@SuppressWarnings("SuspiciousNameCombination")
	private static void drawVerticalArm(
			VertexConsumer consumer,
			PoseStack.Pose pose,
			Direction dir,
			float y0, float y1,
			float r, float g, float b, int light) {
		float minX;
		float maxX;
		float minZ;
		float maxZ;
		if (dir == Direction.NORTH) {
			minX = 0.5F - HALF_WIDTH;
			maxX = 0.5F + HALF_WIDTH;
			minZ = 0.0F;
			maxZ = HEIGHT;
		} else if (dir == Direction.SOUTH) {
			minX = 0.5F - HALF_WIDTH;
			maxX = 0.5F + HALF_WIDTH;
			minZ = 1.0F - HEIGHT;
			maxZ = 1.0F;
		} else if (dir == Direction.WEST) {
			minX = 0.0F;
			maxX = HEIGHT;
			minZ = 0.5F - HALF_WIDTH;
			maxZ = 0.5F + HALF_WIDTH;
		} else {
			minX = 1.0F - HEIGHT;
			maxX = 1.0F;
			minZ = 0.5F - HALF_WIDTH;
			maxZ = 0.5F + HALF_WIDTH;
		}
		drawBox(consumer, pose, minX, y0, minZ, maxX, y1, maxZ, r, g, b, light);
	}

	private static void drawBox(
			VertexConsumer consumer,
			PoseStack.Pose pose,
			float x0, float y0, float z0,
			float x1, float y1, float z1,
			float r, float g, float b, int light) {
		int red = (int) (r * 255.0F);
		int green = (int) (g * 255.0F);
		int blue = (int) (b * 255.0F);
		quad(consumer, pose, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, 0, 1, 0, red, green, blue, light);
		quad(consumer, pose, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, 0, -1, 0, red, green, blue, light);
		quad(consumer, pose, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, 0, 0, -1, red, green, blue, light);
		quad(consumer, pose, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, 0, 0, 1, red, green, blue, light);
		quad(consumer, pose, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, -1, 0, 0, red, green, blue, light);
		quad(consumer, pose, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, 1, 0, 0, red, green, blue, light);
	}

	private static void quad(
			VertexConsumer consumer,
			PoseStack.Pose pose,
			float x0, float y0, float z0,
			float x1, float y1, float z1,
			float x2, float y2, float z2,
			float x3, float y3, float z3,
			float nx, float ny, float nz,
			int r, int g, int b, int light) {
		consumer.addVertex(pose, x0, y0, z0).setColor(r, g, b, 255).setUv(0.0F, 0.0F)
				.setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
		consumer.addVertex(pose, x1, y1, z1).setColor(r, g, b, 255).setUv(0.0F, 1.0F)
				.setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
		consumer.addVertex(pose, x2, y2, z2).setColor(r, g, b, 255).setUv(1.0F, 1.0F)
				.setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
		consumer.addVertex(pose, x3, y3, z3).setColor(r, g, b, 255).setUv(1.0F, 0.0F)
				.setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(FuseWireBlockEntity wire, State state, float partialTick,
			Vec3 cameraPosition, ModelFeatureRenderer.@org.jetbrains.annotations.Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(wire, state, partialTick, cameraPosition, breakProgress);
		state.wire = wire;
		state.partialTick = partialTick;
		state.visible = isVisible(wire);
	}

	private static boolean isVisible(FuseWireBlockEntity wire) {
		BlockState state = wire.getBlockState();
		return state.getBlock() instanceof FuseWireBlock
				&& state.getValue(FuseWireBlock.LIT)
				&& wire.isBurning()
				&& !wire.isClientFinished()
				&& wire.getLevel() != null;
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (!state.visible) {
			return;
		}
		FuseWireBlockEntity wire = state.wire;
		if (wire == null) {
			return;
		}
		BlockState blockState = wire.getBlockState();
		if (!(blockState.getBlock() instanceof FuseWireBlock block)) {
			return;
		}
		Level level = wire.getLevel();
		if (level == null) {
			return;
		}
		int rgb = block.tier().colorRgb();
		float red = ((rgb >> 16) & 0xFF) / 255.0F;
		float green = ((rgb >> 8) & 0xFF) / 255.0F;
		float blue = (rgb & 0xFF) / 255.0F;

		float partialTick = state.partialTick;
		int packedLight = state.lightCoords;
		collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(TEXTURE), (pose, consumer) -> {
		boolean anyConnected = false;
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			if (wire.sideFor(dir) != RedstoneSide.NONE) {
				anyConnected = true;
				break;
			}
		}

		float elapsed = wire.clientElapsedTicks(level.getGameTime(), partialTick);
		float centerTicks = wire.centerArriveTicks();
		float totalTicks = wire.totalBurnTicks();
		boolean emitParticles = shouldEmitSpark(wire, level.getGameTime());

		if (!anyConnected) {
			float remaining = 1.0F - Math.min(1.0F, elapsed / totalTicks);
			if (remaining > 0.02F) {
				float hw = HALF_WIDTH * (0.4F + 0.6F * remaining);
				drawBox(consumer, pose, 0.5F - hw, BASE_Y, 0.5F - hw,
						0.5F + hw, BASE_Y + HEIGHT, 0.5F + hw, red, green, blue, packedLight);
				drawEmberAndSpark(consumer, pose, level, wire, 0.5F, BASE_Y, 0.5F, emitParticles);
			}
			return;
		}

		if (elapsed <= centerTicks) {
			drawBox(consumer, pose, 0.5F - HALF_WIDTH, BASE_Y, 0.5F - HALF_WIDTH,
					0.5F + HALF_WIDTH, BASE_Y + HEIGHT, 0.5F + HALF_WIDTH, red, green, blue, packedLight);
		}

		for (Direction dir : Direction.Plane.HORIZONTAL) {
			RedstoneSide side = wire.sideFor(dir);
			if (side == RedstoneSide.NONE) {
				continue;
			}
			float len = FuseWireBlockEntity.armLength(side);
			float tierTicks = wire.armTravelTicks(len) / len;
			int entryTick = wire.getArmEntryTick(dir);

			if (entryTick >= 0) {
				float inTip = len - Math.max(0.0F, elapsed - entryTick) / tierTicks;
				float outTip = elapsed > centerTicks ? (elapsed - centerTicks) / tierTicks : 0.0F;
				if (inTip > outTip) {
					if (inTip - outTip > 0.005F) {
						drawArmSegment(consumer, pose, dir, side, outTip, inTip, red, green, blue, packedLight);
					}
					if (elapsed >= entryTick && inTip >= 0.0F) {
						Vec3 tip = armPoint(dir, side, Math.max(0.0F, inTip));
						drawEmberAndSpark(consumer, pose, level, wire,
								(float) tip.x, (float) tip.y, (float) tip.z, emitParticles);
					}
					if (outTip > 0.0F) {
						Vec3 tip = armPoint(dir, side, outTip);
						drawEmberAndSpark(consumer, pose, level, wire,
								(float) tip.x, (float) tip.y, (float) tip.z, emitParticles);
					}
				}
			} else {
				if (elapsed < centerTicks) {
					drawArmSegment(consumer, pose, dir, side, 0.0F, len, red, green, blue, packedLight);
				} else {
					float outDist = (elapsed - centerTicks) / tierTicks;
					if (outDist < len) {
						if (len - outDist > 0.005F) {
							drawArmSegment(consumer, pose, dir, side, outDist, len, red, green, blue, packedLight);
						}
						Vec3 tip = armPoint(dir, side, outDist);
						drawEmberAndSpark(consumer, pose, level, wire,
								(float) tip.x, (float) tip.y, (float) tip.z, emitParticles);
					}
				}
			}
		}
		});
	}

	private boolean shouldEmitSpark(FuseWireBlockEntity wire, long gameTime) {
		Long prev = lastSparkTick.get(wire);
		if (prev != null && prev == gameTime) {
			return false;
		}
		lastSparkTick.put(wire, gameTime);
		return true;
	}

	public static final class State extends BlockEntityRenderState {
		private FuseWireBlockEntity wire;
		private float partialTick;
		private boolean visible;
	}
}
