package io.github.ctnstudio.ringingoodfortune.client.effect.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;
import io.github.ctnstudio.ringingoodfortune.common.resource.ModParticleEffects;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.mesdag.particlestorm.particle.MolangParticleEngine;
import org.mesdag.particlestorm.particle.ParticleEmitter;

public class FirecrackerEffects {
    public static void burst(Level level, Vec3 pos) {
        if (!level.isClientSide()) {
            return;
        }

        level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_BLAST,
                SoundSource.BLOCKS, 1.2F, 1.6F, false);
        MolangParticleEngine.INSTANCE.addEmitter(new ParticleEmitter(level, pos, ModParticleEffects.FIRECRACKER_BURST));
        MolangParticleEngine.INSTANCE.addEmitter(new ParticleEmitter(level, pos, ModParticleEffects.FIRECRACKER_SPARK));
    }

    public static void tickSparks(Entity entity) {
        Level level = entity.level();
        if (!level.isClientSide()) {
            return;
        }

        if (entity.tickCount % 3 == 0) {
            tickFirecrackerSparks(level, entity);
        }
        if (entity.tickCount % 2 == 0) {
            tickSparklerStars(level, entity);
        }
    }

    private static void tickFirecrackerSparks(Level level, Entity entity) {
        if (entity instanceof ThrownFirecracker thrown && lit(thrown.getItem())) {
            spark(level, thrown.position().add(0, 0.10, 0));
        } else if (entity instanceof ItemEntity drop && lit(drop.getItem())) {
            spark(level, drop.position().add(0, 0.20, 0));
        } else if (entity instanceof Player player && !player.isSpectator()) {
            if (lit(player.getMainHandItem())) {
                spark(level, handParticlePosition(player, InteractionHand.MAIN_HAND, 0.65, -0.35, 0.26));
            }
            if (lit(player.getOffhandItem())) {
                spark(level, handParticlePosition(player, InteractionHand.OFF_HAND, 0.65, -0.35, 0.26));
            }
        }
    }

    private static void tickSparklerStars(Level level, Entity entity) {
        if (entity instanceof ItemEntity drop && SparklerItem.isLit(drop.getItem())) {
            sparklerStar(level, drop.position().add(0, 0.22, 0));
        } else if (entity instanceof Player player && !player.isSpectator()) {
            if (SparklerItem.isLit(player.getMainHandItem())) {
                sparklerStar(level, handParticlePosition(player, InteractionHand.MAIN_HAND, 0.82, -0.25, 0.28));
            }
            if (SparklerItem.isLit(player.getOffhandItem())) {
                sparklerStar(level, handParticlePosition(player, InteractionHand.OFF_HAND, 0.82, -0.25, 0.28));
            }
        }
    }

    private static Vec3 handParticlePosition(Player player, InteractionHand hand,
                                             double forwardOffset, double verticalOffset, double sideOffset) {
        Vec3 forward = player.getViewVector(1.0F);
        Vec3 right = horizontalRight(forward);
        Vec3 center = player.getEyePosition().add(forward.scale(forwardOffset)).add(0, verticalOffset, 0);
        double mainSide = player.getMainArm() == HumanoidArm.RIGHT ? sideOffset : -sideOffset;
        double side = hand == InteractionHand.MAIN_HAND ? mainSide : -mainSide;
        return center.add(right.scale(side));
    }

    private static Vec3 horizontalRight(Vec3 forward) {
        Vec3 cross = forward.cross(new Vec3(0, 1, 0));
        return cross.lengthSqr() > 1.0E-6 ? cross.normalize() : new Vec3(1, 0, 0);
    }

    private static boolean lit(ItemStack stack) {
        return stack.is(ModItems.FIRECRACKER.get()) && stack.has(ModDataComponents.FUSE.get());
    }

    public static void spark(Level level, Vec3 position) {
        if (!level.isClientSide()) {
            return;
        }
        MolangParticleEngine.INSTANCE.addEmitter(new ParticleEmitter(level, position, ModParticleEffects.FIRECRACKER_SPARK));
    }

    public static void sparklerStar(Level level, Vec3 position) {
        if (!level.isClientSide()) {
            return;
        }
        MolangParticleEngine.INSTANCE.addEmitter(new ParticleEmitter(level, position, ModParticleEffects.SPARKLER_STAR));
    }
}
