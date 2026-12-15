package top.ctnstudio.ringingoodfortune.mixin.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(FireworkRocketEntity.class)
public interface FireworkRocketInvoker {
	@Invoker("dealExplosionDamage")
	void ringInGoodFortune$damage(ServerLevel level);
}
