package io.github.ctnstudio.ringingoodfortune.client.effect;

import io.github.ctnstudio.ringingoodfortune.common.resource.ModParticleEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4x3f;
import org.joml.Quaternionf;
import org.mesdag.particlestorm.particle.MolangParticleEngine;
import org.mesdag.particlestorm.particle.ParticleEmitter;

public final class FestivalParticles {
	private static final boolean STORM_LOADED = ModList.get().isLoaded("particlestorm");

	public static void emit(Level level, Vec3 position, Identifier effect) {
		emit(level, position, effect, null);
	}

	public static void emit(Level level, Vec3 position, Identifier effect, @Nullable Quaternionf orientation) {
		if (STORM_LOADED) {
			Storm.emit(level, position, effect, orientation);
		} else {
			var fallback = effect.equals(ModParticleEffects.TWO_STAGE_SMOKE) ? ParticleTypes.SMOKE : ParticleTypes.FIREWORK;
			level.addParticle(fallback, position.x, position.y, position.z, 0.0, 0.025, 0.0);
		}
	}

	private static final class Storm {
		static void emit(Level level, Vec3 position, Identifier effect, @Nullable Quaternionf orientation) {
			ParticleEmitter emitter = new ParticleEmitter(level, position, effect);
			if (orientation != null) {
				emitter.getVars().setValue("variable.rgf_fuse_size_bonus", instance -> 0.045F);
				emitter.setLocalSpace(new Matrix4x3f().rotation(orientation), false);
			}
			MolangParticleEngine.INSTANCE.addEmitter(emitter);
		}
	}
}
