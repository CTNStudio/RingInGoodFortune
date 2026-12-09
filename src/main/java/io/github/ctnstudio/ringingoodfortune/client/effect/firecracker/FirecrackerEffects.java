package io.github.ctnstudio.ringingoodfortune.client.effect.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;
import io.github.ctnstudio.ringingoodfortune.common.resource.ModParticleEffects;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload.Style;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.util.client.particle.HandParticlePositionUtil;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4x3f;
import org.joml.Quaternionf;
import org.mesdag.particlestorm.particle.MolangParticleEngine;
import org.mesdag.particlestorm.particle.ParticleEmitter;

public class FirecrackerEffects {
    private static final Vec3 UPRIGHT_FUSE_TIP = new Vec3(0.0, ModEntityTypes.FIRECRACKER_BOUNDS.maxY, 0.0);
    private static final Vec3 MATCH_FUSE_TIP = new Vec3(0.0, 2.0 / 16.0, -7.5 / 16.0);

    public static void burst(Level level, Vec3 pos) {
        burst(level, pos, Style.STANDARD);
    }

    public static void burst(Level level, Vec3 pos, Style style) {
        if (!level.isClientSide()) {
            return;
        }
        Style resolved = style == null ? Style.STANDARD : style;
        switch (resolved) {
            case WATER -> burstWater(level, pos);
            case MATCH -> burstMatch(level, pos);
            case SNAP -> burstSnap(level, pos);
            case STRING_POP -> burstString(level, pos, false);
            case STRING_FINALE -> burstString(level, pos, true);
            case BAMBOO -> burstBamboo(level, pos);
            case STANDARD -> burstStandard(level, pos);
        }
    }

    private static void burstStandard(Level level, Vec3 pos) {
        level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_BLAST,
                SoundSource.BLOCKS, 1.25F, 1.55F, false);
        level.addParticle(ParticleTypes.FLASH, pos.x, pos.y + 0.08, pos.z, 0.0, 0.0, 0.0);
        MolangParticleEngine.INSTANCE.addEmitter(new ParticleEmitter(level, pos, ModParticleEffects.FIRECRACKER_BURST));
        MolangParticleEngine.INSTANCE.addEmitter(new ParticleEmitter(level, pos, ModParticleEffects.FIRECRACKER_SPARK));
        scatter(level, pos, ParticleTypes.SMOKE, 7, 0.14, 0.05, 0.04);
    }

    private static void burstWater(Level level, Vec3 pos) {
        boolean inWater = level.getFluidState(BlockPos.containing(pos)).is(FluidTags.WATER);
        level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_BLAST,
                SoundSource.BLOCKS, 1.25F, inWater ? 1.15F : 1.45F, false);
        level.addParticle(ParticleTypes.FLASH, pos.x, pos.y + 0.1, pos.z, 0.0, 0.0, 0.0);
        MolangParticleEngine.INSTANCE.addEmitter(new ParticleEmitter(level, pos, ModParticleEffects.WATER_FIRECRACKER_BURST));
        if (inWater) {
            level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.GENERIC_SPLASH,
                    SoundSource.BLOCKS, 1.1F, 1.15F, false);
            scatter(level, pos.add(0.0, 0.15, 0.0), ParticleTypes.SPLASH, 22, 0.35, 0.18, 0.24);
            scatter(level, pos, ParticleTypes.BUBBLE, 16, 0.35, 0.12, 0.12);
            scatter(level, pos.add(0.0, 0.1, 0.0), ParticleTypes.CLOUD, 6, 0.2, 0.06, 0.08);
        } else {
            MolangParticleEngine.INSTANCE.addEmitter(new ParticleEmitter(level, pos, ModParticleEffects.FIRECRACKER_SPARK));
            scatter(level, pos, ParticleTypes.SMOKE, 6, 0.14, 0.04, 0.04);
        }
    }

    private static void burstMatch(Level level, Vec3 pos) {
        level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_BLAST,
                SoundSource.BLOCKS, 1.05F, 1.9F, false);
        level.addParticle(ParticleTypes.FLASH, pos.x, pos.y + 0.06, pos.z, 0.0, 0.0, 0.0);
        MolangParticleEngine.INSTANCE.addEmitter(new ParticleEmitter(level, pos, ModParticleEffects.MATCH_CRACKER_BURST));
        scatter(level, pos, ParticleTypes.CRIT, 8, 0.12, 0.14, 0.08);
        scatter(level, pos, ParticleTypes.SMOKE, 5, 0.10, 0.04, 0.04);
    }

    private static void burstSnap(Level level, Vec3 pos) {
        MolangParticleEngine.INSTANCE.addEmitter(new ParticleEmitter(level, pos, ModParticleEffects.SNAP_CRACKER_BURST));
        scatter(level, pos, ParticleTypes.CRIT, 5, 0.08, 0.10, 0.06);
        scatter(level, pos, ParticleTypes.WHITE_SMOKE, 4, 0.08, 0.03, 0.03);
    }

    private static void burstString(Level level, Vec3 pos, boolean finale) {
        RandomSource random = level.getRandom();
        level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_BLAST,
                SoundSource.BLOCKS, finale ? 1.65F : 1.15F,
                finale ? 1.05F : 1.35F + random.nextFloat() * 0.35F, false);
        if (finale) {
            level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_TWINKLE,
                    SoundSource.BLOCKS, 0.9F, 1.35F, false);
            level.addParticle(ParticleTypes.FLASH, pos.x, pos.y + 0.12, pos.z, 0.0, 0.0, 0.0);
            MolangParticleEngine.INSTANCE.addEmitter(new ParticleEmitter(level, pos, ModParticleEffects.FIRECRACKER_STRING_BURST));
        } else if (random.nextFloat() < 0.65F) {
            level.addParticle(ParticleTypes.FLASH, pos.x, pos.y + 0.08, pos.z, 0.0, 0.0, 0.0);
        }
        MolangParticleEngine.INSTANCE.addEmitter(new ParticleEmitter(level, pos, ModParticleEffects.FIRECRACKER_STRING_BURST));
        MolangParticleEngine.INSTANCE.addEmitter(new ParticleEmitter(level, pos, ModParticleEffects.FIRECRACKER_SPARK));
        scatter(level, pos, ParticleTypes.FLAME, finale ? 10 : 5, 0.16, 0.10, 0.08);
        scatter(level, pos, ParticleTypes.SMOKE, finale ? 12 : 6, 0.18, 0.06, 0.06);
        if (finale) {
            scatter(level, pos.add(0.0, 0.15, 0.0), ParticleTypes.CAMPFIRE_COSY_SMOKE, 4, 0.15, 0.02, 0.05);
        }
    }

    private static void burstBamboo(Level level, Vec3 pos) {
        level.addParticle(ParticleTypes.FLASH, pos.x, pos.y + 0.1, pos.z, 0.0, 0.0, 0.0);
        MolangParticleEngine.INSTANCE.addEmitter(new ParticleEmitter(level, pos, ModParticleEffects.BAMBOO_CRACKER_BURST));
        MolangParticleEngine.INSTANCE.addEmitter(new ParticleEmitter(level, pos, ModParticleEffects.FIRECRACKER_SPARK));
        scatter(level, pos, ParticleTypes.FLAME, 8, 0.16, 0.10, 0.08);
        scatter(level, pos, ParticleTypes.LAVA, 4, 0.12, 0.08, 0.06);
        scatter(level, pos, ParticleTypes.SMOKE, 8, 0.16, 0.05, 0.05);
    }

    private static void scatter(Level level, Vec3 pos, ParticleOptions particle, int count,
                                double spread, double speed, double upward) {
        RandomSource random = level.getRandom();
        for (int index = 0; index < count; index++) {
            double dx = (random.nextDouble() - 0.5) * 2.0;
            double dy = random.nextDouble();
            double dz = (random.nextDouble() - 0.5) * 2.0;
            level.addParticle(particle,
                    pos.x + dx * spread, pos.y + dy * spread, pos.z + dz * spread,
                    dx * speed, upward + dy * speed, dz * speed);
        }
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
            boolean match = thrown.isMatchCracker();
            Vec3 tip = EntityContactBoxes.localToWorldPosition(thrown, match ? MATCH_FUSE_TIP : UPRIGHT_FUSE_TIP, 1.0F);
            ParticleEmitter emitter = new ParticleEmitter(level, tip, ModParticleEffects.FIRECRACKER_SPARK);
            emitter.getVars().setValue("variable.rgf_fuse_size_bonus", instance -> 0.045F);
            Quaternionf orientation = EntityContactBoxes.rotation(thrown, 1.0F);
            if (match) {
                orientation.rotateX((float) (-Math.PI / 2.0));
            }
            emitter.setLocalSpace(new Matrix4x3f().rotation(orientation), false);
            MolangParticleEngine.INSTANCE.addEmitter(emitter);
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
        return stack.getItem() instanceof FirecrackerItem && stack.has(ModDataComponents.FUSE.get());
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
