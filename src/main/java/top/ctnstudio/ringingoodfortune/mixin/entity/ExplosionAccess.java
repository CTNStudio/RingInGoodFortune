package top.ctnstudio.ringingoodfortune.mixin.entity;

import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Explosion.class)
public interface ExplosionAccess {
	@Accessor("radius")
	float ringInGoodFortune$radius();
}
