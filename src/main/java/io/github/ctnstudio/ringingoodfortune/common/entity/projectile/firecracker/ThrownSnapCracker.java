package io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker;

import io.github.ctnstudio.ringingoodfortune.events.SnapCrackerTickEvents;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload;
import io.github.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.network.PacketDistributor;

public class ThrownSnapCracker extends ThrowableItemProjectile {
    private static final float BLAST_RADIUS = 2.5F;
    private static final double KNOCKBACK_STRENGTH = 0.28;

    public ThrownSnapCracker(EntityType<? extends ThrownSnapCracker> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        if (level() instanceof ServerLevel server && !isPassenger() && SnapCrackerTickEvents.defer(server, this)) {
            return;
        }
        super.tick();
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.SNAP_CRACKER.get();
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!(level() instanceof ServerLevel server) || isRemoved()) {
            return;
        }

        detonate(server, hit.getLocation());
        discard();
    }

    private void detonate(ServerLevel server, Vec3 impact) {
        Entity owner = getOwner();
        Explosion explosion = new Explosion(server, this, server.damageSources().explosion(this, owner),
                null, impact.x, impact.y, impact.z, 1.2F, false, Explosion.BlockInteraction.KEEP,
                ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION, SoundEvents.GENERIC_EXPLODE);

        if (EventHooks.onExplosionStart(server, explosion)) {
            return;
        }

        server.gameEvent(this, GameEvent.EXPLODE, impact);
        server.playSound(null, impact.x, impact.y, impact.z,
                SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.NEUTRAL, 0.85F, 2.1F);

        List<Entity> affected = server.getEntities(this, new AABB(impact, impact).inflate(BLAST_RADIUS),
                entity -> entity instanceof LivingEntity && entity.isAlive()
                        && entity.distanceToSqr(impact) <= BLAST_RADIUS * BLAST_RADIUS);
        EventHooks.onExplosionDetonate(server, explosion, affected, BLAST_RADIUS);

        for (Entity entity : affected) {
            if (entity instanceof LivingEntity living) {
                Vec3 push = living.position().subtract(impact);
                double distance = Math.max(push.length(), 0.25);
                double falloff = 1.0 - Math.min(distance / BLAST_RADIUS, 1.0);
                Vec3 impulse = push.normalize().scale(KNOCKBACK_STRENGTH * falloff);
                living.push(impulse.x, Math.max(impulse.y, 0.08 * falloff), impulse.z);
                living.hurtMarked = true;
            }
        }

        PacketDistributor.sendToPlayersTrackingChunk(server, new ChunkPos(BlockPos.containing(impact)),
                new FirecrackerBurstPayload(impact));
        if (owner instanceof ServerPlayer serverPlayer) {
            ModCriteriaTriggers.SNAP_POP.get().trigger(serverPlayer);
        }
    }
}
