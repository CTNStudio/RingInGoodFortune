package io.github.ctnstudio.ringingoodfortune.client.render.trajectory;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerItem;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;

public class FirecrackerTrajectoryPreview {
    private static final int PREVIEW_TICKS = 32;

    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player == null || minecraft.screen != null || !player.isUsingItem()
                || !player.getUseItem().is(ModItems.FIRECRACKER.get())) {
            return;
        }

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Vec3 position = player.getEyePosition(partialTick).add(0, -0.1, 0);
        Vec3 movement = player.getKnownMovement();
        Vec3 velocity = player.getViewVector(partialTick).scale(FirecrackerItem.throwSpeed(player.getTicksUsingItem()))
                .add(movement.x, player.onGround() ? 0 : movement.y, movement.z);
        Vec3 camera = event.getCamera().getPosition();
        var buffers = minecraft.renderBuffers().bufferSource();
        var renderType = RenderType.lines();
        var vertices = buffers.getBuffer(renderType);
        var pose = event.getPoseStack().last();
        var level = player.level();
        var dimensions = ModEntityTypes.THROWN_FIRECRACKER.get().getDimensions();

        for (int tick = 0; tick < PREVIEW_TICKS; tick++) {
            Vec3 next = position.add(velocity);
            var hit = level.clip(new ClipContext(position, next, ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, player));
            Vec3 end = hit.getLocation();
            var entityHit = ProjectileUtil.getEntityHitResult(level, player, position, end,
                    dimensions.makeBoundingBox(position).expandTowards(velocity).inflate(1.0),
                    target -> target.canBeHitByProjectile() && !target.isPassengerOfSameVehicle(player));
            if (entityHit != null) {
                end = entityHit.getEntity().getBoundingBox().inflate(0.3F).clip(position, end).orElse(end);
            }
            Vec3 direction = end.subtract(position).normalize();
            if (direction.lengthSqr() > 0) {
                vertex(vertices, pose, position.subtract(camera), direction);
                vertex(vertices, pose, end.subtract(camera), direction);
            }
            if (entityHit != null || hit.getType() != HitResult.Type.MISS) {
                break;
            }
            boolean inWater = level.getFluidState(BlockPos.containing(position)).is(FluidTags.WATER);
            velocity = velocity.scale(inWater ? 0.8F : 0.99F).add(0, -0.03, 0);
            position = next;
        }
        buffers.endBatch(renderType);
    }

    private static void vertex(VertexConsumer vertices, PoseStack.Pose pose, Vec3 point, Vec3 direction) {
        vertices.addVertex(pose, (float) point.x, (float) point.y, (float) point.z)
                .setColor(255, 181, 79, 220)
                .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z);
    }
}
