package io.github.ctnstudio.ringingoodfortune.common.gameplay.placement;

import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FestivalFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FireworkCarrierEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.RideableFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.SimpleFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.TwoStageFirecrackerEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerItem;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import io.github.ctnstudio.ringingoodfortune.util.collision.OrientedBox;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

public final class PropPlacement {
    private static final Vec3 WORLD_UP = new Vec3(0, 1, 0);
    private static final double SEPARATION = 0.0001;

    private PropPlacement() {}

    public static boolean place(Player player, InteractionHand hand, HitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) {
            return false;
        }
        ItemStack stack = player.getItemInHand(hand);
        Contact contact = findContact(player, stack, hit);
        PhysicsPropEntity prop = contact == null ? null : prepare(player, stack, contact);
        if (prop == null) {
            return false;
        }
        if (!(player.level() instanceof ServerLevel server)) {
            return true;
        }
        boolean glued = player.getOffhandItem().is(Items.SLIME_BALL) && !contact.water;
        if (glued) {
            boolean attached = contact.support == null
                    ? prop.attachToBlock(contact.block, contact.point, contact.blockFace())
                    : prop.attachToEntity(contact.support, contact.point);
            if (!attached) {
                return false;
            }
        } else if (prop instanceof FlyingBasinEntity basin && contact.support instanceof PrimedTnt tnt
                && contact.normal.y > 0.99 && !basin.trySupportOnTnt(server, tnt)) {
            return false;
        }
        if (!server.addFreshEntity(prop) || prop.isRemoved()) {
            return false;
        }
        if (!player.getAbilities().instabuild || stack.has(ModDataComponents.FUSE.get())) {
            stack.shrink(1);
        }
        if (glued && !player.getAbilities().instabuild) {
            player.getOffhandItem().shrink(1);
        }
        server.playSound(null, contact.point.x, contact.point.y, contact.point.z,
                prop instanceof FlyingBasinEntity ? SoundEvents.LANTERN_PLACE : SoundEvents.BAMBOO_PLACE,
                SoundSource.BLOCKS, 0.85F, 1.0F);
        if (prop instanceof ThrownFirecracker cracker) {
            cracker.checkFuse(server);
        }
        return true;
    }

    public static @Nullable PhysicsPropEntity preview(Player player, ItemStack stack, HitResult hit) {
        if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK && !isBasin(stack)
                && !player.isShiftKeyDown() && !player.getOffhandItem().is(Items.SLIME_BALL)
                && player.level().getBlockState(block.getBlockPos()).getMenuProvider(player.level(), block.getBlockPos()) != null) {
            return null;
        }
        Contact contact = findContact(player, stack, hit);
        return contact == null ? null : prepare(player, stack, contact);
    }

    private static @Nullable Contact findContact(Player player, ItemStack stack, HitResult hit) {
        if (!isPlaceable(stack) || player.isSpectator() || !player.mayBuild() || player.isUsingItem()) {
            return null;
        }
        Level level = player.level();
        boolean slime = player.getOffhandItem().is(Items.SLIME_BALL);
        if (stack.is(ModItems.FIRECRACKER_STRING.get()) && !slime) {
            return null;
        }
        if (stack.getItem() instanceof FirecrackerItem && !player.isShiftKeyDown() && !slime
                && (stack.has(ModDataComponents.FUSE.get()) || FuseIgnitionUtil.isIgniter(player.getOffhandItem()))) {
            return null;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 view = player.getViewVector(1.0F);
        if (stack.is(Items.BUCKET) || FirecrackerWaterproof.isFloating(stack)) {
            BlockHitResult fluidHit = level.clip(new ClipContext(eye, eye.add(view.scale(player.blockInteractionRange())),
                    ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY, player));
            if (fluidHit.getType() == HitResult.Type.BLOCK && (hit.getType() == HitResult.Type.MISS
                    || eye.distanceToSqr(fluidHit.getLocation()) <= eye.distanceToSqr(hit.getLocation()) + SEPARATION)) {
                BlockPos pos = fluidHit.getBlockPos();
                var state = level.getBlockState(pos);
                var fluid = level.getFluidState(pos);
                if (stack.is(Items.BUCKET) && state.getBlock() instanceof BucketPickup
                        && (fluid.isSource() || state.is(Blocks.POWDER_SNOW))) {
                    return null;
                }
                if (FirecrackerWaterproof.isFloating(stack) && fluid.isSource() && fluid.is(FluidTags.WATER)
                        && state.getCollisionShape(level, pos).isEmpty()) {
                    Vec3 point = fluidHit.getLocation();
                    return new Contact(pos, new Vec3(point.x, pos.getY() + fluid.getHeight(level, pos), point.z),
                            WORLD_UP, null, true);
                }
            }
        }
        if (hit.getType() == HitResult.Type.BLOCK && hit instanceof BlockHitResult block) {
            BlockPos pos = block.getBlockPos();
            var state = level.getBlockState(pos);
            if (state.getCollisionShape(level, pos).isEmpty() || stack.is(Items.BUCKET)
                    && (state.getBlock() instanceof AbstractCauldronBlock || state.is(Blocks.POWDER_SNOW))) {
                return null;
            }
            if (!player.mayUseItemAt(pos, block.getDirection(), stack) || slime
                    && !PhysicsPropEntity.hasGlueSurface(level, pos, block.getLocation(), block.getDirection())) {
                return null;
            }
            return new Contact(pos, block.getLocation(), Vec3.atLowerCornerOf(block.getDirection().getNormal()), null, false);
        }
        if (!(hit instanceof EntityHitResult entityHit)) {
            return null;
        }
        Entity support = entityHit.getEntity();
        if (!support.isAlive() || !(support instanceof PrimedTnt || (support instanceof PhysicsPropEntity other
                ? other.participatesInObbContact() : support.canBeCollidedWith()))) {
            return null;
        }
        Vec3 end = eye.add(view.scale(player.entityInteractionRange()));
        BlockHitResult obstacle = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player));
        var surface = EntityContactBoxes.clip(support, eye, obstacle.getType() == HitResult.Type.MISS ? end : obstacle.getLocation());
        return surface.map(face -> new Contact(BlockPos.containing(face.position()), face.position(), face.normal(),
                support, false)).orElse(null);
    }

    private static @Nullable PhysicsPropEntity prepare(Player player, ItemStack stack, Contact contact) {
        Level level = player.level();
        if (!level.hasChunkAt(contact.block) || !level.mayInteract(player, contact.block)) {
            return null;
        }
        boolean hanging = stack.is(ModItems.FIRECRACKER_STRING.get());
        if (hanging && (contact.normal.y > 0.5 || contact.support != null)) {
            return null;
        }
        if (contact.support instanceof PrimedTnt tnt && isBasin(stack) && contact.normal.y > 0.99
                && !player.getOffhandItem().is(Items.SLIME_BALL) && level instanceof ServerLevel server
                && FlyingBasinEntity.hasTntBasin(server, tnt)) {
            return null;
        }
        PhysicsPropEntity prop = create(player, stack);
        prop.setPhysicsRotation(orientation(contact.normal, player, hanging));
        OrientedBox body = EntityContactBoxes.at(prop);
        Vec3 anchor = body.deepestContactPoint(contact.normal);
        if (hanging && Math.abs(contact.normal.y) < 0.5) {
            anchor = anchor.add(0, body.bounds().maxY - anchor.y, 0);
        }
        Vec3 position = prop.position().add(contact.point.subtract(anchor)).add(contact.normal.scale(SEPARATION));
        prop.setPos(position.x, position.y, position.z);
        prop.setOldPosAndRot();
        body = EntityContactBoxes.at(prop);
        AABB bounds = body.bounds();
        if (!level.getWorldBorder().isWithinBounds(bounds) || bounds.minY < level.getMinBuildHeight()
                || bounds.maxY > level.getMaxBuildHeight()) {
            return null;
        }
        for (VoxelShape collision : level.getBlockCollisions(prop, bounds)) {
            for (AABB box : collision.toAabbs()) {
                if (body.intersects(OrientedBox.fromAabb(box))) {
                    return null;
                }
            }
        }
        for (Entity other : level.getEntities(prop, bounds.inflate(EntityContactBoxes.BROAD_PHASE_MARGIN),
                entity -> !entity.isSpectator() && (entity instanceof PhysicsPropEntity otherProp
                        ? otherProp.participatesInObbContact() : entity.canBeCollidedWith()))) {
            if (body.minimumTranslationVector(EntityContactBoxes.at(other)) != null) {
                return null;
            }
        }
        return prop;
    }

    private static Quaternionf orientation(Vec3 normal, Player player, boolean hanging) {
        boolean wall = Math.abs(normal.y) < 0.5;
        Vec3 heading = Vec3.directionFromRotation(0.0F, player.getYRot());
        Vec3 up = normal;
        Vec3 front = wall ? WORLD_UP : heading;
        if (hanging || player.isShiftKeyDown() && wall) {
            up = WORLD_UP;
            front = wall ? normal : heading;
        } else if (player.isShiftKeyDown()) {
            up = normal.scale(-1.0);
        }
        front = front.subtract(up.scale(front.dot(up))).normalize();
        return new Quaternionf().lookAlong(front.scale(-1.0).toVector3f(), up.toVector3f()).conjugate();
    }

    private static boolean isBasin(ItemStack stack) {
        return stack.is(ModItems.IRON_BASIN.get()) || stack.is(Items.BUCKET);
    }

    public static boolean isPlaceable(ItemStack stack) {
        return isBasin(stack) || stack.getItem() instanceof FirecrackerItem || stack.is(ModItems.FIRECRACKER_STRING.get())
                || stack.is(ModItems.EXPLOSIVE_BAMBOO.get()) || stack.is(ModItems.FESTIVAL_FIREWORK.get())
                || stack.is(ModItems.TWO_STAGE_FIRECRACKER.get()) || stack.is(ModItems.BIG_FIREWORK.get());
    }

    private static PhysicsPropEntity create(Player player, ItemStack stack) {
        Level level = player.level();
        if (isBasin(stack)) {
            FlyingBasinEntity basin = new FlyingBasinEntity(ModEntityTypes.FLYING_BASIN.get(), level);
            basin.setBucket(stack.is(Items.BUCKET));
            return basin;
        }
        if (stack.getItem() instanceof FirecrackerItem) {
            ThrownFirecracker cracker = new ThrownFirecracker(ModEntityTypes.THROWN_FIRECRACKER.get(), level);
            cracker.setOwner(player);
            cracker.setItem(stack.copyWithCount(1));
            return cracker;
        }
        if (stack.is(ModItems.FIRECRACKER_STRING.get()) || stack.is(ModItems.EXPLOSIVE_BAMBOO.get())) {
            return SimpleFireworkEntity.create(level, stack);
        }
        FireworkCarrierEntity carrier;
        if (stack.is(ModItems.FESTIVAL_FIREWORK.get())) {
            FestivalFireworkEntity firework = new FestivalFireworkEntity(ModEntityTypes.FESTIVAL_FIREWORK.get(), level);
            firework.setIgnited(false);
            firework.setFuseTicks(0);
            carrier = firework;
        } else if (stack.is(ModItems.TWO_STAGE_FIRECRACKER.get())) {
            TwoStageFirecrackerEntity cracker = new TwoStageFirecrackerEntity(ModEntityTypes.TWO_STAGE_FIRECRACKER.get(), level);
            cracker.setIgnited(false);
            cracker.setFuseTicks(0);
            carrier = cracker;
        } else {
            carrier = new RideableFireworkEntity(ModEntityTypes.RIDEABLE_FIREWORK.get(), level);
        }
        carrier.setWaterproof(FirecrackerWaterproof.hasCoating(stack));
        return carrier;
    }

    private static final class Contact {
        final BlockPos block;
        final Vec3 point;
        final Vec3 normal;
        final @Nullable Entity support;
        final boolean water;

        Contact(BlockPos block, Vec3 point, Vec3 normal, @Nullable Entity support, boolean water) {
            this.block = block;
            this.point = point;
            this.normal = normal;
            this.support = support;
            this.water = water;
        }

        Direction blockFace() {
            return Direction.getNearest(normal.x, normal.y, normal.z);
        }
    }
}
