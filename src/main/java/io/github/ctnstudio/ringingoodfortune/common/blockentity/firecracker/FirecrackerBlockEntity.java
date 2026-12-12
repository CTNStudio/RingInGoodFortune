package io.github.ctnstudio.ringingoodfortune.common.blockentity.firecracker;

import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseMode;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload.Style;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlockEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerScheduler;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FuseExposure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@SuppressWarnings("deprecation")
public class FirecrackerBlockEntity extends BlockEntity implements GeoBlockEntity {
	private static final String FUSE_TAG = "Fuse";
	private static final String FUEL_TAG = "RemainingFuel";
	private static final String WATERPROOF_TAG = "HoneycombWaterproof";
	private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache(this);
	private boolean honeycombWaterproof;
	@Nullable
	private FuseState fuse;
	private int remainingFuel;
	private boolean queued;

	public FirecrackerBlockEntity(BlockPos position, BlockState state) {
		super(ModBlockEntityTypes.FIRECRACKER.get(), position, state);
	}

	public boolean isWaterproof() {
		return honeycombWaterproof;
	}

	public boolean ignite(ServerLevel server, @Nullable UUID owner) {
		if (fuse != null) {
			return false;
		}

		int duration = getBlockState().getBlock() instanceof FirecrackerBlock firecracker
				? firecracker.fuseDuration() : FuseState.STANDARD_DURATION;
		startFuse(server, FuseState.ignite(server, owner, duration));
		return true;
	}

	public void startFuse(ServerLevel server, FuseState state) {
		fuse = state;
		remainingFuel = state.remaining(FuseState.now(server));
		if (!getBlockState().getValue(FirecrackerBlock.LIT)) {
			server.setBlock(worldPosition, getBlockState().setValue(FirecrackerBlock.LIT, true), Block.UPDATE_ALL);
		}

		setChanged();
		watchOrWake(server);
	}

	private FuseMode mode() {
		return ((FirecrackerBlock) getBlockState().getBlock()).fuseMode();
	}

	@Override
	public void onLoad() {
		super.onLoad();
		if (level instanceof ServerLevel server) {
			watchOrWake(server);
		}
	}

	private void watchOrWake(ServerLevel server) {
		if (fuse != null && mode() == FuseMode.DEADLINE) {
			FirecrackerScheduler.watchPlaced(server, worldPosition, fuse.deadline());
		} else {
			wake(server);
		}
	}

	public void wake(ServerLevel server) {
		if (fuse == null) {
			return;
		}

		int remaining = remaining(server);
		if (remaining <= 0) {
			queue(server);
		} else if (mode() == FuseMode.DEADLINE) {
			FirecrackerScheduler.watchPlaced(server, worldPosition, fuse.deadline());
		}
	}

	public void advance(ServerLevel server) {
		if (fuse == null) {
			return;
		}

		if (!isWaterproof()) {
			Vec3 point = Vec3.atBottomCenterOf(worldPosition.above());
			float chance = FuseExposure.exposure(server, point,
					getBlockState().getShape(server, worldPosition).bounds().move(worldPosition));
			boolean exposed = chance > 0.0F;
			if (exposed != fuse.wasEnvironmentExposed()) {
				if (exposed && splashFuse(server, chance)) {
					return;
				}
				fuse = fuse.withEnvironmentExposed(exposed);
				setChanged();
			}
		}
		if (mode() == FuseMode.DEADLINE) {
			return;
		}

		if (mode() == FuseMode.BLOCK_ENTITY_TICKS && remainingFuel > 0) {
			remainingFuel--;
			setChanged();
		}

		wake(server);
	}

	public boolean splashFuse(ServerLevel server, float chance) {
		if (fuse == null || isWaterproof() || !FuseExposure.roll(server, chance, Vec3.atCenterOf(worldPosition))) {
			return false;
		}
		fuse = null;
		remainingFuel = 0;
		server.setBlock(worldPosition, getBlockState().setValue(FirecrackerBlock.LIT, false), Block.UPDATE_ALL);
		setChanged();
		return true;
	}

	public void accelerateDeadline(ServerLevel server, int reduction) {
		if (fuse == null || mode() != FuseMode.RANDOM_TICK_ACCELERATION || reduction <= 0) {
			return;
		}

		long now = FuseState.now(server);
		if (!fuse.isDue(now)) {
			fuse = fuse.withRemaining(now, Math.max(0, fuse.remaining(now) - reduction));
			setChanged();
		}

		wake(server);
	}

	private int remaining(ServerLevel server) {
		if (fuse == null) {
			return 0;
		}

		return mode() == FuseMode.BLOCK_ENTITY_TICKS
				? remainingFuel : fuse.remaining(FuseState.now(server));
	}

	@Nullable
	public FuseState itemFuse(ServerLevel server) {
		if (fuse != null && mode() == FuseMode.BLOCK_ENTITY_TICKS) {
			return fuse.withRemaining(FuseState.now(server), remainingFuel);
		}

		return fuse;
	}

	private void queue(ServerLevel server) {
		if (queued || fuse == null) {
			return;
		}

		queued = true;
		UUID id = fuse.id();
		FirecrackerScheduler.queue(server, () -> settle(server, id));
	}

	private void settle(ServerLevel server, UUID id) {
		queued = false;
		if (isRemoved()
				|| !server.hasChunkAt(worldPosition)
				|| server.getBlockEntity(worldPosition) != this
				|| fuse == null
				|| !id.equals(fuse.id())
				|| remaining(server) > 0) {
			return;
		}

		UUID owner = fuse.owner();
		boolean matchCracker = getBlockState().is(ModBlocks.MATCH_CRACKER.get());
		boolean waterCracker = getBlockState().is(ModBlocks.WATER_FIRECRACKER.get());
		if (server.removeBlock(worldPosition, false)) {
			if (matchCracker) {
				FirecrackerExplosion.burstLight(server, Vec3.atCenterOf(worldPosition), null, owner, Style.MATCH);
			} else if (waterCracker) {
				FirecrackerExplosion.burst(server, Vec3.atCenterOf(worldPosition), null, owner, Style.WATER);
			} else {
				FirecrackerExplosion.burst(server, Vec3.atCenterOf(worldPosition), null, owner, Style.STANDARD);
			}
		} else {
			FirecrackerScheduler.watchPlaced(server, worldPosition, FuseState.now(server) + 1);
		}
	}

	@Override
	protected void collectImplicitComponents(DataComponentMap.@NotNull Builder components) {
		super.collectImplicitComponents(components);
		if (honeycombWaterproof) {
			components.set(ModDataComponents.HONEYCOMB_WATERPROOF.get(), true);
		}
		FuseState state = level instanceof ServerLevel server ? itemFuse(server) : fuse;
		if (state != null) {
			components.set(ModDataComponents.FUSE.get(), state);
		}
	}

	@Override
	protected void applyImplicitComponents(@NotNull DataComponentGetter components) {
		super.applyImplicitComponents(components);
		honeycombWaterproof = Boolean.TRUE.equals(components.get(ModDataComponents.HONEYCOMB_WATERPROOF.get()));
		fuse = components.get(ModDataComponents.FUSE.get());
	}

	@Override
	public void removeComponentsFromTag(@NotNull ValueOutput tag) {
		super.removeComponentsFromTag(tag);
		tag.discard("firecracker_block_entity");
	}

	@Override
	protected void saveAdditional(ValueOutput values) {
		super.saveAdditional(values);
		CompoundTag tag = new CompoundTag();
		if (honeycombWaterproof) {
			tag.putBoolean(WATERPROOF_TAG, true);
		}
		if (fuse != null) {
			FuseState.CODEC.encodeStart(NbtOps.INSTANCE, fuse).result()
					.ifPresent(encoded -> tag.put(FUSE_TAG, encoded));
			if (mode() == FuseMode.BLOCK_ENTITY_TICKS) {
				tag.putInt(FUEL_TAG, remainingFuel);
			}
		}
		values.store("firecracker_block_entity", CompoundTag.CODEC, tag);
	}

	@Override
	protected void loadAdditional(ValueInput values) {
		super.loadAdditional(values);
		CompoundTag tag = values.read("firecracker_block_entity", CompoundTag.CODEC).orElseGet(CompoundTag::new);
		honeycombWaterproof = tag.getBooleanOr(WATERPROOF_TAG, false);
		fuse = tag.contains(FUSE_TAG) ? FuseState.CODEC.parse(NbtOps.INSTANCE, tag.get(FUSE_TAG)).result().orElse(null) : null;
		remainingFuel = Math.max(0, tag.getIntOr(FUEL_TAG, 0));
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animatableCache;
	}
}
