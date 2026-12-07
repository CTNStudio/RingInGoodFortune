package io.github.ctnstudio.ringingoodfortune.events;

import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.BigFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.FestivalFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.TwoStageFirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FireworkCarrierEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FestivalFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.RideableFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.TwoStageFirecrackerEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownSnapCracker;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.IronBasinItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.SnapCrackerItem;
import io.github.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerScheduler;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import io.github.ctnstudio.ringingoodfortune.util.collision.OrientedBox;
import io.github.ctnstudio.ringingoodfortune.util.entity.BasinHeadLandingUtil;
import io.github.ctnstudio.ringingoodfortune.util.entity.PropInteractionUtil;
import io.github.ctnstudio.ringingoodfortune.util.entity.TntBasinContact;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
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
        ItemStack stack = event.getItemStack();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        Player player = event.getEntity();
        Direction face = event.getFace() != null ? event.getFace() : Direction.UP;

        if (recoverPlacedBlock(event, player, level, pos)) {
            return;
        }

        if (isBasinItem(stack)) {
            if (face != Direction.UP || !canPlaceBasin(player, level, pos)
                    || stack.is(Items.BUCKET) && shouldUseVanillaBucket(level, player, pos)) {
                return;
            }

            var shape = level.getBlockState(pos).getCollisionShape(level, pos, CollisionContext.of(player));
            if (shape.isEmpty()) {
                return;
            }

            AABB top = shape.bounds();
            Vec3 spawnPos = new Vec3(pos.getX() + top.getCenter().x, pos.getY() + top.maxY,
                    pos.getZ() + top.getCenter().z);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            if (level instanceof ServerLevel server) {
                spawnBasin(server, player, stack, spawnPos, null);
            }
            return;
        }

        if (player.isShiftKeyDown() && (stack.is(ModItems.FESTIVAL_FIREWORK.get())
                || stack.is(ModItems.BIG_FIREWORK.get()) || stack.is(ModItems.TWO_STAGE_FIRECRACKER.get()))) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            if (level instanceof ServerLevel server) {
                Vec3 spawnPos = IronBasinItem.computeEntitySpawnPos(pos, face, false, false);
                spawnFireworkProp(server, player, stack, spawnPos);
            }
        }
    }

    private static boolean shouldUseVanillaBucket(Level level, Player player, BlockPos clicked) {
        Block block = level.getBlockState(clicked).getBlock();
        if (block instanceof AbstractCauldronBlock || block == Blocks.POWDER_SNOW) {
            return true;
        }

        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getViewVector(1.0F).scale(player.blockInteractionRange()));
        BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE,
                ClipContext.Fluid.SOURCE_ONLY, player));
        return hit.getType() == HitResult.Type.BLOCK
                && level.getBlockState(hit.getBlockPos()).getBlock() instanceof BucketPickup
                && (level.getFluidState(hit.getBlockPos()).isSource()
                        || level.getBlockState(hit.getBlockPos()).is(Blocks.POWDER_SNOW));
    }

    private static boolean canPlaceBasin(Player player, Level level, BlockPos pos) {
        return !player.isSpectator() && player.mayBuild() && level.mayInteract(player, pos);
    }

    private static boolean recoverPlacedBlock(PlayerInteractEvent.RightClickBlock event, Player player, Level level,
            BlockPos pos) {
        InteractionHand hand = event.getHand();
        if (!PropInteractionUtil.canRecover(player, hand) || !player.mayBuild() || !level.mayInteract(player, pos)) {
            return false;
        }

        BlockState state = level.getBlockState(pos);
        boolean firecrackerBlock = state.getBlock() instanceof FirecrackerBlock;
        if (!firecrackerBlock && !state.is(ModBlocks.FESTIVAL_FIREWORK.get()) && !state.is(ModBlocks.BIG_FIREWORK.get())
                && !state.is(ModBlocks.TWO_STAGE_FIRECRACKER.get())) {
            return false;
        }

        if (PropInteractionUtil.hasPendingOffhandIgnition(player, hand)
                && (state.is(ModBlocks.FESTIVAL_FIREWORK.get()) || state.is(ModBlocks.BIG_FIREWORK.get())
                        || state.is(ModBlocks.TWO_STAGE_FIRECRACKER.get())
                        || firecrackerBlock && !state.getValue(FirecrackerBlock.LIT))) {
            return false;
        }

        if (level instanceof ServerLevel server) {
            ItemStack recovered = new ItemStack(state.getBlock());
            if (server.getBlockEntity(pos) instanceof FirecrackerBlockEntity firecracker) {
                recovered.applyComponents(firecracker.collectComponents());
            }
            if (state.getOptionalValue(FirecrackerWaterproof.COATED).orElse(false)) {
                recovered.set(ModDataComponents.HONEYCOMB_WATERPROOF.get(), true);
            }
            if (!server.removeBlock(pos, false)) {
                return false;
            }
            player.setItemInHand(hand, recovered);
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        return true;
    }

    @SubscribeEvent
    public static void entityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        Entity target = event.getTarget();
        Level level = event.getLevel();
        if (!isBasinItem(stack) || !target.isAlive() || !canPlaceBasin(player, level, target.blockPosition())) {
            return;
        }

        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getViewVector(1.0F).scale(player.entityInteractionRange()));
        PrimedTnt tnt = target instanceof PrimedTnt primed && target.getType() == EntityType.TNT ? primed : null;
        Vec3 spawnPos;
        if (tnt != null) {
            if (!TntBasinContact.entersTop(tnt.getBoundingBox(), eye, end)) {
                return;
            }
            spawnPos = FlyingBasinEntity.tntTopPosition(tnt);
        } else {
            boolean supportsBasin = target instanceof PhysicsPropEntity prop
                    ? prop.participatesInObbContact() : target.canBeCollidedWith();
            if (!supportsBasin) {
                return;
            }

            OrientedBox support = EntityContactBoxes.at(target);
            Vec3 half = support.halfExtents();
            AABB localBounds = new AABB(-half.x, -half.y, -half.z, half.x, half.y, half.z);
            if (support.axisY().y <= 0.5 || !TntBasinContact.entersTop(localBounds,
                    relativeToSupport(eye, support), relativeToSupport(end, support))) {
                return;
            }
            spawnPos = BasinHeadLandingUtil.topCenter(support);
            if (support.axisY().y < 1.0) {
                spawnPos = new Vec3(spawnPos.x, support.bounds().maxY, spawnPos.z);
            }
        }

        if (!canPlaceBasin(player, level, BlockPos.containing(spawnPos))) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (level instanceof ServerLevel server && (tnt == null || !FlyingBasinEntity.hasTntBasin(server, tnt))) {
            spawnBasin(server, player, stack, spawnPos, tnt);
        }
    }

    private static Vec3 relativeToSupport(Vec3 point, OrientedBox support) {
        Vec3 offset = point.subtract(support.center());
        return new Vec3(offset.dot(support.axisX()), offset.dot(support.axisY()), offset.dot(support.axisZ()));
    }

    @SubscribeEvent
    public static void entityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        if (!player.isShiftKeyDown()) {
            return;
        }

        ItemStack stack = event.getItemStack();
        boolean supported = stack.getItem() instanceof FirecrackerItem
                || stack.is(ModItems.FESTIVAL_FIREWORK.get())
                || stack.is(ModItems.BIG_FIREWORK.get())
                || stack.is(ModItems.TWO_STAGE_FIRECRACKER.get());
        if (!supported) {
            return;
        }

        Level level = event.getLevel();
        Entity target = event.getTarget();
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (!(level instanceof ServerLevel server)) {
            return;
        }

        Vec3 topPos = new Vec3(target.getX(), target.getBoundingBox().maxY + 0.02, target.getZ());
        if (stack.getItem() instanceof FirecrackerItem) {
            ThrownFirecracker placed = new ThrownFirecracker(ModEntityTypes.THROWN_FIRECRACKER.get(), server);
            placed.setOwner(player);
            placed.setPos(topPos.x, topPos.y, topPos.z);
            placed.setItem(stack.copyWithCount(1));
            if (server.addFreshEntity(placed)) {
                boolean lit = stack.has(ModDataComponents.FUSE.get());
                if (lit || !player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                server.playSound(null, topPos.x, topPos.y, topPos.z, SoundEvents.BAMBOO_PLACE,
                        SoundSource.BLOCKS, 0.8F, 1.1F);
                placed.checkFuse(server);
            }
        } else {
            Vec3 fireworkPos = BasinHeadLandingUtil.topCenter(EntityContactBoxes.at(target)).add(0.0, 0.02, 0.0);
            spawnFireworkProp(server, player, stack, fireworkPos);
        }
    }

    private static boolean isBasinItem(ItemStack stack) {
        return stack.is(ModItems.IRON_BASIN.get()) || stack.is(Items.BUCKET);
    }

    private static void spawnBasin(ServerLevel server, Player player, ItemStack stack, Vec3 spawnPos, @Nullable PrimedTnt tnt) {
        FlyingBasinEntity basin = new FlyingBasinEntity(ModEntityTypes.FLYING_BASIN.get(), server);
        basin.setBucket(stack.is(Items.BUCKET));
        basin.setInverted(false);
        basin.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        OrientedBox body = EntityContactBoxes.at(basin);
        if (!canPlaceBasin(player, server, basin.blockPosition()) || !server.noCollision(basin, body.bounds())
                || !server.getEntitiesOfClass(PhysicsPropEntity.class, body.bounds().inflate(EntityContactBoxes.BROAD_PHASE_MARGIN),
                        prop -> prop.participatesInObbContact()
                                && body.minimumTranslationVector(EntityContactBoxes.at(prop)) != null).isEmpty()) {
            return;
        }

        if (!server.addFreshEntity(basin) || basin.isRemoved()) {
            return;
        }
        if (tnt != null && !basin.trySupportOnTnt(server, tnt)) {
            basin.discard();
            return;
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        server.playSound(null, spawnPos.x, spawnPos.y, spawnPos.z, SoundEvents.LANTERN_PLACE,
                SoundSource.BLOCKS, 0.9F, 0.85F);
    }

    private static void spawnFireworkProp(ServerLevel server, Player player, ItemStack stack, Vec3 spawnPos) {
        boolean spawned;
        if (stack.is(ModItems.FESTIVAL_FIREWORK.get())) {
            FestivalFireworkEntity firework = new FestivalFireworkEntity(ModEntityTypes.FESTIVAL_FIREWORK.get(), server);
            firework.setIgnited(false);
            firework.setFuseTicks(0);
            firework.setWaterproof(FirecrackerWaterproof.hasCoating(stack));
            firework.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
            spawned = server.addFreshEntity(firework);
        } else if (stack.is(ModItems.TWO_STAGE_FIRECRACKER.get())) {
            TwoStageFirecrackerEntity firecracker = new TwoStageFirecrackerEntity(
                    ModEntityTypes.TWO_STAGE_FIRECRACKER.get(), server);
            firecracker.setIgnited(false);
            firecracker.setFuseTicks(0);
            firecracker.setWaterproof(FirecrackerWaterproof.hasCoating(stack));
            firecracker.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
            spawned = server.addFreshEntity(firecracker);
        } else {
            RideableFireworkEntity firework = new RideableFireworkEntity(ModEntityTypes.RIDEABLE_FIREWORK.get(), server);
            firework.setWaterproof(FirecrackerWaterproof.hasCoating(stack));
            firework.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
            spawned = server.addFreshEntity(firework);
        }

        if (spawned) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            server.playSound(null, spawnPos.x, spawnPos.y, spawnPos.z, SoundEvents.BAMBOO_PLACE,
                    SoundSource.BLOCKS, 0.85F, 1.0F);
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
                    }
                }
            }
        }

        List<Entity> candidateEntities = server.getEntities(sourceEntity,
                new AABB(center, center).inflate(chainRadius),
                entity -> entity.isAlive() && entity.position().distanceToSqr(center) <= chainRadiusSqr
                        && isChainCandidateEntity(entity));

        if (candidateBlocks.isEmpty() && candidateEntities.isEmpty()) {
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
        return block instanceof FestivalFireworkBlock
                || block instanceof BigFireworkBlock
                || block instanceof TwoStageFirecrackerBlock;
    }

    private static boolean isChainCandidateEntity(Entity entity) {
        if (entity instanceof ThrownFirecracker thrown) {
            return !thrown.isLit();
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
        return false;
    }

    private static void detonateChainBlock(ServerLevel server, BlockPos pos, BlockState state, @Nullable UUID owner) {
        Block block = state.getBlock();
        if (block instanceof FirecrackerBlock firecracker) {
            if (server.removeBlock(pos, false)) {
                if (firecracker.isMatchCracker()) {
                    FirecrackerExplosion.burstLight(server, Vec3.atCenterOf(pos), null, owner);
                } else {
                    FirecrackerExplosion.burst(server, Vec3.atCenterOf(pos), null, owner);
                }
            }
            return;
        }
        if (block instanceof FestivalFireworkBlock) {
            FestivalFireworkEntity firework = new FestivalFireworkEntity(ModEntityTypes.FESTIVAL_FIREWORK.get(), server);
            firework.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            firework.setWaterproof(state.getValue(FirecrackerWaterproof.COATED));
            if (firework.replaceBlockAndClaimBasin(server, pos, state)) {
                firework.detonateNow(server, owner);
            }
            return;
        }
        if (block instanceof BigFireworkBlock) {
            RideableFireworkEntity firework = new RideableFireworkEntity(ModEntityTypes.RIDEABLE_FIREWORK.get(), server);
            firework.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            firework.setWaterproof(state.getValue(FirecrackerWaterproof.COATED));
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
        if (block instanceof FestivalFireworkBlock) {
            FestivalFireworkEntity firework = new FestivalFireworkEntity(ModEntityTypes.FESTIVAL_FIREWORK.get(), server);
            firework.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            firework.setWaterproof(state.getValue(FirecrackerWaterproof.COATED));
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
        } else if (entity instanceof FestivalFireworkEntity festival) {
            festival.detonateNow(server, owner);
        } else if (entity instanceof RideableFireworkEntity rideable) {
            rideable.detonateNow(server, owner);
        } else if (entity instanceof TwoStageFirecrackerEntity twoStage) {
            twoStage.detonateNow(server, owner);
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
