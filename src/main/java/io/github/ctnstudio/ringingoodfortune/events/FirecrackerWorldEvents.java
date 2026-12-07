package io.github.ctnstudio.ringingoodfortune.events;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.IronBasinBlock;
import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownSnapCracker;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.IronBasinItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.SnapCrackerItem;
import io.github.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerScheduler;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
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
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
public class FirecrackerWorldEvents {
    private static final float MIN_BOW_POWER = 0.15F;
    private static final float BOW_LAUNCH_MULTIPLIER = 2.6F;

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
        if (isFirecracker && !ammo.has(ModDataComponents.FUSE.get())
                && EnchantmentHelper.getItemEnchantmentLevel(flame, event.getBow()) > 0) {
            ammo.set(ModDataComponents.FUSE.get(), FuseState.ignite(server, player.getUUID()));
        }

        ThrowableItemProjectile projectile = isFirecracker
                ? new ThrownFirecracker(ModEntityTypes.THROWN_FIRECRACKER.get(), server)
                : new ThrownSnapCracker(ModEntityTypes.THROWN_SNAP_CRACKER.get(), server);
        projectile.setOwner(player);
        projectile.setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
        projectile.setItem(ammo);
        projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F,
                power * BOW_LAUNCH_MULTIPLIER, 0.5F);

        if (server.addFreshEntity(projectile)) {
            if (projectile instanceof ThrownFirecracker thrown) {
                thrown.checkFuse(server);
            }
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

    @SubscribeEvent
    public static void rightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(Items.BUCKET)) {
            return;
        }

        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        Block block = level.getBlockState(pos).getBlock();
        boolean isFirecracker = block instanceof FirecrackerBlock;
        boolean isTnt = block instanceof TntBlock;
        boolean forceEntity = event.getEntity().isShiftKeyDown();
        if (!isFirecracker && !isTnt && !forceEntity) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (!(level instanceof ServerLevel server)) {
            return;
        }

        Direction face = event.getFace() != null ? event.getFace() : Direction.UP;
        Vec3 spawnPos = IronBasinItem.computeEntitySpawnPos(pos, face, isFirecracker, isTnt);
        FlyingBasinEntity basin = new FlyingBasinEntity(ModEntityTypes.FLYING_BASIN.get(), server);
        basin.setBucket(true);
        basin.setInverted(true);
        basin.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        if (server.addFreshEntity(basin)) {
            if (!event.getEntity().getAbilities().instabuild) {
                stack.shrink(1);
            }
            server.playSound(null, pos, SoundEvents.LANTERN_PLACE, SoundSource.BLOCKS, 0.9F, 0.85F);
        }
    }

    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel server)) {
            return;
        }

        Explosion explosion = event.getExplosion();
        Vec3 center = explosion.center();
        float power = Math.max(1.2F, explosion.radius());
        double range = Math.max(3.5, explosion.radius() * 1.4);
        double rangeSqr = range * range;
        ServerPlayer launcher = explosion.getIndirectSourceEntity() instanceof ServerPlayer player ? player : null;

        int minX = Mth.floor(center.x - range);
        int maxX = Mth.floor(center.x + range);
        int minY = Mth.floor(center.y - range);
        int maxY = Mth.floor(center.y + range);
        int minZ = Mth.floor(center.z - range);
        int maxZ = Mth.floor(center.z + range);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    cursor.set(x, y, z);
                    double dx = x + 0.5 - center.x;
                    double dy = y + 0.5 - center.y;
                    double dz = z + 0.5 - center.z;
                    if (dx * dx + dy * dy + dz * dz > rangeSqr) {
                        continue;
                    }
                    if (server.getBlockState(cursor).getBlock() instanceof IronBasinBlock) {
                        BlockPos blockPos = cursor.immutable();
                        server.removeBlock(blockPos, false);
                        event.getAffectedBlocks().remove(blockPos);
                        FlyingBasinEntity spawned = new FlyingBasinEntity(ModEntityTypes.FLYING_BASIN.get(), server);
                        spawned.setBucket(false);
                        spawned.setInverted(true);
                        spawned.setPos(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5);
                        server.addFreshEntity(spawned);
                    }
                }
            }
        }

        List<FlyingBasinEntity> basins = server.getEntitiesOfClass(FlyingBasinEntity.class,
                new AABB(center, center).inflate(range),
                basin -> basin.isAlive() && basin.position().distanceToSqr(center) <= rangeSqr);

        for (FlyingBasinEntity basin : basins) {
            AABB basinBox = basin.getBoundingBox();
            if (center.y <= basinBox.maxY + 0.1) {
                AABB riderZone = basinBox.inflate(0.25, 0.0, 0.25).expandTowards(0.0, 0.8, 0.0);
                double minRiderY = basinBox.minY + 0.05;
                event.getAffectedEntities().removeIf(entity -> entity != basin
                        && entity.getY() >= minRiderY
                        && entity.getBoundingBox().intersects(riderZone));
            }
        }

        for (FlyingBasinEntity basin : basins) {
            basin.launchFromBlast(center, launcher, power);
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
        if (event.getEntity() instanceof ItemEntity item && item.level() instanceof ServerLevel level) {
            FirecrackerScheduler.itemTicked(level, item);
        }
    }

    @SubscribeEvent
    public static void levelUnloaded(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            FirecrackerScheduler.levelUnloaded(level);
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
