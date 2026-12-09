package io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerItem;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.util.entity.PropInteractionUtil;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload.Style;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerScheduler;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FuseExposure;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerTrajectoryUtil;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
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
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ThrownFirecracker extends PhysicsPropEntity implements GeoEntity {
    private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache(this);
    private static final String ITEM_TAG = "Item";
    private static final String OWNER_TAG = "Owner";

    private static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK = SynchedEntityData.defineId(
            ThrownFirecracker.class, EntityDataSerializers.ITEM_STACK);

    @Nullable
    private UUID ownerUuid;
    private boolean queued;

    public ThrownFirecracker(EntityType<? extends ThrownFirecracker> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ITEM_STACK, new ItemStack(ModItems.FIRECRACKER.get()));
    }

    public ItemStack getItem() {
        ItemStack stack = entityData.get(DATA_ITEM_STACK);
        return stack.isEmpty() ? new ItemStack(ModItems.FIRECRACKER.get()) : stack;
    }

    @Override
    protected Component getTypeName() {
        return getItem().getHoverName();
    }

    public void setItem(ItemStack stack) {
        entityData.set(DATA_ITEM_STACK, stack.isEmpty() ? new ItemStack(ModItems.FIRECRACKER.get()) : stack.copyWithCount(1));
    }

    public boolean isLit() {
        return getItem().has(ModDataComponents.FUSE.get());
    }

    public boolean isMatchCracker() {
        return FirecrackerItem.isMatchCracker(getItem());
    }

    public int fuseDuration() {
        return isMatchCracker() ? FuseState.MATCH_CRACKER_DURATION : FuseState.STANDARD_DURATION;
    }

    public void burst(ServerLevel server, Vec3 pos, @Nullable UUID owner) {
        if (isMatchCracker()) {
            FirecrackerExplosion.burstLight(server, pos, this, owner, Style.MATCH);
        } else if (FirecrackerWaterproof.isFloating(getItem())) {
            FirecrackerExplosion.burst(server, pos, this, owner, Style.WATER);
        } else {
            FirecrackerExplosion.burst(server, pos, this, owner, Style.STANDARD);
        }
    }

    public void setOwner(@Nullable Entity owner) {
        ownerUuid = owner != null ? owner.getUUID() : null;
    }

    @Nullable
    public Entity getOwner() {
        if (ownerUuid != null && level() instanceof ServerLevel server) {
            return server.getEntity(ownerUuid);
        }
        return null;
    }

    public void shootFromRotation(Entity shooter, float xRot, float yRot, float roll, float velocity, float inaccuracy) {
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
        Vec3 shooterMovement = shooter.getKnownMovement();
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
    protected double getPhysicsGravity() {
        return 0.03;
    }

    @Override
    protected @Nullable TagKey<Fluid> floatingFluid() {
        return FirecrackerWaterproof.isFloating(getItem()) ? FluidTags.WATER : null;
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
        super.tick();
        if (!isRemoved() && level() instanceof ServerLevel server) {
            if (FuseIgnitionUtil.isInLavaHazard(server, this)) {
                FuseState fuse = getItem().get(ModDataComponents.FUSE.get());
                UUID blastOwner = fuse != null ? fuse.owner() : ownerUuid;
                Vec3 position = position();
                discard();
                burst(server, position, blastOwner);
                return;
            }
            if (!isLit() && FuseIgnitionUtil.isTouchingFireHazard(server, this)) {
                ItemStack lit = getItem().copyWithCount(1);
                lit.set(ModDataComponents.FUSE.get(), FuseState.ignite(server, ownerUuid, fuseDuration()));
                setItem(lit);
                server.playSound(null, getX(), getY(), getZ(), SoundEvents.FLINTANDSTEEL_USE,
                        SoundSource.BLOCKS, 0.8F, isMatchCracker() ? 1.35F : 1.2F);
            }
            FuseExposure.tickThrown(server, this);
            checkFuse(server);
        }
    }

    @Override
    public ItemStack getPickedResult(HitResult target) {
        ItemStack stack = getItem().copyWithCount(1);
        stack.remove(ModDataComponents.FUSE.get());
        return stack;
    }

    public void checkFuse(ServerLevel server) {
        FuseState fuse = getItem().get(ModDataComponents.FUSE.get());
        if (fuse != null && !queued && fuse.isDue(FuseState.now(server))) {
            queued = true;
            UUID id = fuse.id();
            FirecrackerScheduler.queue(server, () -> settle(server, id));
        }
    }

    private void settle(ServerLevel server, UUID id) {
        queued = false;
        FuseState fuse = getItem().get(ModDataComponents.FUSE.get());
        if (isRemoved() || level() != server || fuse == null || !id.equals(fuse.id())
                || !fuse.isDue(FuseState.now(server))) {
            return;
        }

        Vec3 position = position();
        discard();
        burst(server, position, fuse.owner());
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!isLit() && (held.is(Items.HONEYCOMB) || FirecrackerWaterproof.isUnwaxTool(held))) {
            return PropInteractionUtil.tryWaxOrUnwax(this, player, hand, FirecrackerWaterproof.hasCoating(getItem()),
                    coated -> setItem(coated
                            ? FirecrackerWaterproof.applyCoating(getItem()) : FirecrackerWaterproof.removeCoating(getItem())));
        }
        if (!isLit() && isMatchCracker() && !player.isShiftKeyDown()) {
            if (level() instanceof ServerLevel server) {
                ItemStack lit = getItem().copyWithCount(1);
                lit.set(ModDataComponents.FUSE.get(), FuseState.ignite(server, player.getUUID(), FuseState.MATCH_CRACKER_DURATION));
                setItem(lit);
                ownerUuid = player.getUUID();
                server.playSound(null, getX(), getY(), getZ(), SoundEvents.FLINTANDSTEEL_USE,
                        SoundSource.BLOCKS, 0.9F, 1.35F);
                checkFuse(server);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        if (!isLit() && FuseIgnitionUtil.isIgniter(held)) {
            if (level() instanceof ServerLevel server) {
                ItemStack lit = getItem().copyWithCount(1);
                lit.set(ModDataComponents.FUSE.get(), FuseState.ignite(server, player.getUUID(), fuseDuration()));
                setItem(lit);
                ownerUuid = player.getUUID();
                FuseIgnitionUtil.consumeIgniter(player, hand, held);
                server.playSound(null, getX(), getY(), getZ(), SoundEvents.FLINTANDSTEEL_USE,
                        SoundSource.BLOCKS, 0.8F, isMatchCracker() ? 1.35F : 1.2F);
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
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean skipAttackInteraction(Entity attacker) {
        if (!(attacker instanceof Player player)) {
            return super.skipAttackInteraction(attacker);
        }
        if (!isAirborne()) {
            ItemStack item = getItem().copyWithCount(1);
            FirecrackerBlock block = item.getItem() instanceof FirecrackerItem firecrackerItem
                    && firecrackerItem.getBlock() instanceof FirecrackerBlock firecrackerBlock
                    ? firecrackerBlock : ModBlocks.FIRECRACKER.get();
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
            tag.put(ITEM_TAG, stack.save(registryAccess()));
        }
        if (ownerUuid != null) {
            tag.putUUID(OWNER_TAG, ownerUuid);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(ITEM_TAG)) {
            setItem(ItemStack.parseOptional(registryAccess(), tag.getCompound(ITEM_TAG)));
        }
        ownerUuid = tag.hasUUID(OWNER_TAG) ? tag.getUUID(OWNER_TAG) : null;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animatableCache;
    }
}
