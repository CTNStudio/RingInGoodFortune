package top.ctnstudio.ringingoodfortune.common.blockentity.geo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;
import top.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import top.ctnstudio.ringingoodfortune.registry.RGFBlockEntityTypes;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class GeoPropBlockEntity extends BlockEntity implements GeoBlockEntity {
	private static final String FIREWORKS_TAG = "Fireworks";
	private static final Map<Block, ResourceLocation> MODEL_CACHE = new ConcurrentHashMap<>();
	private static final Map<Block, ResourceLocation> TEXTURE_CACHE = new ConcurrentHashMap<>();

	private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache(this);
	@Nullable
	private Fireworks fireworks;

	public GeoPropBlockEntity(BlockPos pos, BlockState state) {
		this(RGFBlockEntityTypes.GEO_PROP.get(), pos, state);
	}

	protected GeoPropBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	private static ResourceLocation resolveModelResource(Block block) {
		return ModGeoResources.model(BuiltInRegistries.BLOCK.getKey(block));
	}

	private static ResourceLocation resolveTextureResource(Block block) {
		return ModGeoResources.texture(BuiltInRegistries.BLOCK.getKey(block));
	}

	@Nullable
	public Fireworks getFireworks() {
		return fireworks;
	}

	public void setFireworks(@Nullable Fireworks fireworks) {
		this.fireworks = fireworks;
		setChanged();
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

	@Override
	protected void collectImplicitComponents(DataComponentMap.@NotNull Builder components) {
		super.collectImplicitComponents(components);
		if (fireworks != null) {
			components.set(DataComponents.FIREWORKS, fireworks);
		}
	}

	@Override
	protected void applyImplicitComponents(@NotNull DataComponentInput components) {
		super.applyImplicitComponents(components);
		fireworks = components.get(DataComponents.FIREWORKS);
	}

	@SuppressWarnings("deprecation")
	@Override
	public void removeComponentsFromTag(@NotNull CompoundTag tag) {
		super.removeComponentsFromTag(tag);
		tag.remove(FIREWORKS_TAG);
	}

	@Override
	protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
		super.saveAdditional(tag, registries);
		if (fireworks != null) {
			Fireworks.CODEC.encodeStart(NbtOps.INSTANCE, fireworks).result()
					.ifPresent(encoded -> tag.put(FIREWORKS_TAG, encoded));
		}
	}

	@Override
	protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
		super.loadAdditional(tag, registries);
		fireworks = tag.contains(FIREWORKS_TAG)
				? Fireworks.CODEC.parse(NbtOps.INSTANCE, tag.get(FIREWORKS_TAG)).result().orElse(null)
				: null;
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animatableCache;
	}
}
