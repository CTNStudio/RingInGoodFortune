package top.ctnstudio.ringingoodfortune.mixin.container;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RandomizableContainerBlockEntity.class)
public interface LootTableAccess {
	@Accessor("lootTable")
	ResourceLocation ringInGoodFortune$lootTable();
}
