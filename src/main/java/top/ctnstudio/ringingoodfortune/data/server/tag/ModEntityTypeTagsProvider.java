package top.ctnstudio.ringingoodfortune.data.server.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.registry.ModEntityTypeTags;
import top.ctnstudio.ringingoodfortune.registry.ModEntityTypes;

import java.util.concurrent.CompletableFuture;

public final class ModEntityTypeTagsProvider extends EntityTypeTagsProvider {
	public ModEntityTypeTagsProvider(
			PackOutput output,
			CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries, RingInGoodFortune.MOD_ID);
	}

	@Override
	protected void addTags(HolderLookup.@NotNull Provider lookup) {
		tag(ModEntityTypeTags.PHYSICAL_FIRECRACKERS).add(
				ModEntityTypes.THROWN_FIRECRACKER.get(), ModEntityTypes.BIG_FIRECRACKERS.get(),
				ModEntityTypes.TWO_STAGE_FIRECRACKER.get(), ModEntityTypes.FIRECRACKER_STRING.get(),
				ModEntityTypes.EXPLOSIVE_BAMBOO.get());
		tag(ModEntityTypeTags.FIRECRACKERS).addTag(ModEntityTypeTags.PHYSICAL_FIRECRACKERS)
				.add(ModEntityTypes.THROWN_SNAP_CRACKER.get());
		tag(ModEntityTypeTags.PHYSICAL_FIREWORKS).add(ModEntityTypes.FESTIVAL_FIREWORK.get(),
				ModEntityTypes.RIDEABLE_FIREWORK.get(), ModEntityTypes.FIREWORK_ROCKET.get());
		tag(ModEntityTypeTags.FIREWORKS).addTag(ModEntityTypeTags.PHYSICAL_FIREWORKS);
		tag(ModEntityTypeTags.PYROTECHNICS).addTag(ModEntityTypeTags.FIRECRACKERS).addTag(ModEntityTypeTags.FIREWORKS);
		tag(ModEntityTypeTags.PHYSICS_BODIES)
				.addTag(ModEntityTypeTags.PHYSICAL_FIRECRACKERS)
				.addTag(ModEntityTypeTags.PHYSICAL_FIREWORKS)
				.add(ModEntityTypes.FLYING_BASIN.get(), ModEntityTypes.PHYSICS_ITEM.get());

		tag(ModEntityTypeTags.FRIGHTENED_BY_FIRECRACKERS)
				.addTag(EntityTypeTags.SKELETONS)
				.addTag(EntityTypeTags.ZOMBIES)
				.add(EntityType.CREEPER);
	}
}
