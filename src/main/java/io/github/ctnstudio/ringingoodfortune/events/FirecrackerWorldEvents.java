package io.github.ctnstudio.ringingoodfortune.events;

import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.BigFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.FestivalFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock.Kind;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.TwoStageFirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
import io.github.ctnstudio.ringingoodfortune.common.blockentity.geo.GeoPropBlockEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FireworkCarrierEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FestivalFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.RideableFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.SimpleFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.TwoStageFirecrackerEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownSnapCracker;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.placement.PropPlacement;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerPropItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.SnapCrackerItem;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload.Style;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerContainerIndex;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerScheduler;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import io.github.ctnstudio.ringingoodfortune.util.collision.OrientedBox;
import io.github.ctnstudio.ringingoodfortune.util.entity.BasinHeadLandingUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.ExplosionKnockbackEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
public class FirecrackerWorldEvents {
    private static final float MIN_BOW_POWER = 0.15F;
    private static final float BOW_LAUNCH_MULTIPLIER = 2.6F;
    private static final int MAX_CHAIN_DEPTH = 4;
    private static final float CHAIN_DETONATE_CHANCE = 0.30F;
    private static final float CHAIN_IGNITE_THRESHOLD = 0.80F;
    private static final ThreadLocal<Integer> CHAIN_DEPTH = ThreadLocal.withInitial(() -> 0);

    @SubscribeEvent
    public static void arrowLoose(ArrowLooseEvent event) {
        Player player = event.getEntity();
        ItemStack offhand = player.getOffhandItem();
        boolean isFirecracker = offhand.getItem() instanceof FirecrackerItem;
        boolean isSnapCracker = offhand.getItem() instanceof SnapCrackerItem;
        if (!isFirecracker && !isSnapCracker) {
            return;
        }

        float power = BowItem.getPowerForTime(event.getCharge());
        if (power < MIN_BOW_POWER) {
            return;
        }

        event.setCanceled(true);
        Level level = event.getLevel();
        if (!(level instanceof ServerLevel server)) {
            return;
        }

        ItemStack ammo = offhand.copyWithCount(1);
        Holder<Enchantment> flame = server.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.FLAME);
        if (isFirecracker && !ammo.has(ModDataComponents.FUSE.get())) {
            if (FirecrackerItem.isMatchCracker(ammo)) {
                ammo.set(ModDataComponents.FUSE.get(),
                        FuseState.ignite(server, player.getUUID(), FuseState.MATCH_CRACKER_DURATION));
                server.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 0.75F, 1.35F);
            } else if (EnchantmentHelper.getItemEnchantmentLevel(flame, event.getBow()) > 0) {
                ammo.set(ModDataComponents.FUSE.get(), FuseState.ignite(server, player.getUUID()));
            }
        }

        boolean spawned;
        if (isFirecracker) {
            ThrownFirecracker thrown = new ThrownFirecracker(ModEntityTypes.THROWN_FIRECRACKER.get(), server);
            thrown.setOwner(player);
            thrown.setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
            thrown.setItem(ammo);
            thrown.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F,
                    power * BOW_LAUNCH_MULTIPLIER, 0.5F);
            spawned = server.addFreshEntity(thrown);
            if (spawned) {
                thrown.checkFuse(server);
            }
        } else {
            ThrownSnapCracker snap = new ThrownSnapCracker(ModEntityTypes.THROWN_SNAP_CRACKER.get(), server);
            snap.setOwner(player);
            snap.setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
            snap.setItem(ammo);
            snap.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F,
                    power * BOW_LAUNCH_MULTIPLIER, 0.5F);
            spawned = server.addFreshEntity(snap);
        }

        if (spawned) {
            if (!player.getAbilities().instabuild) {
                offhand.shrink(1);
            }
            EquipmentSlot bowSlot = player.getMainHandItem() == event.getBow()
                    ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            event.getBow().hurtAndBreak(1, player, bowSlot);
            server.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F,
                    1.0F / (server.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F);
            if (player instanceof ServerPlayer serverPlayer) {
                ModCriteriaTriggers.BOW_SHOT.get().trigger(serverPlayer);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void rightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (event.getItemStack().getItem() instanceof FirecrackerPropItem && !player.isShiftKeyDown()
                && !player.getOffhandItem().is(Items.SLIME_BALL)) {
            return;
        }
        InteractionResult result = PropPlacement.place(player, event.getHand(), event.getHitVec());
        if (result != InteractionResult.PASS) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }

    @SubscribeEvent
    public static void entityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        Entity target = event.getTarget();
        EntityHitResult hit = new EntityHitResult(target, target.position().add(event.getLocalPos()));
        InteractionResult result = PropPlacement.place(event.getEntity(), event.getHand(), hit);
        if (result != InteractionResult.PASS) {
            event.setCanceled(true);
            event.setCancellationResult(result == InteractionResult.FAIL && event.getLevel().isClientSide
                    ? InteractionResult.CONSUME
                    : result);
        }
    }

    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel server)) {
            return;
        }

        Explosion explosion = event.getExplosion();
        if (explosion.getDirectSourceEntity() instanceof PrimedTnt tnt) {
            FlyingBasinEntity.updateTntBasins(server, tnt);
        }
        Vec3 center = explosion.center();
        float power = Math.max(1.2F, explosion.radius());
        double range = Math.max(3.5, explosion.radius() * 1.4);
        double rangeSqr = range * range;
        ServerPlayer launcher = explosion.getIndirectSourceEntity() instanceof ServerPlayer player ? player : null;

        List<FlyingBasinEntity> basins = server.getEntitiesOfClass(FlyingBasinEntity.class,
                new AABB(center, center).inflate(range),
                basin -> basin.isAlive() && basin.position().distanceToSqr(center) <= rangeSqr);

        for (FlyingBasinEntity basin : basins) {
            OrientedBox basinBox = EntityContactBoxes.at(basin);
            if (center.subtract(BasinHeadLandingUtil.topCenter(basinBox)).dot(BasinHeadLandingUtil.upAxis(basinBox)) <= 0.1) {
                OrientedBox riderZone = BasinHeadLandingUtil.riderZone(basinBox, 0.25, 0.8);
                event.getAffectedEntities().removeIf(entity -> entity != basin
                        && BasinHeadLandingUtil.standsAbove(riderZone, EntityContactBoxes.at(entity)));
            }
        }

        if (explosion.getDirectSourceEntity() instanceof FireworkCarrierEntity carrier) {
            FlyingBasinEntity carried = carrier.carriedBasin();
            if (carried != null) {
                carried.releaseFromFireworkBlast(center, launcher, power);
            }
        }

        for (FlyingBasinEntity basin : basins) {
            basin.launchFromBlast(center, launcher, power);
        }

        List<PhysicsPropEntity> otherProps = server.getEntitiesOfClass(PhysicsPropEntity.class,
                new AABB(center, center).inflate(range),
                prop -> !(prop instanceof FlyingBasinEntity) && prop.isAlive()
                        && !(prop instanceof FireworkCarrierEntity && prop == explosion.getDirectSourceEntity())
                        && prop.position().distanceToSqr(center) <= rangeSqr);
        for (PhysicsPropEntity prop : otherProps) {
            if (prop.applyBlastImpulse(center, power, 1.0F, 1.2F)
                    && prop instanceof FireworkCarrierEntity firework && explosion.getDirectSourceEntity() instanceof PrimedTnt tnt) {
                firework.markTntImpulse(tnt);
            }
        }

        triggerExplosionChainReaction(server, event, explosion, center, launcher);
    }

    private static void triggerExplosionChainReaction(ServerLevel server, ExplosionEvent.Detonate event,
            Explosion explosion, Vec3 center, @Nullable ServerPlayer launcher) {
        int depth = CHAIN_DEPTH.get();
        if (depth >= MAX_CHAIN_DEPTH) {
            return;
        }

        double chainRadius = Math.max(2.0, explosion.radius());
        double chainRadiusSqr = chainRadius * chainRadius;
        UUID ownerUuid = launcher != null ? launcher.getUUID() : null;
        Entity sourceEntity = explosion.getDirectSourceEntity();

        List<BlockPos> candidateBlocks = new ArrayList<>();
        List<BlockPos> candidateContainers = new ArrayList<>();
        int minX = Mth.floor(center.x - chainRadius);
        int maxX = Mth.floor(center.x + chainRadius);
        int minY = Mth.floor(center.y - chainRadius);
        int maxY = Mth.floor(center.y + chainRadius);
        int minZ = Mth.floor(center.z - chainRadius);
        int maxZ = Mth.floor(center.z + chainRadius);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    cursor.set(x, y, z);
                    double dx = x + 0.5 - center.x;
                    double dy = y + 0.5 - center.y;
                    double dz = z + 0.5 - center.z;
                    if (dx * dx + dy * dy + dz * dz > chainRadiusSqr || !server.hasChunkAt(cursor)) {
                        continue;
                    }
                    if (isChainCandidateBlock(server.getBlockState(cursor))) {
                        candidateBlocks.add(cursor.immutable());
                    } else {
                        BlockEntity blockEntity = server.getBlockEntity(cursor);
                        if (FirecrackerContainerIndex.isSupported(blockEntity)) {
                            candidateContainers.add(cursor.immutable());
                        }
                    }
                }
            }
        }

        List<Entity> candidateEntities = server.getEntities(sourceEntity,
                new AABB(center, center).inflate(chainRadius),
                entity -> entity.isAlive() && entity.position().distanceToSqr(center) <= chainRadiusSqr
                        && isChainCandidateEntity(entity));

        if (candidateBlocks.isEmpty() && candidateContainers.isEmpty() && candidateEntities.isEmpty()) {
            return;
        }

        CHAIN_DEPTH.set(depth + 1);
        try {
            for (BlockPos pos : candidateBlocks) {
                if (!server.hasChunkAt(pos)) {
                    continue;
                }
                BlockState state = server.getBlockState(pos);
                if (!isChainCandidateBlock(state)) {
                    continue;
                }
                float roll = server.random.nextFloat();
                if (roll < CHAIN_DETONATE_CHANCE) {
                    event.getAffectedBlocks().removeIf(pos::equals);
                    detonateChainBlock(server, pos, state, ownerUuid);
                } else if (roll < CHAIN_IGNITE_THRESHOLD) {
                    event.getAffectedBlocks().removeIf(pos::equals);
                    igniteChainBlock(server, pos, state, ownerUuid);
                }
            }

            for (BlockPos pos : candidateContainers) {
                if (!server.hasChunkAt(pos)) {
                    continue;
                }
                if (server.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity container
                        && FirecrackerContainerIndex.isSupported(container)) {
                    FirecrackerContainerIndex.triggerByExplosion(server, container, ownerUuid);
                }
            }

            for (Entity entity : candidateEntities) {
                if (!entity.isAlive() || entity.isRemoved() || !isChainCandidateEntity(entity)) {
                    continue;
                }
                float roll = server.random.nextFloat();
                if (roll < CHAIN_DETONATE_CHANCE) {
                    detonateChainEntity(server, entity, ownerUuid);
                } else if (roll < CHAIN_IGNITE_THRESHOLD) {
                    igniteChainEntity(server, entity, ownerUuid);
                }
            }
        } finally {
            if (depth == 0) {
                CHAIN_DEPTH.remove();
            } else {
                CHAIN_DEPTH.set(depth);
            }
        }
    }

    private static boolean isChainCandidateBlock(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof FirecrackerBlock) {
            return !state.getValue(FirecrackerBlock.LIT);
        }
        if (block instanceof FuseWireBlock) {
            return !state.getValue(FuseWireBlock.LIT);
        }
        return block instanceof FestivalFireworkBlock
                || block instanceof BigFireworkBlock
                || block instanceof TwoStageFirecrackerBlock
                || block instanceof SimpleFireworkBlock;
    }

    private static boolean isChainCandidateEntity(Entity entity) {
        if (entity instanceof ThrownFirecracker thrown) {
            return !thrown.isLit();
        }
        if (entity instanceof ThrownSnapCracker) {
            return true;
        }
        if (entity instanceof SimpleFireworkEntity simple) {
            return !simple.isBurning();
        }
        if (entity instanceof FestivalFireworkEntity festival) {
            return !festival.isIgnited();
        }
        if (entity instanceof RideableFireworkEntity rideable) {
            return !rideable.isIgnited();
        }
        if (entity instanceof TwoStageFirecrackerEntity twoStage) {
            return !twoStage.isIgnited();
        }
        if (entity instanceof ItemEntity drop) {
            return FirecrackerContainerIndex.isExplosiveStack(drop.getItem());
        }
        return false;
    }

    private static void detonateChainBlock(ServerLevel server, BlockPos pos, BlockState state, @Nullable UUID owner) {
        Block block = state.getBlock();
        if (block instanceof FirecrackerBlock firecracker) {
            boolean water = state.is(ModBlocks.WATER_FIRECRACKER.get());
            if (server.removeBlock(pos, false)) {
                if (firecracker.isMatchCracker()) {
                    FirecrackerExplosion.burstLight(server, Vec3.atCenterOf(pos), null, owner, Style.MATCH);
                } else if (water) {
                    FirecrackerExplosion.burst(server, Vec3.atCenterOf(pos), null, owner, Style.WATER);
                } else {
                    FirecrackerExplosion.burst(server, Vec3.atCenterOf(pos), null, owner, Style.STANDARD);
                }
            }
            return;
        }
        if (block instanceof FuseWireBlock) {
            FuseWireBlock.ignite(server, pos, null, owner);
            return;
        }
        if (block instanceof SimpleFireworkBlock simple) {
            if (server.removeBlock(pos, false)) {
                if (simple.kind() == Kind.FIRECRACKER_STRING) {
                    SimpleFireworkBlock.spawnBurningString(server, Vec3.atBottomCenterOf(pos), owner);
                } else {
                    SimpleFireworkBlock.trigger(Kind.EXPLOSIVE_BAMBOO, server, Vec3.atCenterOf(pos), owner);
                }
            }
            return;
        }
        GeoPropBlockEntity propBlock = server.getBlockEntity(pos) instanceof GeoPropBlockEntity geo ? geo : null;
        if (block instanceof FestivalFireworkBlock) {
            FestivalFireworkEntity firework = new FestivalFireworkEntity(ModEntityTypes.FESTIVAL_FIREWORK.get(), server);
            firework.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            firework.setWaterproof(state.getValue(FirecrackerWaterproof.COATED));
            if (propBlock != null) {
                firework.setFireworks(propBlock.getFireworks());
            }
            if (firework.replaceBlockAndClaimBasin(server, pos, state)) {
                firework.detonateNow(server, owner);
            }
            return;
        }
        if (block instanceof BigFireworkBlock) {
            RideableFireworkEntity firework = new RideableFireworkEntity(ModEntityTypes.RIDEABLE_FIREWORK.get(), server);
            firework.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            firework.setWaterproof(state.getValue(FirecrackerWaterproof.COATED));
            if (propBlock != null) {
                firework.setFireworks(propBlock.getFireworks());
            }
            if (firework.replaceBlockAndClaimBasin(server, pos, state)) {
                firework.detonateNow(server, owner);
            }
            return;
        }
        if (block instanceof TwoStageFirecrackerBlock) {
            TwoStageFirecrackerEntity firecracker = new TwoStageFirecrackerEntity(
                    ModEntityTypes.TWO_STAGE_FIRECRACKER.get(), server);
            firecracker.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            firecracker.setWaterproof(state.getValue(FirecrackerWaterproof.COATED));
            if (propBlock != null) {
                firecracker.setFireworks(propBlock.getFireworks());
            }
            if (firecracker.replaceBlockAndClaimBasin(server, pos, state)) {
                firecracker.detonateNow(server, owner);
            }
        }
    }

    private static void igniteChainBlock(ServerLevel server, BlockPos pos, BlockState state, @Nullable UUID owner) {
        Block block = state.getBlock();
        if (block instanceof FirecrackerBlock firecracker) {
            if (server.getBlockEntity(pos) instanceof FirecrackerBlockEntity blockEntity) {
                int duration = firecracker.fuseDuration();
                int remaining = 1 + server.random.nextInt(duration);
                FuseState fuse = FuseState.ignite(server, owner, duration).withRemaining(FuseState.now(server), remaining);
                blockEntity.startFuse(server, fuse);
                server.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS,
                        0.8F, firecracker.isMatchCracker() ? 1.35F : 1.2F);
            }
            return;
        }
        if (block instanceof FuseWireBlock) {
            FuseWireBlock.ignite(server, pos, null, owner);
            return;
        }
        if (block instanceof SimpleFireworkBlock simple) {
            if (server.removeBlock(pos, false)) {
                if (simple.kind() == Kind.FIRECRACKER_STRING) {
                    SimpleFireworkBlock.spawnBurningString(server, Vec3.atBottomCenterOf(pos), owner);
                } else {
                    SimpleFireworkBlock.trigger(Kind.EXPLOSIVE_BAMBOO, server, Vec3.atCenterOf(pos), owner);
                }
            }
            return;
        }
        GeoPropBlockEntity propBlock = server.getBlockEntity(pos) instanceof GeoPropBlockEntity geo ? geo : null;
        if (block instanceof FestivalFireworkBlock) {
            FestivalFireworkEntity firework = new FestivalFireworkEntity(ModEntityTypes.FESTIVAL_FIREWORK.get(), server);
            firework.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            firework.setWaterproof(state.getValue(FirecrackerWaterproof.COATED));
            if (propBlock != null) {
                firework.setFireworks(propBlock.getFireworks());
            }
            firework.ignite(owner);
            firework.setFuseTicks(1 + server.random.nextInt(FestivalFireworkEntity.DEFAULT_FUSE_TICKS));
            if (firework.replaceBlockAndClaimBasin(server, pos, state)) {
                server.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 0.9F, 1.2F);
            }
            return;
        }
        if (block instanceof BigFireworkBlock) {
            RideableFireworkEntity firework = new RideableFireworkEntity(ModEntityTypes.RIDEABLE_FIREWORK.get(), server);
            firework.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            firework.setWaterproof(state.getValue(FirecrackerWaterproof.COATED));
            if (propBlock != null) {
                firework.setFireworks(propBlock.getFireworks());
            }
            firework.ignite(owner);
            firework.setFuseTicks(1 + server.random.nextInt(RideableFireworkEntity.DEFAULT_FUSE_TICKS));
            if (firework.replaceBlockAndClaimBasin(server, pos, state)) {
                server.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return;
        }
        if (block instanceof TwoStageFirecrackerBlock) {
            TwoStageFirecrackerEntity firecracker = new TwoStageFirecrackerEntity(
                    ModEntityTypes.TWO_STAGE_FIRECRACKER.get(), server);
            firecracker.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            firecracker.setWaterproof(state.getValue(FirecrackerWaterproof.COATED));
            if (propBlock != null) {
                firecracker.setFireworks(propBlock.getFireworks());
            }
            firecracker.ignite(owner);
            firecracker.setFuseTicks(1 + server.random.nextInt(TwoStageFirecrackerEntity.DEFAULT_FUSE_TICKS));
            if (firecracker.replaceBlockAndClaimBasin(server, pos, state)) {
                server.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 0.9F, 1.2F);
            }
        }
    }

    private static void detonateChainEntity(ServerLevel server, Entity entity, @Nullable UUID owner) {
        if (entity instanceof ThrownFirecracker thrown) {
            Vec3 pos = thrown.position();
            thrown.discard();
            thrown.burst(server, pos, owner);
        } else if (entity instanceof ThrownSnapCracker snap) {
            Vec3 pos = snap.position();
            snap.discard();
            FirecrackerExplosion.burstLight(server, pos, null, owner, Style.SNAP);
        } else if (entity instanceof SimpleFireworkEntity simple) {
            simple.detonateNow(server, owner);
        } else if (entity instanceof FestivalFireworkEntity festival) {
            festival.detonateNow(server, owner);
        } else if (entity instanceof RideableFireworkEntity rideable) {
            rideable.detonateNow(server, owner);
        } else if (entity instanceof TwoStageFirecrackerEntity twoStage) {
            twoStage.detonateNow(server, owner);
        } else if (entity instanceof ItemEntity drop) {
            ItemStack stack = drop.getItem().copy();
            Vec3 pos = drop.position();
            drop.discard();
            detonateDroppedStack(server, pos, stack, owner);
        }
    }

    private static void igniteChainEntity(ServerLevel server, Entity entity, @Nullable UUID owner) {
        if (entity instanceof ThrownFirecracker thrown) {
            int duration = thrown.fuseDuration();
            int remaining = 1 + server.random.nextInt(duration);
            ItemStack lit = thrown.getItem().copyWithCount(1);
            lit.set(ModDataComponents.FUSE.get(),
                    FuseState.ignite(server, owner, duration).withRemaining(FuseState.now(server), remaining));
            thrown.setItem(lit);
            server.playSound(null, thrown.getX(), thrown.getY(), thrown.getZ(), SoundEvents.FLINTANDSTEEL_USE,
                    SoundSource.BLOCKS, 0.8F, thrown.isMatchCracker() ? 1.35F : 1.2F);
            thrown.checkFuse(server);
        } else if (entity instanceof ThrownSnapCracker snap) {
            Vec3 pos = snap.position();
            snap.discard();
            FirecrackerExplosion.burstLight(server, pos, null, owner, Style.SNAP);
        } else if (entity instanceof SimpleFireworkEntity simple) {
            simple.ignite(server, owner);
        } else if (entity instanceof FestivalFireworkEntity festival) {
            festival.ignite(owner);
            festival.setFuseTicks(1 + server.random.nextInt(FestivalFireworkEntity.DEFAULT_FUSE_TICKS));
            server.playSound(null, festival.getX(), festival.getY(), festival.getZ(), SoundEvents.TNT_PRIMED,
                    SoundSource.BLOCKS, 0.9F, 1.2F);
        } else if (entity instanceof RideableFireworkEntity rideable) {
            rideable.ignite(owner);
            rideable.setFuseTicks(1 + server.random.nextInt(RideableFireworkEntity.DEFAULT_FUSE_TICKS));
            server.playSound(null, rideable.getX(), rideable.getY(), rideable.getZ(), SoundEvents.TNT_PRIMED,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
        } else if (entity instanceof TwoStageFirecrackerEntity twoStage) {
            twoStage.ignite(owner);
            twoStage.setFuseTicks(1 + server.random.nextInt(TwoStageFirecrackerEntity.DEFAULT_FUSE_TICKS));
            server.playSound(null, twoStage.getX(), twoStage.getY(), twoStage.getZ(), SoundEvents.TNT_PRIMED,
                    SoundSource.BLOCKS, 0.9F, 1.2F);
        } else if (entity instanceof ItemEntity drop) {
            ItemStack stack = drop.getItem().copy();
            if (stack.getItem() instanceof FirecrackerItem && !stack.has(ModDataComponents.FUSE.get())) {
                int duration = FirecrackerItem.isMatchCracker(stack)
                        ? FuseState.MATCH_CRACKER_DURATION : FuseState.STANDARD_DURATION;
                int remaining = 1 + server.random.nextInt(duration);
                stack.set(ModDataComponents.FUSE.get(),
                        FuseState.ignite(server, owner, duration).withRemaining(FuseState.now(server), remaining));
                drop.setItem(stack);
                FirecrackerScheduler.itemTicked(server, drop);
            } else {
                Vec3 pos = drop.position();
                drop.discard();
                detonateDroppedStack(server, pos, stack, owner);
            }
        }
    }

    private static void detonateDroppedStack(ServerLevel server, Vec3 pos, ItemStack stack, @Nullable UUID owner) {
        if (stack.getItem() instanceof FirecrackerItem) {
            FirecrackerContainerIndex.detonateStackBurst(server, pos, stack.getCount(),
                    FirecrackerItem.isMatchCracker(stack), FirecrackerWaterproof.isFloating(stack), owner);
        } else if (stack.getItem() instanceof SnapCrackerItem) {
            FirecrackerExplosion.burstLight(server, pos, null, owner, Style.SNAP);
        } else if (stack.is(ModItems.FIRECRACKER_STRING.get())) {
            SimpleFireworkBlock.spawnBurningString(server, pos, owner);
        } else if (stack.is(ModItems.EXPLOSIVE_BAMBOO.get())) {
            SimpleFireworkBlock.trigger(Kind.EXPLOSIVE_BAMBOO, server, pos, owner);
        } else if (stack.is(ModItems.BIG_FIREWORK.get())) {
            FirecrackerExplosion.burst(server, pos, null, owner, FirecrackerExplosion.DAMAGE_PEAK);
        } else {
            FirecrackerExplosion.burst(server, pos, null, owner, FirecrackerExplosion.DAMAGE_HEAVY);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onExplosionKnockback(ExplosionKnockbackEvent event) {
        if (event.getLevel() instanceof ServerLevel && event.getAffectedEntity() instanceof FireworkCarrierEntity firework
                && event.getExplosion().getDirectSourceEntity() instanceof PrimedTnt tnt && firework.hasTntImpulse(tnt)) {
            event.setKnockbackVelocity(Vec3.ZERO);
        }
    }

    @SubscribeEvent
    public static void chunkLoaded(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level && event.getChunk() instanceof LevelChunk chunk) {
            FirecrackerScheduler.chunkLoaded(level, chunk.getPos());
        }
    }

    @SubscribeEvent
    public static void chunkUnloaded(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            FirecrackerScheduler.chunkUnloaded(level, event.getChunk().getPos());
        }
    }

    @SubscribeEvent
    public static void itemJoined(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof ItemEntity item) {
            FirecrackerScheduler.itemJoined(level, item);
        }
    }

    public static void itemTicked(EntityTickEvent.Post event) {
        EntityMotionEvents.afterEntityTick(event.getEntity());
        if (event.getEntity() instanceof PrimedTnt tnt && tnt.level() instanceof ServerLevel server
                && BasinHeadLandingEvents.hasProps(server)) {
            FlyingBasinEntity.updateTntBasins(server, tnt);
        }
        if (event.getEntity() instanceof ItemEntity item && item.level() instanceof ServerLevel level) {
            FirecrackerScheduler.itemTicked(level, item);
        }
    }

    @SubscribeEvent
    public static void levelUnloaded(LevelEvent.Unload event) {
        if (event.getLevel() instanceof Level level) {
            BasinHeadLandingEvents.levelUnloaded(level);
        }
        if (event.getLevel() instanceof ServerLevel level) {
            FirecrackerScheduler.levelUnloaded(level);
            EntityMotionEvents.levelUnloaded(level);
            SnapCrackerTickEvents.levelUnloaded(level);
        }
    }

    @SubscribeEvent
    public static void serverStopped(ServerStoppedEvent event) {
        FirecrackerScheduler.serverStopped(event.getServer());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void serverTick(ServerTickEvent.Post event) {
        FirecrackerScheduler.serverTick(event.getServer());
    }

    @EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, value = Dist.DEDICATED_SERVER)
    public static class DedicatedServer {
        @SubscribeEvent
        public static void entityTick(EntityTickEvent.Post event) {
            itemTicked(event);
        }
    }
}
