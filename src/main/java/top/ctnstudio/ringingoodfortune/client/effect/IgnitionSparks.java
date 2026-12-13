package top.ctnstudio.ringingoodfortune.client.effect;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.mesdag.particlestorm.particle.MolangParticleEngine;
import org.mesdag.particlestorm.particle.ParticleEmitter;
import top.ctnstudio.ringingoodfortune.common.entity.firework.FestivalFireworkEntity;
import top.ctnstudio.ringingoodfortune.common.entity.firework.FireworkCarrierEntity;
import top.ctnstudio.ringingoodfortune.common.entity.firework.SimpleFireworkEntity;
import top.ctnstudio.ringingoodfortune.common.entity.firework.TwoStageFirecrackerEntity;
import top.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import top.ctnstudio.ringingoodfortune.common.resource.ModParticleEffects;
import top.ctnstudio.ringingoodfortune.registry.RGFEntityTypes;
import top.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;

public final class IgnitionSparks {
	public static void emit(Level level, Vec3 position) {
		if (!level.isClientSide()) return;
		MolangParticleEngine.INSTANCE.addEmitter(new ParticleEmitter(level, position, ModParticleEffects.TWO_STAGE_SPARK));
	}

	public static void emitSparkler(Level level, Vec3 position) {
		if (!level.isClientSide()) return;
		ParticleEmitter emitter = new ParticleEmitter(level, position, ModParticleEffects.TWO_STAGE_SPARK);
		emitter.getVars().setValue("variable.rgf_size_reduction", instance -> 0.5F);
		MolangParticleEngine.INSTANCE.addEmitter(emitter);
	}

	public static void tick(Entity entity) {
		if (!entity.level().isClientSide() || (entity.tickCount + entity.getId()) % 2 != 0) return;
		Vec3 tip;
		if (entity instanceof ThrownFirecracker cracker && cracker.isLit()) {
			Vec3 local = cracker.isLarge() ? new Vec3(0, 15.0 / 16, 0)
					: cracker.isMatchCracker() ? new Vec3(0, 2.0 / 16, -7.5 / 16) : new Vec3(0, RGFEntityTypes.FIRECRACKER_BOUNDS.maxY, 0);
			tip = EntityContactBoxes.localToWorldPosition(cracker, local, 1.0F);
		} else if (entity instanceof FireworkCarrierEntity carrier && carrier.isIgnited() && carrier.getFuseTicks() > 0) {
			if (carrier instanceof TwoStageFirecrackerEntity twoStage) {
				tip = twoStage.fuseTipWorldPosition(1.0F);
			} else {
				Vec3 local = carrier instanceof FestivalFireworkEntity firework && firework.isRocket()
						? new Vec3(0.27, 0.18, 0) : new Vec3(0, 0.12, 0);
				tip = EntityContactBoxes.localToWorldPosition(carrier, local, 1.0F);
			}
		} else if (entity instanceof SimpleFireworkEntity simple && simple.isBurning()) {
			tip = EntityContactBoxes.localToWorldPosition(simple, new Vec3(0, simple.localContactBounds().maxY, 0), 1.0F);
		} else {
			return;
		}
		FuseSound.sustain(entity, tip, false);
		emit(entity.level(), tip);
	}
}
