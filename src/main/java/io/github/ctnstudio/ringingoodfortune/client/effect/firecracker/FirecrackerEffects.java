package io.github.ctnstudio.ringingoodfortune.client.effect.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;
import io.github.ctnstudio.ringingoodfortune.common.resource.ModParticleEffects;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.util.client.particle.HandParticlePositionUtil;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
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
                spark(level, HandParticlePositionUtil.position(player, InteractionHand.MAIN_HAND, 0.65, -0.35, 0.26));
            }
            if (lit(player.getOffhandItem())) {
                spark(level, HandParticlePositionUtil.position(player, InteractionHand.OFF_HAND, 0.65, -0.35, 0.26));
            }
        }
    }

    private static void tickSparklerStars(Level level, Entity entity) {
        if (entity instanceof ItemEntity drop && SparklerItem.isLit(drop.getItem())) {
            sparklerStar(level, drop.position().add(0, 0.22, 0));
        } else if (entity instanceof Player player && !player.isSpectator()) {
            if (SparklerItem.isLit(player.getMainHandItem())) {
                sparklerStar(level, HandParticlePositionUtil.position(player, InteractionHand.MAIN_HAND, 0.82, -0.25, 0.28));
            }
            if (SparklerItem.isLit(player.getOffhandItem())) {
                sparklerStar(level, HandParticlePositionUtil.position(player, InteractionHand.OFF_HAND, 0.82, -0.25, 0.28));
            }
        }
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
