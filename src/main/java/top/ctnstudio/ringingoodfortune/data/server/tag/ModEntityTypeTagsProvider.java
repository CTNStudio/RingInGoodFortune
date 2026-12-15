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
				RGFEntityTypes.FIRECRACKER_NORMAL.get(), RGFEntityTypes.FIRECRACKER_LARGE.get(),
				RGFEntityTypes.FIRECRACKER_TWO_STAGE.get(), RGFEntityTypes.FIRECRACKER_CHAIN.get());
		tag(RGFEntityTypeTags.FIRECRACKERS).addTag(RGFEntityTypeTags.PHYSICAL_FIRECRACKERS)
				.add(RGFEntityTypes.FIRECRACKER_SNAP.get());
		tag(RGFEntityTypeTags.PHYSICAL_FIREWORKS).add(RGFEntityTypes.FIREWORK_TUBE_LONG.get(), RGFEntityTypes.FIREWORK_TUBE_NORMAL.get(),
				RGFEntityTypes.FIREWORK_TUBE_LARGE.get(), RGFEntityTypes.FIREWORK_ROCKET.get());
		tag(RGFEntityTypeTags.FIREWORKS).addTag(RGFEntityTypeTags.FIRECRACKERS).addTag(RGFEntityTypeTags.PHYSICAL_FIREWORKS);
		tag(RGFEntityTypeTags.PYROTECHNICS).addTag(RGFEntityTypeTags.FIREWORKS);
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
