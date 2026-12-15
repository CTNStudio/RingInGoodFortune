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
				ModEntityTypes.FIRECRACKER_NORMAL.get(), ModEntityTypes.FIRECRACKER_LARGE.get(),
				ModEntityTypes.FIRECRACKER_TWO_STAGE.get(), ModEntityTypes.FIRECRACKER_CHAIN.get());
		tag(ModEntityTypeTags.FIRECRACKERS).addTag(ModEntityTypeTags.PHYSICAL_FIRECRACKERS)
				.add(ModEntityTypes.FIRECRACKER_SNAP.get());
		tag(ModEntityTypeTags.PHYSICAL_FIREWORKS).add(ModEntityTypes.FIREWORK_TUBE_LONG.get(), ModEntityTypes.FIREWORK_TUBE_NORMAL.get(),
				ModEntityTypes.FIREWORK_TUBE_LARGE.get(), ModEntityTypes.FIREWORK_ROCKET.get());
		tag(ModEntityTypeTags.FIREWORKS).addTag(ModEntityTypeTags.FIRECRACKERS).addTag(ModEntityTypeTags.PHYSICAL_FIREWORKS);
		tag(ModEntityTypeTags.PYROTECHNICS).addTag(ModEntityTypeTags.FIREWORKS);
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
