package top.ctnstudio.ringingoodfortune.common.entity.firework;

import top.ctnstudio.ringingoodfortune.registry.ModSounds;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;
import top.ctnstudio.ringingoodfortune.api.firecracker.ChainIgnitable;
import top.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock;
import top.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock.Kind;
import top.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import top.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import top.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload.Style;
import top.ctnstudio.ringingoodfortune.registry.ModBlocks;
import top.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import top.ctnstudio.ringingoodfortune.registry.ModItems;
import top.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;
import top.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import top.ctnstudio.ringingoodfortune.util.entity.PropInteractionUtil;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import top.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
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

public final class SimpleFireworkEntity extends PhysicsPropEntity implements GeoEntity, ChainIgnitable {
	public static final int STRING_CRACKER_COUNT = 8;
	private static final int STRING_POP_INTERVAL_TICKS = 3;
	private static final double[] STRING_CRACKER_Y = {
			2.0 / 16.0,
			4.0 / 16.0,
			6.0 / 16.0,
			8.0 / 16.0,
			10.0 / 16.0,
			12.0 / 16.0,
			13.0 / 16.0,
			14.0 / 16.0
	};
	private static final String ITEM_TAG = "Item";
	private static final String BURNING_TAG = "Burning";
	private static final String POPPED_COUNT_TAG = "PoppedCount";
	private static final String NEXT_POP_DELAY_TAG = "NextPopDelay";
	private static final String OWNER_TAG = "Owner";
	private static final long UNSET_CHAIN_TRIGGER_TICK = Long.MIN_VALUE;
	private static final String CHAIN_TRIGGER_TICK_TAG = "ChainTriggerTick";

	private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(
			SimpleFireworkEntity.class, EntityDataSerializers.ITEM_STACK);
	private static final EntityDataAccessor<Boolean> BURNING = SynchedEntityData.defineId(
			SimpleFireworkEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> POPPED_COUNT = SynchedEntityData.defineId(
			SimpleFireworkEntity.class, EntityDataSerializers.INT);

	private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache(this);
	private int nextPopDelay;
	private long chainTriggerTick = UNSET_CHAIN_TRIGGER_TICK;
	@Nullable
	private UUID burnOwner;

	public SimpleFireworkEntity(EntityType<? extends SimpleFireworkEntity> type, Level level) {
		super(type, level);
	}

	public static SimpleFireworkEntity create(Level level, ItemStack stack) {
		EntityType<SimpleFireworkEntity> type = stack.is(ModItems.FIRECRACKER_STRING.get())
				? ModEntityTypes.FIRECRACKER_STRING.get() : ModEntityTypes.EXPLOSIVE_BAMBOO.get();
		SimpleFireworkEntity entity = new SimpleFireworkEntity(type, level);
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

	public Kind kind() {
		return getType() == ModEntityTypes.FIRECRACKER_STRING.get() ? Kind.FIRECRACKER_STRING : Kind.EXPLOSIVE_BAMBOO;
	}

	public AABB localContactBounds() {
		return kind() == Kind.FIRECRACKER_STRING
				? ModEntityTypes.FIRECRACKER_STRING_BOUNDS : ModEntityTypes.EXPLOSIVE_BAMBOO_BOUNDS;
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
		return new ItemStack(kind() == Kind.FIRECRACKER_STRING
				? ModItems.FIRECRACKER_STRING.get() : ModItems.EXPLOSIVE_BAMBOO.get());
	}

	public void ignite(ServerLevel server, @Nullable UUID owner) {
		if (isRemoved()) {
			return;
		}
		if (kind() == Kind.EXPLOSIVE_BAMBOO) {
			detonateNow(server, owner);
			return;
		}
		if (isBurning()) {
			return;
		}
		this.burnOwner = owner;
		ModSounds.ignite(server, this);
		entityData.set(BURNING, true);
		entityData.set(POPPED_COUNT, 0);
		this.nextPopDelay = 0;
	}

	public void igniteForChain(ServerLevel server, @Nullable UUID owner) {
		igniteForChainDetonation(server, owner);
	}

	@Override
	public void armChainFuse(ServerLevel server, @Nullable UUID owner, long targetTick) {
		boolean string = kind() == Kind.FIRECRACKER_STRING;
		if (isRemoved() || (string && isBurning())) {
			return;
		}
		if (owner != null) {
			burnOwner = owner;
		}
		entityData.set(BURNING, true);
		if (string) {
			entityData.set(POPPED_COUNT, 0);
			nextPopDelay = 0;
		}
		if (chainTriggerTick == UNSET_CHAIN_TRIGGER_TICK || targetTick < chainTriggerTick) {
			chainTriggerTick = targetTick;
		}
	}

	public void detonateNow(ServerLevel server, @Nullable UUID owner) {
		if (isRemoved()) {
			return;
		}
		if (kind() == Kind.EXPLOSIVE_BAMBOO) {
			Vec3 origin = EntityContactBoxes.localToWorldPosition(this, new Vec3(0.0, 0.375, 0.0), 1.0F);
			discard();
			SimpleFireworkBlock.trigger(Kind.EXPLOSIVE_BAMBOO, server, origin, owner);
			return;
		}
		ignite(server, owner);
	}

	@Override
	public void tick() {
		super.tick();
		if (isRemoved() || !(level() instanceof ServerLevel server)) {
			return;
		}
		if (FuseIgnitionUtil.isInLavaHazard(server, this)) {
			detonateNow(server, burnOwner);
			return;
		}
		if (chainTriggerTick != UNSET_CHAIN_TRIGGER_TICK) {
			if (FuseState.now(server) < chainTriggerTick) {
				return;
			}
			chainTriggerTick = UNSET_CHAIN_TRIGGER_TICK;
			if (kind() == Kind.EXPLOSIVE_BAMBOO) {
				detonateNow(server, burnOwner);
				return;
			}
		}
		if (!isBurning() && FuseIgnitionUtil.isTouchingFireHazard(server, this)) {
			ignite(server, burnOwner);
		}
		if (!isBurning() || kind() != Kind.FIRECRACKER_STRING) {
			return;
		}
		if (nextPopDelay > 0) {
			nextPopDelay--;
			return;
		}
		int popped = getPoppedCount();
		if (popped >= STRING_CRACKER_COUNT) {
			discard();
			return;
		}
		double localY = STRING_CRACKER_Y[popped];
		double jitterX = (server.getRandom().nextDouble() - 0.5) * 0.24;
		double jitterZ = (server.getRandom().nextDouble() - 0.5) * 0.24;
		Vec3 popPos = EntityContactBoxes.localToWorldPosition(this, new Vec3(jitterX, localY, jitterZ), 1.0F);
		boolean finale = popped == STRING_CRACKER_COUNT - 1;
		entityData.set(POPPED_COUNT, popped + 1);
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
			var block = kind() == Kind.FIRECRACKER_STRING ? ModBlocks.FIRECRACKER_STRING : ModBlocks.EXPLOSIVE_BAMBOO;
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
		entityData.set(POPPED_COUNT, tag.getIntOr(POPPED_COUNT_TAG, 0));
		nextPopDelay = tag.getIntOr(NEXT_POP_DELAY_TAG, 0);
		burnOwner = tag.read(OWNER_TAG, UUIDUtil.CODEC).orElse(null);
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
