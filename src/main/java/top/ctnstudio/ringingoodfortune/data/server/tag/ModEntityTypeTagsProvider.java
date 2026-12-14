package top.ctnstudio.ringingoodfortune.data.server.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.registry.RGFEntityTypeTags;
import top.ctnstudio.ringingoodfortune.registry.RGFEntityTypes;

import java.util.concurrent.CompletableFuture;

public final class ModEntityTypeTagsProvider extends EntityTypeTagsProvider {
	public ModEntityTypeTagsProvider(
			PackOutput output,
			CompletableFuture<HolderLookup.Provider> registries,
			ExistingFileHelper existingFiles) {
		super(output, registries, RingInGoodFortune.MOD_ID, existingFiles);
	}

	@Override
	protected void addTags(HolderLookup.@NotNull Provider lookup) {
		tag(RGFEntityTypeTags.PHYSICAL_FIRECRACKERS).add(
				RGFEntityTypes.THROWN_FIRECRACKER.get(), RGFEntityTypes.BIG_FIRECRACKERS.get(),
				RGFEntityTypes.TWO_STAGE_FIRECRACKER.get(), RGFEntityTypes.FIRECRACKER_STRING.get(),
				RGFEntityTypes.EXPLOSIVE_BAMBOO.get());
		tag(RGFEntityTypeTags.FIRECRACKERS).addTag(RGFEntityTypeTags.PHYSICAL_FIRECRACKERS)
				.add(RGFEntityTypes.THROWN_SNAP_CRACKER.get());
		tag(RGFEntityTypeTags.PHYSICAL_FIREWORKS).add(RGFEntityTypes.FESTIVAL_FIREWORK.get(),
				RGFEntityTypes.RIDEABLE_FIREWORK.get(), RGFEntityTypes.FIREWORK_ROCKET.get());
		tag(RGFEntityTypeTags.FIREWORKS).addTag(RGFEntityTypeTags.PHYSICAL_FIREWORKS);
		tag(RGFEntityTypeTags.PYROTECHNICS).addTag(RGFEntityTypeTags.FIRECRACKERS).addTag(RGFEntityTypeTags.FIREWORKS);
		tag(RGFEntityTypeTags.PHYSICS_BODIES)
				.addTag(RGFEntityTypeTags.PHYSICAL_FIRECRACKERS)
				.addTag(RGFEntityTypeTags.PHYSICAL_FIREWORKS)
				.add(RGFEntityTypes.FLYING_BASIN.get(), RGFEntityTypes.PHYSICS_ITEM.get());

		tag(RGFEntityTypeTags.FRIGHTENED_BY_FIRECRACKERS)
				.addTag(EntityTypeTags.SKELETONS)
				.addTag(EntityTypeTags.ZOMBIES)
				.add(EntityType.CREEPER);
	}
}
