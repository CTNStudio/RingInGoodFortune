package io.github.ctnstudio.ringingoodfortune.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.mesdag.particlestorm.particle.MolangParticleEngine;
import org.mesdag.particlestorm.particle.ParticleEmitter;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.firecracker.FirecrackerContent;
import io.github.ctnstudio.ringingoodfortune.firecracker.FirecrackerItem;
import io.github.ctnstudio.ringingoodfortune.firecracker.ThrownFirecracker;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class FirecrackerClient {
    private static final ResourceLocation BURST_PARTICLE =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "firecracker_burst");
    private static final int BAR_WIDTH = 13;
    private static final int PREVIEW_TICKS = 32;

    public static void burst(Level level, Vec3 pos) {
        if (!level.isClientSide()) {
            return;
        }
        level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_BLAST,
                SoundSource.BLOCKS, 1.2F, 1.6F, false);
        MolangParticleEngine.INSTANCE.addEmitter(new ParticleEmitter(level, pos, BURST_PARTICLE));
    }

    static void drawBar(GuiGraphics graphics, ItemStack stack, int x, int y) {
        var level = Minecraft.getInstance().level;
        var fuse = stack.get(FirecrackerContent.FUSE.get());
        if (level == null || fuse == null) {
            return;
        }
        float fraction = Mth.clamp(fuse.remaining(level.getGameTime()) / (float) fuse.duration(), 0, 1);
        int width = Math.round(BAR_WIDTH * fraction);
        graphics.fill(RenderType.guiOverlay(), x, y, x + BAR_WIDTH, y + 2, 201, 0xFF000000);
        if (width > 0) {
            int color = 0xFF000000 | Mth.hsvToRgb(fraction / 3.0F, 1.0F, 1.0F);
            graphics.fill(RenderType.guiOverlay(), x, y, x + width, y + 1, 202, color);
        }
    }

    @SubscribeEvent
    public static void tickSparks(EntityTickEvent.Post event) {
        var entity = event.getEntity();
        var level = entity.level();
        if (!level.isClientSide() || entity.tickCount % 3 != 0) {
            return;
        }
        if (entity instanceof ThrownFirecracker thrown && lit(thrown.getItem())) {
            spark(level, thrown.position().add(0, 0.10, 0));
        } else if (entity instanceof ItemEntity drop && lit(drop.getItem())) {
            spark(level, drop.position().add(0, 0.20, 0));
        } else if (entity instanceof Player player && !player.isSpectator()) {
            Vec3 forward = player.getViewVector(1.0F);
            Vec3 right = forward.cross(new Vec3(0, 1, 0)).normalize();
            Vec3 center = player.getEyePosition().add(forward.scale(0.65)).add(0, -0.35, 0);
            double mainSide = player.getMainArm() == HumanoidArm.RIGHT ? 0.26 : -0.26;
            if (lit(player.getMainHandItem())) {
                spark(level, center.add(right.scale(mainSide)));
            }
            if (lit(player.getOffhandItem())) {
                spark(level, center.add(right.scale(-mainSide)));
            }
        }
    }

    private static boolean lit(ItemStack stack) {
        return stack.is(FirecrackerContent.ITEM.get()) && stack.has(FirecrackerContent.FUSE.get());
    }

    static void spark(Level level, Vec3 position) {
        level.addParticle(ParticleTypes.SMALL_FLAME, position.x, position.y, position.z, 0, 0.02, 0);
    }

    @SubscribeEvent
    public static void renderTrajectory(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player == null || minecraft.screen != null || !player.isUsingItem()
                || !player.getUseItem().is(FirecrackerContent.ITEM.get())) {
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
        var dimensions = FirecrackerContent.PROJECTILE.get().getDimensions();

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
