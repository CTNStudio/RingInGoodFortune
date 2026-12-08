package io.github.ctnstudio.ringingoodfortune.client.render.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.client.effect.firecracker.FirecrackerEffects;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;
import io.github.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FuseWireBlockEntity;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.phys.Vec3;

public final class FuseWireBlockEntityRenderer implements BlockEntityRenderer<FuseWireBlockEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "textures/block/fuse_wire.png");
    private static final float HALF_WIDTH = 1.25F / 16.0F;
    private static final float HEIGHT = 1.2F / 16.0F;
    private static final float BASE_Y = 0.006F;
    private static final float WALL_INSET = 0.006F;
    private static final float EMBER_HALF = 1.65F / 16.0F;

    private final Map<FuseWireBlockEntity, Long> lastSparkTick = new WeakHashMap<>();

    public FuseWireBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(FuseWireBlockEntity wire, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        BlockState state = wire.getBlockState();
        if (!(state.getBlock() instanceof FuseWireBlock block)) {
            return;
        }
        Level level = wire.getLevel();
        boolean burning = wire.isBurning() && level != null;

        int rgb = block.tier().colorRgb();
        float red = ((rgb >> 16) & 0xFF) / 255.0F;
        float green = ((rgb >> 8) & 0xFF) / 255.0F;
        float blue = (rgb & 0xFF) / 255.0F;

        VertexConsumer consumer = buffers.getBuffer(RenderType.entitySolid(TEXTURE));
        PoseStack.Pose pose = poseStack.last();

        boolean anyConnected = false;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (wire.sideFor(dir) != RedstoneSide.NONE) {
                anyConnected = true;
                break;
            }
        }

        if (!burning) {
            drawBox(consumer, pose, 0.5F - HALF_WIDTH, BASE_Y, 0.5F - HALF_WIDTH,
                    0.5F + HALF_WIDTH, BASE_Y + HEIGHT, 0.5F + HALF_WIDTH, red, green, blue, packedLight);
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                RedstoneSide side = wire.sideFor(dir);
                if (side != RedstoneSide.NONE) {
                    drawArmSegment(consumer, pose, dir, side, 0.0F, FuseWireBlockEntity.armLength(side),
                            red, green, blue, packedLight);
                }
            }
            return;
        }

        float elapsed = wire.clientElapsedTicks(level.getGameTime(), partialTick);
        float tierTicks = Math.max(1, wire.getTierBurnTicks());
        float centerTicks = wire.centerArriveTicks();
        float totalTicks = wire.totalBurnTicks();
        boolean emitParticles = shouldEmitSpark(wire, level.getGameTime());

        // 孤立无连接单点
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

        Direction entry = wire.getEntryDirection();
        Direction primary = wire.getPrimaryDirection();
        float primaryOffset = wire.getPrimaryOffset();

        // 中心节点在火焰尚未抵达中心前保持绘制
        if (elapsed < centerTicks) {
            drawBox(consumer, pose, 0.5F - HALF_WIDTH, BASE_Y, 0.5F - HALF_WIDTH,
                    0.5F + HALF_WIDTH, BASE_Y + HEIGHT, 0.5F + HALF_WIDTH, red, green, blue, packedLight);
        }

        boolean drewAnyEmber = false;

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            RedstoneSide side = wire.sideFor(dir);
            if (side == RedstoneSide.NONE) {
                continue;
            }
            float len = FuseWireBlockEntity.armLength(side);

            if (entry != null && dir == entry) {
                // 入火臂：从外端 len 向中心 0 缩短
                if (elapsed < centerTicks) {
                    float tipDist = len - (elapsed / tierTicks);
                    if (tipDist > 0.01F) {
                        drawArmSegment(consumer, pose, dir, side, 0.0F, tipDist, red, green, blue, packedLight);
                    }
                    Vec3 tip = armPoint(dir, side, Math.max(0.0F, tipDist));
                    drawEmberAndSpark(consumer, pose, level, wire,
                            (float) tip.x, (float) tip.y, (float) tip.z, emitParticles);
                    drewAnyEmber = true;
                }
            } else if (entry == null && primary != null && dir == primary) {
                // 玩家落点主臂：从 primaryOffset 向外端 len 与向中心 0 双向烧出
                float burnedDist = elapsed / tierTicks;
                // 1) 向中心段 [0, primaryOffset - burnedDist]
                float inTip = primaryOffset - burnedDist;
                if (inTip > 0.01F) {
                    drawArmSegment(consumer, pose, dir, side, 0.0F, inTip, red, green, blue, packedLight);
                    Vec3 tip = armPoint(dir, side, inTip);
                    drawEmberAndSpark(consumer, pose, level, wire,
                            (float) tip.x, (float) tip.y, (float) tip.z, emitParticles);
                    drewAnyEmber = true;
                }
                // 2) 向外端段 [primaryOffset + burnedDist, len]
                float outTip = primaryOffset + burnedDist;
                if (outTip < len - 0.01F) {
                    drawArmSegment(consumer, pose, dir, side, outTip, len, red, green, blue, packedLight);
                    Vec3 tip = armPoint(dir, side, outTip);
                    drawEmberAndSpark(consumer, pose, level, wire,
                            (float) tip.x, (float) tip.y, (float) tip.z, emitParticles);
                    drewAnyEmber = true;
                }
            } else {
                // 普通出口臂：火焰到中心前保持完整；到中心后从 0 向外端 len 缩短
                if (elapsed < centerTicks) {
                    drawArmSegment(consumer, pose, dir, side, 0.0F, len, red, green, blue, packedLight);
                } else {
                    float outDist = (elapsed - centerTicks) / tierTicks;
                    if (outDist < len - 0.01F) {
                        drawArmSegment(consumer, pose, dir, side, outDist, len, red, green, blue, packedLight);
                        Vec3 tip = armPoint(dir, side, outDist);
                        drawEmberAndSpark(consumer, pose, level, wire,
                                (float) tip.x, (float) tip.y, (float) tip.z, emitParticles);
                        drewAnyEmber = true;
                    }
                }
            }
        }

        if (!drewAnyEmber && elapsed < totalTicks) {
            drawEmberAndSpark(consumer, pose, level, wire, 0.5F, BASE_Y, 0.5F, emitParticles);
        }
    }

    private boolean shouldEmitSpark(FuseWireBlockEntity wire, long gameTime) {
        Long prev = lastSparkTick.get(wire);
        if (prev != null && prev == gameTime) {
            return false;
        }
        lastSparkTick.put(wire, gameTime);
        return true;
    }

    private static Vec3 armPoint(Direction dir, RedstoneSide side, float dist) {
        if (side == RedstoneSide.UP && dist > 0.5F) {
            float wallOffset = 0.5F - WALL_INSET - HEIGHT * 0.5F;
            float x = 0.5F + dir.getStepX() * wallOffset;
            float z = 0.5F + dir.getStepZ() * wallOffset;
            float y = BASE_Y + (dist - 0.5F);
            return new Vec3(x, y, z);
        }
        float clamped = Math.min(dist, 0.5F);
        float x = 0.5F + dir.getStepX() * clamped;
        float z = 0.5F + dir.getStepZ() * clamped;
        return new Vec3(x, BASE_Y, z);
    }

    private static void drawEmberAndSpark(VertexConsumer consumer, PoseStack.Pose pose, Level level,
                                          FuseWireBlockEntity wire, float localX, float localY, float localZ,
                                          boolean emitParticles) {
        drawBox(consumer, pose,
                localX - EMBER_HALF, localY, localZ - EMBER_HALF,
                localX + EMBER_HALF, localY + HEIGHT + 0.02F, localZ + EMBER_HALF,
                1.0F, 0.72F, 0.18F, LightTexture.FULL_BRIGHT);
        if (emitParticles) {
            Vec3 worldPos = new Vec3(
                    wire.getBlockPos().getX() + localX,
                    wire.getBlockPos().getY() + localY + HEIGHT + 0.04,
                    wire.getBlockPos().getZ() + localZ);
            FirecrackerEffects.spark(level, worldPos);
            level.addParticle(ParticleTypes.FLAME, worldPos.x, worldPos.y, worldPos.z, 0.0, 0.03, 0.0);
        }
    }

    private static void drawArmSegment(VertexConsumer consumer, PoseStack.Pose pose, Direction dir, RedstoneSide side,
                                       float startDist, float endDist, float r, float g, float b, int light) {
        // 水平地面段 [0, 0.5]
        float hStart = Math.max(0.0F, startDist);
        float hEnd = Math.min(0.5F, endDist);
        if (hEnd - hStart > 0.005F) {
            drawHorizontalArm(consumer, pose, dir, hStart, hEnd, r, g, b, light);
        }
        // 竖直爬壁段 [0.5, 1.5]
        if (side == RedstoneSide.UP) {
            float vStart = Math.max(0.5F, startDist) - 0.5F;
            float vEnd = Math.min(1.5F, endDist) - 0.5F;
            if (vEnd - vStart > 0.005F) {
                drawVerticalArm(consumer, pose, dir, BASE_Y + vStart, BASE_Y + vEnd, r, g, b, light);
            }
        }
    }

    private static void drawHorizontalArm(VertexConsumer consumer, PoseStack.Pose pose, Direction dir,
                                          float startDist, float endDist, float r, float g, float b, int light) {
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

    private static void drawVerticalArm(VertexConsumer consumer, PoseStack.Pose pose, Direction dir,
                                        float y0, float y1, float r, float g, float b, int light) {
        float minX;
        float maxX;
        float minZ;
        float maxZ;
        if (dir == Direction.NORTH) {
            minX = 0.5F - HALF_WIDTH;
            maxX = 0.5F + HALF_WIDTH;
            minZ = WALL_INSET;
            maxZ = WALL_INSET + HEIGHT;
        } else if (dir == Direction.SOUTH) {
            minX = 0.5F - HALF_WIDTH;
            maxX = 0.5F + HALF_WIDTH;
            minZ = 1.0F - WALL_INSET - HEIGHT;
            maxZ = 1.0F - WALL_INSET;
        } else if (dir == Direction.WEST) {
            minX = WALL_INSET;
            maxX = WALL_INSET + HEIGHT;
            minZ = 0.5F - HALF_WIDTH;
            maxZ = 0.5F + HALF_WIDTH;
        } else {
            minX = 1.0F - WALL_INSET - HEIGHT;
            maxX = 1.0F - WALL_INSET;
            minZ = 0.5F - HALF_WIDTH;
            maxZ = 0.5F + HALF_WIDTH;
        }
        drawBox(consumer, pose, minX, y0, minZ, maxX, y1, maxZ, r, g, b, light);
    }

    private static void drawBox(VertexConsumer consumer, PoseStack.Pose pose,
                                float x0, float y0, float z0, float x1, float y1, float z1,
                                float r, float g, float b, int light) {
        int red = (int) (r * 255.0F);
        int green = (int) (g * 255.0F);
        int blue = (int) (b * 255.0F);
        // Top (+Y)
        quad(consumer, pose, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, 0, 1, 0, red, green, blue, light);
        // Bottom (-Y)
        quad(consumer, pose, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, 0, -1, 0, red, green, blue, light);
        // North (-Z)
        quad(consumer, pose, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, 0, 0, -1, red, green, blue, light);
        // South (+Z)
        quad(consumer, pose, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, 0, 0, 1, red, green, blue, light);
        // West (-X)
        quad(consumer, pose, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, -1, 0, 0, red, green, blue, light);
        // East (+X)
        quad(consumer, pose, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, 1, 0, 0, red, green, blue, light);
    }

    private static void quad(VertexConsumer consumer, PoseStack.Pose pose,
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
}
