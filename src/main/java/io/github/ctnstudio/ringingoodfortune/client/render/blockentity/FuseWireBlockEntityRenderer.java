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
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class FuseWireBlockEntityRenderer implements BlockEntityRenderer<FuseWireBlockEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "textures/block/fuse_wire.png");
    private static final float HALF_WIDTH = 1.25F / 16.0F;
    private static final float HEIGHT = 1.2F / 16.0F;
    private static final float BASE_Y = 0.006F;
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
        float progress = burning ? wire.burnProgress(level.getGameTime(), partialTick) : 0.0F;
        Direction entry = wire.getEntryDirection();

        int rgb = block.tier().colorRgb();
        float red = ((rgb >> 16) & 0xFF) / 255.0F;
        float green = ((rgb >> 8) & 0xFF) / 255.0F;
        float blue = (rgb & 0xFF) / 255.0F;

        VertexConsumer consumer = buffers.getBuffer(RenderType.entitySolid(TEXTURE));
        PoseStack.Pose pose = poseStack.last();

        boolean north = state.getValue(FuseWireBlock.NORTH);
        boolean south = state.getValue(FuseWireBlock.SOUTH);
        boolean east = state.getValue(FuseWireBlock.EAST);
        boolean west = state.getValue(FuseWireBlock.WEST);
        boolean anyConnected = north || south || east || west;

        boolean emitParticles = burning && shouldEmitSpark(wire, level.getGameTime());

        if (!burning) {
            drawBox(consumer, pose, 0.5F - HALF_WIDTH, BASE_Y, 0.5F - HALF_WIDTH,
                    0.5F + HALF_WIDTH, BASE_Y + HEIGHT, 0.5F + HALF_WIDTH, red, green, blue, packedLight);
            if (north) {
                drawArm(consumer, pose, Direction.NORTH, 0.0F, 0.5F, red, green, blue, packedLight);
            }
            if (south) {
                drawArm(consumer, pose, Direction.SOUTH, 0.0F, 0.5F, red, green, blue, packedLight);
            }
            if (east) {
                drawArm(consumer, pose, Direction.EAST, 0.0F, 0.5F, red, green, blue, packedLight);
            }
            if (west) {
                drawArm(consumer, pose, Direction.WEST, 0.0F, 0.5F, red, green, blue, packedLight);
            }
            return;
        }

        if (!anyConnected || entry == null) {
            float remaining = 1.0F - progress;
            if (remaining > 0.02F) {
                float hw = HALF_WIDTH * (0.4F + 0.6F * remaining);
                drawBox(consumer, pose, 0.5F - hw, BASE_Y, 0.5F - hw,
                        0.5F + hw, BASE_Y + HEIGHT, 0.5F + hw, red, green, blue, packedLight);
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    if (state.getValue(FuseWireBlock.propertyFor(dir))) {
                        drawArm(consumer, pose, dir, progress * 0.5F, 0.5F, red, green, blue, packedLight);
                        drawEmberAndSpark(consumer, pose, level, wire, dir, progress * 0.5F, emitParticles);
                    }
                }
                if (!anyConnected) {
                    drawEmber(consumer, pose, 0.5F, 0.5F);
                    if (emitParticles) {
                        spawnTipSparks(level, wire, 0.5, 0.5);
                    }
                }
            }
            return;
        }

        boolean entryConnected = state.getValue(FuseWireBlock.propertyFor(entry));
        if (progress < 0.5F) {
            float inward = (progress / 0.5F) * 0.5F;
            drawBox(consumer, pose, 0.5F - HALF_WIDTH, BASE_Y, 0.5F - HALF_WIDTH,
                    0.5F + HALF_WIDTH, BASE_Y + HEIGHT, 0.5F + HALF_WIDTH, red, green, blue, packedLight);
            if (entryConnected) {
                float outer = 0.5F - inward;
                if (outer > 0.01F) {
                    drawArm(consumer, pose, entry, 0.0F, outer, red, green, blue, packedLight);
                }
                drawEmberAndSpark(consumer, pose, level, wire, entry, outer, emitParticles);
            } else {
                drawEmber(consumer, pose, 0.5F, 0.5F);
                if (emitParticles) {
                    spawnTipSparks(level, wire, 0.5, 0.5);
                }
            }
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                if (dir != entry && state.getValue(FuseWireBlock.propertyFor(dir))) {
                    drawArm(consumer, pose, dir, 0.0F, 0.5F, red, green, blue, packedLight);
                }
            }
        } else {
            float outward = ((progress - 0.5F) / 0.5F) * 0.5F;
            boolean drewOutgoing = false;
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                if (dir != entry && state.getValue(FuseWireBlock.propertyFor(dir))) {
                    drewOutgoing = true;
                    if (outward < 0.49F) {
                        drawArm(consumer, pose, dir, outward, 0.5F, red, green, blue, packedLight);
                    }
                    drawEmberAndSpark(consumer, pose, level, wire, dir, outward, emitParticles);
                }
            }
            if (!drewOutgoing) {
                drawEmber(consumer, pose, 0.5F, 0.5F);
                if (emitParticles) {
                    spawnTipSparks(level, wire, 0.5, 0.5);
                }
            }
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

    private static void drawEmberAndSpark(VertexConsumer consumer, PoseStack.Pose pose, Level level,
                                          FuseWireBlockEntity wire, Direction dir, float distFromCenter,
                                          boolean emitParticles) {
        float x = 0.5F + dir.getStepX() * distFromCenter;
        float z = 0.5F + dir.getStepZ() * distFromCenter;
        drawEmber(consumer, pose, x, z);
        if (emitParticles) {
            spawnTipSparks(level, wire, x, z);
        }
    }

    private static void spawnTipSparks(Level level, FuseWireBlockEntity wire, double localX, double localZ) {
        Vec3 worldPos = new Vec3(
                wire.getBlockPos().getX() + localX,
                wire.getBlockPos().getY() + BASE_Y + HEIGHT + 0.04,
                wire.getBlockPos().getZ() + localZ);
        FirecrackerEffects.spark(level, worldPos);
        level.addParticle(ParticleTypes.FLAME, worldPos.x, worldPos.y, worldPos.z, 0.0, 0.03, 0.0);
    }

    private static void drawEmber(VertexConsumer consumer, PoseStack.Pose pose, float cx, float cz) {
        drawBox(consumer, pose,
                cx - EMBER_HALF, BASE_Y, cz - EMBER_HALF,
                cx + EMBER_HALF, BASE_Y + HEIGHT + 0.02F, cz + EMBER_HALF,
                1.0F, 0.72F, 0.18F, LightTexture.FULL_BRIGHT);
    }

    private static void drawArm(VertexConsumer consumer, PoseStack.Pose pose, Direction dir,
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

    private static void drawBox(VertexConsumer consumer, PoseStack.Pose pose,
                                float x0, float y0, float z0, float x1, float y1, float z1,
                                float r, float g, float b, int light) {
        int red = (int) (r * 255.0F);
        int green = (int) (g * 255.0F);
        int blue = (int) (b * 255.0F);
        // Top (+Y)
        quad(consumer, pose, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, 0, 1, 0, red, green, blue, light);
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
