package top.ctnstudio.ringingoodfortune.client.effect;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4x3f;
import org.joml.Quaternionf;
import org.mesdag.particlestorm.particle.MolangParticleEngine;
import org.mesdag.particlestorm.particle.ParticleEmitter;
import top.ctnstudio.ringingoodfortune.common.resource.ModParticleEffects;

public final class FestivalParticles {
	private static final boolean STORM_LOADED = ModList.get().isLoaded("particlestorm");

	public static void emit(Level level, Vec3 position, ResourceLocation effect) {
		emit(level, position, effect, null);
	}

	public static void emit(Level level, Vec3 position, ResourceLocation effect, @Nullable Quaternionf orientation) {
		if (STORM_LOADED) {
			Storm.emit(level, position, effect, orientation, false);
		} else {
			var fallback = effect.equals(ModParticleEffects.TWO_STAGE_SMOKE) ? ParticleTypes.SMOKE : ParticleTypes.FIREWORK;
			level.addParticle(fallback, position.x, position.y, position.z, 0.0, 0.025, 0.0);
		}
	}

	static void emitSparkler(Level level, Vec3 position) {
		if (STORM_LOADED) {
			Storm.emit(level, position, ModParticleEffects.TWO_STAGE_SPARK, null, true);
		} else {
			var spark = Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.FIREWORK,
					position.x, position.y, position.z, 0, 0.025, 0);
			if (spark != null) spark.scale(0.5F);
		}
	}

	private static final class Storm {
		static void emit(Level level, Vec3 position, ResourceLocation effect, @Nullable Quaternionf orientation, boolean sparkler) {
			ParticleEmitter emitter = new ParticleEmitter(level, position, effect);
			if (sparkler) emitter.getVars().setValue("variable.rgf_size_reduction", instance -> 0.5F);
			if (orientation != null) {
				emitter.getVars().setValue("variable.rgf_fuse_size_bonus", instance -> 0.045F);
				emitter.setLocalSpace(new Matrix4x3f().rotation(orientation), false);
			}
			MolangParticleEngine.INSTANCE.addEmitter(emitter);
		}
	}
}
