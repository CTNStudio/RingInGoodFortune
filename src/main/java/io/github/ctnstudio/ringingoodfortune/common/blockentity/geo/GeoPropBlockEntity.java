package io.github.ctnstudio.ringingoodfortune.common.blockentity.geo;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlockEntityTypes;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class GeoPropBlockEntity extends BlockEntity implements GeoBlockEntity {
    private static final String TWO_STAGE_FIRECRACKER_PATH = "two_stage_firecracker";
    private static final ResourceLocation TWO_STAGE_MODEL = ResourceLocation.fromNamespaceAndPath(
            RingInGoodFortune.MOD_ID, "geo/entity/two_stage_firecracker.geo.json");
    private static final ResourceLocation TWO_STAGE_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            RingInGoodFortune.MOD_ID, "textures/entity/two_stage_firecracker.png");

    private static final Map<Block, ResourceLocation> MODEL_CACHE = new ConcurrentHashMap<>();
    private static final Map<Block, ResourceLocation> TEXTURE_CACHE = new ConcurrentHashMap<>();

    private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache(this);

    public GeoPropBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntityTypes.GEO_PROP.get(), pos, state);
    }

    protected GeoPropBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public String getModelPath() {
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(getBlockState().getBlock());
        return key.getPath();
    }

    public ResourceLocation getModelResource() {
        return MODEL_CACHE.computeIfAbsent(getBlockState().getBlock(), GeoPropBlockEntity::resolveModelResource);
    }

    public ResourceLocation getTextureResource() {
        return TEXTURE_CACHE.computeIfAbsent(getBlockState().getBlock(), GeoPropBlockEntity::resolveTextureResource);
    }

    private static ResourceLocation resolveModelResource(Block block) {
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
        if (TWO_STAGE_FIRECRACKER_PATH.equals(key.getPath())) {
            return TWO_STAGE_MODEL;
        }
        return ResourceLocation.fromNamespaceAndPath(key.getNamespace(), "geo/" + key.getPath() + ".geo.json");
    }

    private static ResourceLocation resolveTextureResource(Block block) {
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
        if (TWO_STAGE_FIRECRACKER_PATH.equals(key.getPath())) {
            return TWO_STAGE_TEXTURE;
        }
        return ResourceLocation.fromNamespaceAndPath(key.getNamespace(), "textures/geo/" + key.getPath() + ".png");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // Static 3D Geo prop; no animation controllers required.
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animatableCache;
    }
}
