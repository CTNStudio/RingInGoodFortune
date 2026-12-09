package io.github.ctnstudio.ringingoodfortune.data.server.tag;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.registry.ModItemTags;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

public final class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
            CompletableFuture<TagLookup<Block>> blockTags,
            @Nullable ExistingFileHelper existingFiles) {
        super(output, registries, blockTags, RingInGoodFortune.MOD_ID, existingFiles);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        tag(ModItemTags.FIRECRACKERS).add(ModItems.FIRECRACKER.get(), ModItems.WATER_FIRECRACKER.get(),
                ModItems.MATCH_CRACKER.get(), ModItems.TWO_STAGE_FIRECRACKER.get(), ModItems.SNAP_CRACKER.get(),
                ModItems.FIRECRACKER_STRING.get(), ModItems.EXPLOSIVE_BAMBOO.get());
        tag(ModItemTags.FIREWORKS).add(ModItems.FESTIVAL_FIREWORK.get(), ModItems.BIG_FIREWORK.get(),
                ModItems.TWO_STAGE_FIRECRACKER.get());
        tag(ModItemTags.WAXABLE).add(ModItems.FIRECRACKER.get(), ModItems.WATER_FIRECRACKER.get(),
                ModItems.MATCH_CRACKER.get(), ModItems.SPARKLER.get(), ModItems.FESTIVAL_FIREWORK.get(),
                ModItems.BIG_FIREWORK.get(), ModItems.TWO_STAGE_FIRECRACKER.get());
        tag(ModItemTags.UNWAXABLE).add(ModItems.FIRECRACKER.get(), ModItems.WATER_FIRECRACKER.get(),
                ModItems.MATCH_CRACKER.get(), ModItems.SPARKLER.get(), ModItems.FESTIVAL_FIREWORK.get(),
                ModItems.BIG_FIREWORK.get(), ModItems.TWO_STAGE_FIRECRACKER.get());
    }
}
