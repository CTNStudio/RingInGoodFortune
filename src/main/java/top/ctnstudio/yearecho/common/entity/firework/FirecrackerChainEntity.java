package top.ctnstudio.yearecho.common.entity.firework;

import top.ctnstudio.yearecho.server.firecracker.PyroProgress;
import top.ctnstudio.yearecho.common.decoration.IncenseItem;
import top.ctnstudio.yearecho.common.resource.FireworkLocators;
import top.ctnstudio.yearecho.registry.ModSounds;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;
import top.ctnstudio.yearecho.api.firecracker.ChainIgnitable;
import top.ctnstudio.yearecho.common.entity.physics.PhysicsPropEntity;
import top.ctnstudio.yearecho.common.gameplay.firecracker.fuse.FuseState;
import top.ctnstudio.yearecho.network.clientbound.FirecrackerBurstPayload.Style;
import top.ctnstudio.yearecho.registry.ModBlocks;
import top.ctnstudio.yearecho.registry.ModEntityTypes;
import top.ctnstudio.yearecho.registry.ModItems;
import top.ctnstudio.yearecho.server.firecracker.FirecrackerExplosion;
import top.ctnstudio.yearecho.util.collision.EntityContactBoxes;
import top.ctnstudio.yearecho.util.entity.PropInteractionUtil;
import top.ctnstudio.yearecho.util.firecracker.FirecrackerWaterproof;
import top.ctnstudio.yearecho.util.firecracker.FuseIgnitionUtil;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public final class FirecrackerChainEntity extends PhysicsPropEntity implements GeoEntity, ChainIgnitable {
	public static final int STRING_CRACKER_COUNT = FireworkLocators.BURSTS.size();
	public static final int STRING_POP_INTERVAL_TICKS = 2;
	private static final String ITEM_TAG = "Item";
	private static final String BURNING_TAG = "Burning";
	private static final String POPPED_COUNT_TAG = "PoppedCount";
	private static final String NEXT_POP_DELAY_TAG = "NextPopDelay";
	private static final String OWNER_TAG = "Owner";
	private static final long UNSET_CHAIN_TRIGGER_TICK = Long.MIN_VALUE;
	private static final String CHAIN_TRIGGER_TICK_TAG = "ChainTriggerTick";

	private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(
			FirecrackerChainEntity.class, EntityDataSerializers.ITEM_STACK);
	private static final EntityDataAccessor<Boolean> BURNING = SynchedEntityData.defineId(
			FirecrackerChainEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> POPPED_COUNT = SynchedEntityData.defineId(
			FirecrackerChainEntity.class, EntityDataSerializers.INT);

	private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache(this);
	private int nextPopDelay;
	private long chainTriggerTick = UNSET_CHAIN_TRIGGER_TICK;
	@Nullable
	private UUID burnOwner;
	private UUID slimePlacer;

	public void markSlimePlacement(UUID placer) {
		slimePlacer = placer;
	}

	public FirecrackerChainEntity(EntityType<? extends FirecrackerChainEntity> type, Level level) {
		super(type, level);
	}

	public static FirecrackerChainEntity create(Level level, ItemStack stack) {
		EntityType<FirecrackerChainEntity> type = ModEntityTypes.FIRECRACKER_CHAIN.get();
		FirecrackerChainEntity entity = new FirecrackerChainEntity(type, level);
		entity.setItem(stack);
		return entity;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(ITEM, ItemStack.EMPTY);
		builder.define(BURNING, false);
		builder.define(POPPED_COUNT, 0);
	}

	public boolean isBurning() {
		return entityData.get(BURNING);
	}

	public int getPoppedCount() {
		return entityData.get(POPPED_COUNT);
	}

	public AABB localContactBounds() {
		return ModEntityTypes.FIRECRACKER_CHAIN_BOUNDS;
	}

	public double modelHeight() {
		return localContactBounds().getYsize();
	}

	public Vec3 localTop() {
		return new Vec3(0.0, modelHeight(), 0.0);
	}

	private void setItem(ItemStack stack) {
		entityData.set(ITEM, stack.copyWithCount(1));
	}

	public ItemStack recoveryStack() {
		ItemStack item = entityData.get(ITEM);
		if (!item.isEmpty()) {
			return item.copyWithCount(1);
		}
		return new ItemStack(ModItems.FIRECRACKER_CHAIN.get());
	}

	public void ignite(ServerLevel server, @Nullable UUID owner) {
		if (isRemoved() || isBurning()) {
			return;
		}
		this.burnOwner = owner;
		ModSounds.ignite(server, this);
		entityData.set(BURNING, true);
		PyroProgress.entityLit(this, burnOwner);
		entityData.set(POPPED_COUNT, 0);
		this.nextPopDelay = STRING_POP_INTERVAL_TICKS;
	}

	public void igniteForChain(ServerLevel server, @Nullable UUID owner) {
		igniteForChainDetonation(server, owner);
	}

	@Override
	public void armChainFuse(ServerLevel server, @Nullable UUID owner, long targetTick) {
		if (isRemoved() || isBurning()) {
			return;
		}
		if (owner != null) {
			burnOwner = owner;
		}
		entityData.set(BURNING, true);
		PyroProgress.entityLit(this, burnOwner);
		entityData.set(POPPED_COUNT, 0);
		nextPopDelay = STRING_POP_INTERVAL_TICKS;
		if (chainTriggerTick == UNSET_CHAIN_TRIGGER_TICK || targetTick < chainTriggerTick) {
			chainTriggerTick = targetTick;
		}
	}

	public void detonateNow(ServerLevel server, @Nullable UUID owner) {
		if (isRemoved()) {
			return;
		}
		ignite(server, owner);
	}

	@Override
	protected void afterPhysicsTick() {
		if (isRemoved() || !(level() instanceof ServerLevel server)) {
			return;
		}
		if (!isBurning() && FuseIgnitionUtil.isInLavaHazard(server, this)) {
			detonateNow(server, burnOwner);
			return;
		}
		if (chainTriggerTick != UNSET_CHAIN_TRIGGER_TICK) {
			if (FuseState.now(server) < chainTriggerTick) {
				return;
			}
			chainTriggerTick = UNSET_CHAIN_TRIGGER_TICK;
		}
		if (!isBurning() && FuseIgnitionUtil.isTouchingFireHazard(server, this)) {
			ignite(server, burnOwner);
		}
		if (!isBurning()) {
			return;
		}
		if (nextPopDelay > 0 && --nextPopDelay > 0) {
			return;
		}
		int popped = getPoppedCount();
		if (popped >= STRING_CRACKER_COUNT) {
			discard();
			return;
		}
		Vec3 popPos = EntityContactBoxes.localToWorldPosition(this, FireworkLocators.BURSTS.get(popped), 1.0F);
		boolean finale = popped == STRING_CRACKER_COUNT - 1;
		entityData.set(POPPED_COUNT, popped + 1);
		if (popped == 0) {
			PyroProgress.stringPop(server, this, burnOwner);
			if (isGlued()) PyroProgress.award(server, slimePlacer, "slime_glue_wall_ceiling");
		}
		FirecrackerExplosion.burstLight(server, popPos, this, burnOwner, finale ? Style.STRING_FINALE : Style.STRING_POP);
		if (finale) {
			discard();
		} else {
			nextPopDelay = STRING_POP_INTERVAL_TICKS;
		}
	}

	@Override
	public boolean hurtServer(ServerLevel server, DamageSource source, float amount) {
		return false;
	}

	@Override
	public boolean skipAttackInteraction(@NotNull Entity attacker) {
		if (!(attacker instanceof Player player)) {
			return super.skipAttackInteraction(attacker);
		}
		if (!isAirborne() && !isBurning()) {
			var block = ModBlocks.FIRECRACKER_CHAIN;
			PropInteractionUtil.breakByPlayer(this, player, recoveryStack(), block.get().defaultBlockState(),
					SoundEvents.BAMBOO_BREAK, 0.7F, 1.0F);
		}
		return true;
	}

	@Override
	public ItemStack getPickResult() {
		return recoveryStack();
	}

	@Override
	public @NotNull InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand, Vec3 hitPosition) {
		if (isRemoved() || player.isSpectator() || isBurning()) {
			return InteractionResult.PASS;
		}
		ItemStack stack = player.getItemInHand(hand);
		ItemStack item = recoveryStack();
		InteractionResult waxing = PropInteractionUtil.tryWaxOrUnwax(this, player, hand,
				FirecrackerWaterproof.hasCoating(item), coated -> setItem(coated
						? FirecrackerWaterproof.applyCoating(item) : FirecrackerWaterproof.removeCoating(item)));
		if (waxing.consumesAction()) {
			return waxing;
		}
		if (FuseIgnitionUtil.isIgniter(stack)) {
			if (level() instanceof ServerLevel server) {
				if (IncenseItem.isLit(stack)) IncenseItem.litCracker(player);
				FuseIgnitionUtil.consumeIgniter(player, hand, stack);
				ignite(server, player.getUUID());
			}
			return InteractionResult.SUCCESS;
		}
		if (PropInteractionUtil.hasPendingOffhandIgnition(player, hand)) {
			return InteractionResult.PASS;
		}
		return PropInteractionUtil.recover(this, player, hand, item, SoundEvents.BAMBOO_BREAK, 0.7F, 1.0F);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput values) {
		super.readAdditionalSaveData(values);
		CompoundTag tag = values.read("simple_firework_entity", CompoundTag.CODEC).orElseGet(CompoundTag::new);
		values.read(ITEM_TAG, ItemStack.CODEC).ifPresent(this::setItem);
		entityData.set(BURNING, tag.getBooleanOr(BURNING_TAG, false));
		entityData.set(POPPED_COUNT, Math.max(0, Math.min(STRING_CRACKER_COUNT, tag.getIntOr(POPPED_COUNT_TAG, 0))));
		nextPopDelay = tag.getIntOr(NEXT_POP_DELAY_TAG, 0);
		burnOwner = tag.read(OWNER_TAG, UUIDUtil.CODEC).orElse(null);
		slimePlacer = tag.read("SlimePlacer", UUIDUtil.CODEC).orElse(null);
		chainTriggerTick = tag.contains(CHAIN_TRIGGER_TICK_TAG)
				? tag.getLongOr(CHAIN_TRIGGER_TICK_TAG, 0L) : UNSET_CHAIN_TRIGGER_TICK;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput values) {
		super.addAdditionalSaveData(values);
		CompoundTag tag = new CompoundTag();
		values.store(ITEM_TAG, ItemStack.CODEC, recoveryStack());
		tag.putBoolean(BURNING_TAG, isBurning());
		tag.putInt(POPPED_COUNT_TAG, getPoppedCount());
		tag.putInt(NEXT_POP_DELAY_TAG, nextPopDelay);
		if (chainTriggerTick != UNSET_CHAIN_TRIGGER_TICK) {
			tag.putLong(CHAIN_TRIGGER_TICK_TAG, chainTriggerTick);
		}
		if (burnOwner != null) {
			tag.store(OWNER_TAG, UUIDUtil.CODEC, burnOwner);
		}
		if (slimePlacer != null) {
			tag.store("SlimePlacer", UUIDUtil.CODEC, slimePlacer);
		}
		values.store("simple_firework_entity", CompoundTag.CODEC, tag);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animatableCache;
	}
}
