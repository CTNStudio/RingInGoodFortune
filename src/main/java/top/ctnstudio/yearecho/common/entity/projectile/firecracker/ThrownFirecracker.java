package top.ctnstudio.yearecho.common.entity.projectile.firecracker;

import top.ctnstudio.yearecho.server.firecracker.PyroProgress;
import top.ctnstudio.yearecho.common.decoration.IncenseItem;
import top.ctnstudio.yearecho.util.firecracker.FirecrackerAdhesion;
import top.ctnstudio.yearecho.registry.ModSounds;
import top.ctnstudio.yearecho.util.collision.EntityContactBoxes;
import top.ctnstudio.yearecho.util.collision.OrientedBox;
import top.ctnstudio.yearecho.registry.ModEntityTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;
import top.ctnstudio.yearecho.common.block.firecracker.FirecrackerBlock;
import top.ctnstudio.yearecho.common.entity.physics.PhysicsPropEntity;
import top.ctnstudio.yearecho.common.gameplay.firecracker.fuse.FuseState;
import top.ctnstudio.yearecho.common.item.firecracker.FirecrackerItem;
import top.ctnstudio.yearecho.network.clientbound.FirecrackerBurstPayload.Style;
import top.ctnstudio.yearecho.registry.ModBlocks;
import top.ctnstudio.yearecho.registry.ModDataComponents;
import top.ctnstudio.yearecho.registry.ModItems;
import top.ctnstudio.yearecho.server.firecracker.FirecrackerExplosion;
import top.ctnstudio.yearecho.server.firecracker.FirecrackerScheduler;
import top.ctnstudio.yearecho.server.firecracker.FuseExposure;
import top.ctnstudio.yearecho.util.entity.PropInteractionUtil;
import top.ctnstudio.yearecho.util.firecracker.FirecrackerTrajectoryUtil;
import top.ctnstudio.yearecho.util.firecracker.FirecrackerWaterproof;
import top.ctnstudio.yearecho.util.firecracker.FuseIgnitionUtil;

import java.util.UUID;

public class ThrownFirecracker extends PhysicsPropEntity implements GeoEntity {
	private static final String ITEM_TAG = "Item";
	private static final String OWNER_TAG = "Owner";
	private static final EntityDataAccessor<Integer> LAUNCHER = SynchedEntityData.defineId(
			ThrownFirecracker.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK = SynchedEntityData.defineId(
			ThrownFirecracker.class, EntityDataSerializers.ITEM_STACK);
	private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache(this);
	@Nullable
	private UUID ownerUuid;
	private boolean queued;

	public ThrownFirecracker(EntityType<? extends ThrownFirecracker> type, Level level) {
		super(type, level);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		entityData.define(LAUNCHER, -1);
		entityData.define(DATA_ITEM_STACK, new ItemStack(ModItems.FIRECRACKER_NORMAL.get()));
	}

	public ItemStack getItem() {
		ItemStack stack = entityData.get(DATA_ITEM_STACK);
		return stack.isEmpty() ? new ItemStack(ModItems.FIRECRACKER_NORMAL.get()) : stack;
	}

	public void setItem(ItemStack stack) {
		var fuse = ModDataComponents.FUSE.get(stack);
		if (fuse != null && !isLit() && isAddedToWorld() && level() instanceof ServerLevel server
				&& stack.is(ModItems.FIRECRACKER_NORMAL.get()) && fuse.remaining(FuseState.now(server)) == fuse.duration()) {
			FirecrackerExplosion.sendEffect(server, getBoundingBox().getCenter(), Style.PRIME);
		}
		entityData.set(DATA_ITEM_STACK, stack.isEmpty() ? new ItemStack(ModItems.FIRECRACKER_NORMAL.get()) : stack.copyWithCount(1));
	}

	@Override
	protected @NotNull Component getTypeName() {
		return getItem().getHoverName();
	}

	public boolean isLit() {
		return ModDataComponents.FUSE.has(getItem());
	}

	public boolean isLarge() {
		return getType() == ModEntityTypes.FIRECRACKER_LARGE.get();
	}

	public boolean isMatchCracker() {
		return FirecrackerItem.isMatchCracker(getItem());
	}

	public int fuseDuration() {
		return isMatchCracker() ? FuseState.MATCH_CRACKER_DURATION : FuseState.STANDARD_DURATION;
	}

	public void burst(ServerLevel server, Vec3 pos, @Nullable UUID owner) {
		if (isLarge()) {
			FirecrackerExplosion.burstLargeCracker(server, pos, this, owner);
		} else if (isMatchCracker()) {
			FirecrackerExplosion.burstLight(server, pos, this, owner, Style.MATCH);
		} else {
			FuseState fuse = ModDataComponents.FUSE.get(getItem());
			FirecrackerExplosion.burst(server, pos, this, owner, FirecrackerExplosion.ordinaryStyle(fuse));
		}
	}

	@Nullable
	public Entity getOwner() {
		if (ownerUuid != null && level() instanceof ServerLevel server) {
			return server.getEntity(ownerUuid);
		}
		return null;
	}

	public void setOwner(@Nullable Entity owner) {
		ownerUuid = owner != null ? owner.getUUID() : null;
	}

	@Override
	public boolean ignoresLaunchContact(Entity other) {
		return entityData.get(LAUNCHER) == other.getId();
	}

	private boolean overlapsLauncher(Entity launcher) {
		return launcher != null && launcher.isAlive() && launcher.level() == level()
				&& getBoundingBox().intersects(launcher.getBoundingBox())
				&& EntityContactBoxes.at(this).intersects(OrientedBox.fromAabb(launcher.getBoundingBox()));
	}

	private void updateLaunchContact() {
		int id = entityData.get(LAUNCHER);
		if (id != -1 && !overlapsLauncher(level().getEntity(id))) entityData.set(LAUNCHER, -1);
	}

	public void shootFromRotation(Entity shooter, float xRot, float yRot, float roll, float velocity, float inaccuracy) {
		entityData.set(LAUNCHER, overlapsLauncher(shooter) ? shooter.getId() : -1);
		float dirX = -Mth.sin(yRot * Mth.DEG_TO_RAD) * Mth.cos(xRot * Mth.DEG_TO_RAD);
		float dirY = -Mth.sin((xRot + roll) * Mth.DEG_TO_RAD);
		float dirZ = Mth.cos(yRot * Mth.DEG_TO_RAD) * Mth.cos(xRot * Mth.DEG_TO_RAD);
		Vec3 direction = new Vec3(dirX, dirY, dirZ).normalize();
		if (inaccuracy > 0.0F) {
			direction = direction.add(
					random.triangle(0.0, 0.0172275 * inaccuracy),
					random.triangle(0.0, 0.0172275 * inaccuracy),
					random.triangle(0.0, 0.0172275 * inaccuracy));
		}
		Vec3 shooterMovement = shooter.getDeltaMovement();
		Vec3 launch = direction.scale(velocity)
				.add(shooterMovement.x, shooter.onGround() ? 0.0 : shooterMovement.y, shooterMovement.z);
		setDeltaMovement(launch);
		setOnGround(false);
		this.hasImpulse = true;
		this.hurtMarked = true;
		setAirborne(true);
		setAngularVelocity(
				(random.nextFloat() - 0.5F) * 28.0F,
				(random.nextFloat() - 0.5F) * 24.0F,
				(random.nextFloat() - 0.5F) * 28.0F);
	}

	@Override
	protected boolean sticksOnContact() {
		return FirecrackerAdhesion.isSticky(getItem());
	}

	@Override
	protected double getPhysicsGravity() {
		return 0.03;
	}

	@Override
	protected double getAirDrag() {
		return isInWater() ? 0.8 : 0.99;
	}

	@Override
	protected double getBounceRestitution() {
		return FirecrackerTrajectoryUtil.NORMAL_RESTITUTION;
	}

	@Override
	public void tick() {
		if (!level().isClientSide()) updateLaunchContact();
		super.tick();
	}

	@Override
	protected void afterPhysicsTick() {
		if (!level().isClientSide()) updateLaunchContact();
		if (!isRemoved() && level() instanceof ServerLevel server) {
			if (FuseIgnitionUtil.isInLavaHazard(server, this)) {
				FuseState fuse = ModDataComponents.FUSE.get(getItem());
				UUID blastOwner = fuse != null ? fuse.owner() : ownerUuid;
				Vec3 position = position();
				discard();
				burst(server, position, blastOwner);
				return;
			}
			if (!isLit() && FuseIgnitionUtil.isTouchingFireHazard(server, this)) {
				ItemStack lit = getItem().copyWithCount(1);
				ModDataComponents.FUSE.set(lit, FuseState.ignite(server, ownerUuid, fuseDuration()));
				setItem(lit);
				ModSounds.ignite(server, this);
				PyroProgress.lit(server, ownerUuid);
			}
			FuseExposure.tickThrown(server, this);
			checkFuse(server);
		}
	}

	@Override
	public ItemStack getPickedResult(@NotNull HitResult target) {
		ItemStack stack = getItem().copyWithCount(1);
		ModDataComponents.FUSE.remove(stack);
		return stack;
	}

	public void checkFuse(ServerLevel server) {
		FuseState fuse = ModDataComponents.FUSE.get(getItem());
		if (fuse != null && !queued && fuse.isDue(FuseState.now(server))) {
			queued = true;
			UUID id = fuse.id();
			FirecrackerScheduler.queue(server, () -> settle(server, id));
		}
	}

	private void settle(ServerLevel server, UUID id) {
		queued = false;
		FuseState fuse = ModDataComponents.FUSE.get(getItem());
		if (isRemoved() || level() != server || fuse == null || !id.equals(fuse.id())
				|| !fuse.isDue(FuseState.now(server))) {
			return;
		}

		Vec3 position = position();
		discard();
		burst(server, position, fuse.owner());
	}

	@Override
	public @NotNull InteractionResult interact(Player player, @NotNull InteractionHand hand) {
		ItemStack held = player.getItemInHand(hand);
		if (!isLit() && (held.is(Items.HONEYCOMB) || FirecrackerWaterproof.isUnwaxTool(held))) {
			return PropInteractionUtil.tryWaxOrUnwax(this, player, hand, FirecrackerWaterproof.hasCoating(getItem()),
					coated -> setItem(coated
							? FirecrackerWaterproof.applyCoating(getItem()) : FirecrackerWaterproof.removeCoating(getItem())));
		}
		if (!isLit() && isMatchCracker() && !player.isShiftKeyDown()) {
			if (level() instanceof ServerLevel server) {
				ItemStack lit = getItem().copyWithCount(1);
				ModDataComponents.FUSE.set(lit, FuseState.ignite(server, player.getUUID(), FuseState.MATCH_CRACKER_DURATION));
				setItem(lit);
				ownerUuid = player.getUUID();
				ModSounds.ignite(server, this);
				PyroProgress.lit(server, ownerUuid);
				checkFuse(server);
			}
			return InteractionResult.sidedSuccess(level().isClientSide);
		}

		if (!isLit() && FuseIgnitionUtil.isIgniter(held)) {
			if (level() instanceof ServerLevel server) {
				ItemStack lit = getItem().copyWithCount(1);
				ModDataComponents.FUSE.set(lit, FuseState.ignite(server, player.getUUID(), fuseDuration()));
				setItem(lit);
				ownerUuid = player.getUUID();
				if (IncenseItem.isLit(held)) IncenseItem.litCracker(player);
				FuseIgnitionUtil.consumeIgniter(player, hand, held);
				ModSounds.ignite(server, this);
				PyroProgress.lit(server, ownerUuid);
				checkFuse(server);
			}
			return InteractionResult.sidedSuccess(level().isClientSide);
		}

		if (!isLit() && PropInteractionUtil.hasPendingOffhandIgnition(player, hand)) {
			return InteractionResult.PASS;
		}
		return PropInteractionUtil.recover(this, player, hand, getItem().copyWithCount(1),
				SoundEvents.BAMBOO_BREAK, 0.6F, 1.1F);
	}

	@Override
	public boolean ignoreExplosion() {
		return true;
	}

	@Override
	public boolean hurt(@NotNull DamageSource source, float amount) {
		return false;
	}

	@Override
	public boolean skipAttackInteraction(@NotNull Entity attacker) {
		if (!(attacker instanceof Player player)) {
			return super.skipAttackInteraction(attacker);
		}
		if (!isAirborne()) {
			ItemStack item = getItem().copyWithCount(1);
			FirecrackerBlock block = item.getItem() instanceof FirecrackerItem firecrackerItem
					&& firecrackerItem.getBlock() instanceof FirecrackerBlock firecrackerBlock
					? firecrackerBlock : ModBlocks.FIRECRACKER_NORMAL.get();
			PropInteractionUtil.breakByPlayer(this, player, item,
					block.defaultBlockState().setValue(FirecrackerBlock.LIT, isLit()),
					SoundEvents.BAMBOO_BREAK, 0.6F, 1.1F);
		}
		return true;
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		ItemStack stack = getItem();
		if (!stack.isEmpty()) {
			tag.put(ITEM_TAG, stack.save(new CompoundTag()));
		}
		if (ownerUuid != null) {
			tag.putUUID(OWNER_TAG, ownerUuid);
		}
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		if (tag.contains(ITEM_TAG)) {
			setItem(ItemStack.of(tag.getCompound(ITEM_TAG)));
		}
		ownerUuid = tag.hasUUID(OWNER_TAG) ? tag.getUUID(OWNER_TAG) : null;
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animatableCache;
	}
}
