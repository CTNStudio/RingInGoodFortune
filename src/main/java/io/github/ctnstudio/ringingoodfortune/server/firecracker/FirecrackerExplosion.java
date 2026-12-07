package io.github.ctnstudio.ringingoodfortune.server.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload;
import io.github.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypeTags;
import java.util.List;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.network.PacketDistributor;

public class FirecrackerExplosion {
    private static final float RETREAT_RADIUS = 6.0F;
    private static final int RETREAT_DISTANCE = 8;
    private static final int RETREAT_HEIGHT = 4;
    private static final double RETREAT_SPEED = 1.3;
    private static final double BLAST_FISHING_RADIUS = 4.0;
    private static final float BLAST_FISHING_DAMAGE = 6.0F;
    private static final double BASIN_LAUNCH_RADIUS = 2.6;

    public static void burst(ServerLevel level, Vec3 pos, @Nullable Entity source, @Nullable UUID owner) {
        Entity igniter = owner == null ? null : level.getEntity(owner);
        Entity directSource = source == null ? igniter : source;
        DamageSource damageSource = level.damageSources().explosion(directSource, igniter);
        Explosion explosion = new Explosion(level, directSource, damageSource,
                null, pos.x, pos.y, pos.z, RETREAT_RADIUS / 2.0F, false, Explosion.BlockInteraction.KEEP,
                ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION, SoundEvents.GENERIC_EXPLODE);

        if (EventHooks.onExplosionStart(level, explosion)) {
            return;
        }

        level.gameEvent(directSource, GameEvent.EXPLODE, pos);

        List<Entity> affected = level.getEntities(directSource, new AABB(pos, pos).inflate(RETREAT_RADIUS),
                entity -> canRetreat(entity, pos));
        EventHooks.onExplosionDetonate(level, explosion, affected, RETREAT_RADIUS);

        for (Entity entity : affected) {
            if (entity instanceof PathfinderMob mob && mob.level() == level && canRetreat(mob, pos)) {
                Vec3 destination = DefaultRandomPos.getPosAway(mob, RETREAT_DISTANCE, RETREAT_HEIGHT, pos);
                if (destination != null) {
                    mob.getNavigation().moveTo(destination.x, destination.y, destination.z, RETREAT_SPEED);
                }
            }
        }

        ServerPlayer ownerPlayer = owner == null ? null : level.getServer().getPlayerList().getPlayer(owner);
        handleUnderwaterBlastFishing(level, pos, damageSource, ownerPlayer);
        launchNearbyBasins(level, pos, ownerPlayer);

        PacketDistributor.sendToPlayersTrackingChunk(level, new ChunkPos(BlockPos.containing(pos)),
                new FirecrackerBurstPayload(pos));
    }

    private static void handleUnderwaterBlastFishing(ServerLevel level, Vec3 pos, DamageSource damageSource,
                                                     @Nullable ServerPlayer ownerPlayer) {
        if (!level.getFluidState(BlockPos.containing(pos)).is(FluidTags.WATER)) {
            return;
        }

        level.sendParticles(ParticleTypes.BUBBLE, pos.x, pos.y, pos.z, 24, 0.8, 0.5, 0.8, 0.15);
        level.sendParticles(ParticleTypes.SPLASH, pos.x, pos.y + 0.3, pos.z, 20, 0.9, 0.4, 0.9, 0.2);

        List<AbstractFish> fishes = level.getEntitiesOfClass(AbstractFish.class,
                new AABB(pos, pos).inflate(BLAST_FISHING_RADIUS),
                fish -> fish.isAlive() && fish.distanceToSqr(pos) <= BLAST_FISHING_RADIUS * BLAST_FISHING_RADIUS);
        boolean hitAny = false;
        for (AbstractFish fish : fishes) {
            if (fish.hurt(damageSource, BLAST_FISHING_DAMAGE)) {
                hitAny = true;
            }
            fish.push(0.0, 0.45, 0.0);
            fish.hurtMarked = true;
        }

        if (hitAny && ownerPlayer != null) {
            ModCriteriaTriggers.BLAST_FISHING.get().trigger(ownerPlayer);
        }
    }

    private static void launchNearbyBasins(ServerLevel level, Vec3 pos, @Nullable ServerPlayer ownerPlayer) {
        List<FlyingBasinEntity> basins = level.getEntitiesOfClass(FlyingBasinEntity.class,
                new AABB(pos, pos).inflate(BASIN_LAUNCH_RADIUS),
                basin -> basin.isAlive() && basin.distanceToSqr(pos) <= BASIN_LAUNCH_RADIUS * BASIN_LAUNCH_RADIUS);
        for (FlyingBasinEntity basin : basins) {
            basin.launchFromBlast(pos, ownerPlayer);
        }
    }

    private static boolean canRetreat(Entity entity, Vec3 pos) {
        return entity.getType().is(ModEntityTypeTags.FRIGHTENED_BY_FIRECRACKERS)
                && entity.isAlive() && entity.distanceToSqr(pos) <= RETREAT_RADIUS * RETREAT_RADIUS;
    }
}
