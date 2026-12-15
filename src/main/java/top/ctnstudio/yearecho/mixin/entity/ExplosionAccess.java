package top.ctnstudio.yearecho.mixin.entity;

import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Explosion.class)
public interface ExplosionAccess {
	@Accessor("radius")
	float yearEcho$radius();
}
