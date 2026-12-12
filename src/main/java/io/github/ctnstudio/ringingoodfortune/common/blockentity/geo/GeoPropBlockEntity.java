package io.github.ctnstudio.ringingoodfortune.common.blockentity.geo;

import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;
import io.github.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class GeoPropBlockEntity extends BlockEntity implements GeoBlockEntity {
	private static final String FIREWORKS_TAG = "Fireworks";
	private static final Map<Block, Identifier> MODEL_CACHE = new ConcurrentHashMap<>();
	private static final Map<Block, Identifier> TEXTURE_CACHE = new ConcurrentHashMap<>();

	private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache(this);
	@Nullable
	private Fireworks fireworks;

	public GeoPropBlockEntity(BlockPos pos, BlockState state) {
		this(ModBlockEntityTypes.GEO_PROP.get(), pos, state);
	}

	protected GeoPropBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	private static Identifier resolveModelResource(Block block) {
		return ModGeoResources.model(BuiltInRegistries.BLOCK.getKey(block));
	}

	private static Identifier resolveTextureResource(Block block) {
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
		Identifier key = BuiltInRegistries.BLOCK.getKey(getBlockState().getBlock());
		return key.getPath();
	}

	public Identifier getModelResource() {
		return MODEL_CACHE.computeIfAbsent(getBlockState().getBlock(), GeoPropBlockEntity::resolveModelResource);
	}

	public Identifier getTextureResource() {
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
	protected void applyImplicitComponents(@NotNull DataComponentGetter components) {
		super.applyImplicitComponents(components);
		fireworks = components.get(DataComponents.FIREWORKS);
	}

	@SuppressWarnings("deprecation")
	@Override
	public void removeComponentsFromTag(@NotNull ValueOutput tag) {
		super.removeComponentsFromTag(tag);
		tag.discard("geo_prop_block_entity");
	}

	@Override
	protected void saveAdditional(ValueOutput values) {
		super.saveAdditional(values);
		CompoundTag tag = new CompoundTag();
		if (fireworks != null) {
			Fireworks.CODEC.encodeStart(NbtOps.INSTANCE, fireworks).result()
					.ifPresent(encoded -> tag.put(FIREWORKS_TAG, encoded));
		}
		values.store("geo_prop_block_entity", CompoundTag.CODEC, tag);
	}

	@Override
	protected void loadAdditional(ValueInput values) {
		super.loadAdditional(values);
		CompoundTag tag = values.read("geo_prop_block_entity", CompoundTag.CODEC).orElseGet(CompoundTag::new);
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
