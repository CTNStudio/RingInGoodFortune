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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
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
    private static final double SEARCH_STEP = 0.125;
    private static final int SEARCH_STEPS = 6;
    private static final List<Vec3> FACE_OFFSETS = faceOffsets();

    private PropPlacement() {}

    public static InteractionResult place(Player player, InteractionHand hand, HitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        Contact original = findContact(player, stack, hit, 1.0F);
        if (original == null) {
            return InteractionResult.PASS;
        }
        PhysicsPropEntity prop = create(player, stack);
        Contact contact = resolve(player, stack, prop, original, 1.0F);
        if (contact == null) {
            return InteractionResult.FAIL;
        }
        if (!(player.level() instanceof ServerLevel server)) {
            return InteractionResult.SUCCESS;
        }
        boolean slime = player.getOffhandItem().is(Items.SLIME_BALL) && !contact.water;
        if (slime || naturalHang(stack, contact)) {
            boolean attached = contact.support == null
                    ? prop.attachToBlock(contact.block, contact.point, contact.blockFace())
                    : prop.attachToEntity(contact.support, contact.point);
            if (!attached) {
                return InteractionResult.FAIL;
            }
        } else if (prop instanceof FlyingBasinEntity basin && contact.support instanceof PrimedTnt tnt
                && contact.normal.y > 0.99 && !basin.trySupportOnTnt(server, tnt)) {
            return InteractionResult.FAIL;
        }
        if (!server.addFreshEntity(prop) || prop.isRemoved()) {
            return InteractionResult.FAIL;
        }
        if (!player.getAbilities().instabuild || stack.has(ModDataComponents.FUSE.get())) {
            stack.shrink(1);
        }
        if (slime && !player.getAbilities().instabuild) {
            player.getOffhandItem().shrink(1);
        }
        server.playSound(null, contact.point.x, contact.point.y, contact.point.z,
                prop instanceof FlyingBasinEntity ? SoundEvents.LANTERN_PLACE : SoundEvents.BAMBOO_PLACE,
                SoundSource.BLOCKS, 0.85F, 1.0F);
        if (prop instanceof ThrownFirecracker cracker) {
            cracker.checkFuse(server);
        }
        return InteractionResult.CONSUME;
    }

    public static PhysicsPropEntity createPreview(Player player, ItemStack stack) {
        return create(player, stack);
    }

    public static @Nullable Boolean updatePreview(Player player, ItemStack stack, HitResult hit, PhysicsPropEntity prop,
                                                   float partialTick) {
        if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK && !isBasin(stack)
                && !player.isShiftKeyDown() && !player.getOffhandItem().is(Items.SLIME_BALL)
                && usesBlockFirst(player.level(), block.getBlockPos())) {
            return null;
        }
        Contact contact = findContact(player, stack, hit, partialTick);
        if (contact == null) {
            return null;
        }
        return resolve(player, stack, prop, contact, partialTick) != null;
    }

    private static boolean usesBlockFirst(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getMenuProvider(level, pos) != null || state.is(BlockTags.BUTTONS) || state.is(Blocks.LEVER)
                || state.is(BlockTags.FENCE_GATES) || state.getBlock() instanceof DoorBlock door && door.type().canOpenByHand()
                || state.is(BlockTags.TRAPDOORS) && !state.is(Blocks.IRON_TRAPDOOR);
    }

    private static @Nullable Contact findContact(Player player, ItemStack stack, HitResult hit, float partialTick) {
        if (!isPlaceable(stack) || player.isSpectator() || !player.mayBuild() || player.isUsingItem()) {
            return null;
        }
        Level level = player.level();
        boolean slime = player.getOffhandItem().is(Items.SLIME_BALL);
        if (stack.getItem() instanceof FirecrackerItem && !player.isShiftKeyDown() && !slime
                && (stack.has(ModDataComponents.FUSE.get()) || FuseIgnitionUtil.isIgniter(player.getOffhandItem()))) {
            return null;
        }
        Vec3 eye = player.getEyePosition(partialTick);
        Vec3 view = player.getViewVector(partialTick);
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
            if (stack.is(Items.BUCKET) && (state.getBlock() instanceof AbstractCauldronBlock || state.is(Blocks.POWDER_SNOW))) {
                return null;
            }
            return new Contact(pos, block.getLocation(), Vec3.atLowerCornerOf(block.getDirection().getNormal()), null, false);
        }
        if (!(hit instanceof EntityHitResult entityHit)) {
            return null;
        }
        Entity support = entityHit.getEntity();
        if (!isSupportEntity(support)) {
            return null;
        }
        Vec3 end = eye.add(view.scale(player.entityInteractionRange()));
        BlockHitResult obstacle = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player));
        var surface = EntityContactBoxes.clip(EntityContactBoxes.at(support, partialTick), eye,
                obstacle.getType() == HitResult.Type.MISS ? end : obstacle.getLocation());
        return surface.map(face -> new Contact(BlockPos.containing(face.position()), face.position(), face.normal(),
                support, false)).orElse(null);
    }

    private static boolean naturalHang(ItemStack stack, Contact contact) {
        return stack.is(ModItems.FIRECRACKER_STRING.get()) && contact.support == null && !contact.water && contact.normal.y < 0.5;
    }

    private static @Nullable Contact resolve(Player player, ItemStack stack, PhysicsPropEntity prop, Contact contact,
                                             float partialTick) {
        Level level = player.level();
        Vec3 eye = player.getEyePosition(partialTick);
        OrientedBox originalBody = positionProp(prop, contact, player, stack, eye);
        if (!level.hasChunkAt(contact.block) || !level.mayInteract(player, contact.block)
                || contact.support == null && !player.mayUseItemAt(contact.block, contact.blockFace(), stack)) {
            return null;
        }
        if (contact.support instanceof PrimedTnt tnt && isBasin(stack) && contact.normal.y > 0.99
                && !player.getOffhandItem().is(Items.SLIME_BALL) && FlyingBasinEntity.hasTntBasin(level, tnt)) {
            return null;
        }
        boolean requiresGlue = (player.getOffhandItem().is(Items.SLIME_BALL) && !contact.water)
                || naturalHang(stack, contact);
        OrientedBox support = contact.support == null ? null : EntityContactBoxes.at(contact.support, partialTick);
        if (onSurface(level, contact, support, requiresGlue)
                && fits(level, originalBody, obstacles(level, prop, contact.support, originalBody.bounds(), partialTick))) {
            return contact;
        }
        double searchRadius = SEARCH_STEPS * SEARCH_STEP + 2 * originalBody.halfExtents().length() + SEPARATION;
        AABB region = new AABB(contact.point, contact.point).inflate(searchRadius);
        List<Obstacle> obstacles = obstacles(level, prop, contact.support, region, partialTick);
        Vec3 tangent = Math.abs(contact.normal.y) < 0.9 ? WORLD_UP.cross(contact.normal).normalize()
                : new Vec3(0, 0, 1).cross(contact.normal).normalize();
        Vec3 bitangent = contact.normal.cross(tangent);
        double reach = contact.support == null ? player.blockInteractionRange() : player.entityInteractionRange();
        for (Vec3 offset : candidateOffsets(originalBody, obstacles, contact.normal, tangent, bitangent)) {
            Vec3 point = contact.point.add(tangent.scale(offset.x)).add(bitangent.scale(offset.y));
            Contact candidate = contact.at(point);
            if (point.distanceToSqr(eye) > reach * reach || !onSurface(level, candidate, support, requiresGlue)
                    || !candidate.block.equals(contact.block) && !level.mayInteract(player, candidate.block)) {
                continue;
            }
            if (fits(level, positionProp(prop, candidate, player, stack, eye), obstacles)) {
                return candidate;
            }
        }
        positionProp(prop, contact, player, stack, eye);
        return null;
    }

    private static List<Vec3> faceOffsets() {
        List<Vec3> offsets = new ArrayList<>();
        for (int horizontal = -SEARCH_STEPS; horizontal <= SEARCH_STEPS; horizontal++) {
            for (int vertical = -SEARCH_STEPS; vertical <= SEARCH_STEPS; vertical++) {
                int squared = horizontal * horizontal + vertical * vertical;
                if (squared > 0 && squared <= SEARCH_STEPS * SEARCH_STEPS) {
                    offsets.add(new Vec3(horizontal * SEARCH_STEP, vertical * SEARCH_STEP, 0));
                }
            }
        }
        offsets.sort(Comparator.comparingDouble(Vec3::lengthSqr));
        return List.copyOf(offsets);
    }

    private static List<Vec3> candidateOffsets(OrientedBox body, List<Obstacle> obstacles, Vec3 normal, Vec3 tangent, Vec3 bitangent) {
        Set<Double> horizontal = new LinkedHashSet<>();
        Set<Double> vertical = new LinkedHashSet<>();
        horizontal.add(0.0);
        vertical.add(0.0);
        double normalRadius = body.projectedRadius(normal);
        double tangentRadius = body.projectedRadius(tangent);
        double bitangentRadius = body.projectedRadius(bitangent);
        for (Obstacle entry : obstacles) {
            OrientedBox obstacle = entry.shape;
            Vec3 delta = obstacle.center().subtract(body.center());
            if (Math.abs(delta.dot(normal)) >= normalRadius + obstacle.projectedRadius(normal)) {
                continue;
            }
            addEdges(horizontal, delta.dot(tangent), tangentRadius + obstacle.projectedRadius(tangent));
            addEdges(vertical, delta.dot(bitangent), bitangentRadius + obstacle.projectedRadius(bitangent));
        }
        if (horizontal.size() == 1 && vertical.size() == 1) {
            return FACE_OFFSETS;
        }
        List<Vec3> offsets = new ArrayList<>(FACE_OFFSETS);
        double radius = SEARCH_STEPS * SEARCH_STEP;
        for (double across : horizontal) {
            for (double along : vertical) {
                double distance = across * across + along * along;
                if (distance > 0.0 && distance <= radius * radius) {
                    offsets.add(new Vec3(across, along, 0));
                }
            }
        }
        offsets.sort(Comparator.comparingDouble(Vec3::lengthSqr));
        return offsets;
    }

    private static void addEdges(Set<Double> offsets, double center, double radius) {
        double lower = center - radius - SEPARATION;
        double upper = center + radius + SEPARATION;
        if (Math.abs(lower) <= SEARCH_STEPS * SEARCH_STEP) {
            offsets.add(lower);
        }
        if (Math.abs(upper) <= SEARCH_STEPS * SEARCH_STEP) {
            offsets.add(upper);
        }
    }

    private static boolean isSupportEntity(Entity support) {
        if (!support.isAlive() || support.isSpectator()) {
            return false;
        }
        if (support instanceof PhysicsPropEntity other) {
            return other.participatesInObbContact();
        }
        return support instanceof PrimedTnt || support.canBeCollidedWith() || support.isPickable();
    }

    private static boolean onSurface(Level level, Contact contact, @Nullable OrientedBox support, boolean requiresGlue) {
        if (contact.water) {
            return contact.point.x >= contact.block.getX() && contact.point.x < contact.block.getX() + 1
                    && contact.point.z >= contact.block.getZ() && contact.point.z < contact.block.getZ() + 1;
        }
        if (support == null) {
            if (PhysicsPropEntity.hasGlueSurface(level, contact.block, contact.point, contact.blockFace())) {
                return true;
            }
            // 草、花等无碰撞方块允许普通悬空放置（放下后自由下落），但不允许粘附
            return !requiresGlue && level.hasChunkAt(contact.block)
                    && level.getBlockState(contact.block).getCollisionShape(level, contact.block).isEmpty();
        }
        Vec3 probe = contact.normal.scale(0.002);
        return EntityContactBoxes.clip(support, contact.point.add(probe), contact.point.subtract(probe))
                .filter(hit -> hit.normal().dot(contact.normal) > 0.999 && hit.position().distanceToSqr(contact.point) < 1.0E-8)
                .isPresent();
    }

    private static OrientedBox positionProp(PhysicsPropEntity prop, Contact contact, Player player, ItemStack stack, Vec3 eye) {
        boolean hanging = naturalHang(stack, contact);
        prop.setPhysicsRotation(orientation(contact, player, stack, eye, hanging));
        OrientedBox body = EntityContactBoxes.at(prop, Vec3.ZERO, 1.0F);
        Vec3 normal = contact.normal;
        Vec3 anchor = body.deepestContactPoint(normal);
        anchor = anchor.add(normal.scale(body.center().subtract(anchor).dot(normal) - body.projectedRadius(normal)));
        if (hanging && !player.isShiftKeyDown() && Math.abs(normal.y) < 0.5) {
            anchor = anchor.add(0, body.bounds().maxY - anchor.y, 0);
        }
        Vec3 position = contact.point.subtract(anchor).add(normal.scale(SEPARATION));
        prop.setPos(position.x, position.y, position.z);
        prop.setOldPosAndRot();
        return body.move(position);
    }

    private static List<Obstacle> obstacles(Level level, PhysicsPropEntity prop, @Nullable Entity support,
                                               AABB region, float partialTick) {
        List<Obstacle> obstacles = new ArrayList<>();
        for (VoxelShape collision : level.getBlockCollisions(prop, region)) {
            for (AABB box : collision.toAabbs()) {
                obstacles.add(new Obstacle(OrientedBox.fromAabb(box), box));
            }
        }
        for (Entity other : level.getEntities(prop, region.inflate(EntityContactBoxes.BROAD_PHASE_MARGIN),
                entity -> entity != support && !entity.isSpectator() && (entity instanceof PhysicsPropEntity otherProp
                        ? otherProp.participatesInObbContact() : entity.canBeCollidedWith()))) {
            OrientedBox shape = EntityContactBoxes.at(other, partialTick);
            obstacles.add(new Obstacle(shape, shape.bounds()));
        }
        return obstacles;
    }

    private static boolean fits(Level level, OrientedBox body, List<Obstacle> obstacles) {
        AABB bounds = body.bounds();
        if (!level.getWorldBorder().isWithinBounds(bounds) || bounds.minY < level.getMinBuildHeight()
                || bounds.maxY > level.getMaxBuildHeight()) {
            return false;
        }
        for (Obstacle obstacle : obstacles) {
            if (bounds.intersects(obstacle.bounds) && body.minimumTranslationVector(obstacle.shape) != null) {
                return false;
            }
        }
        return true;
    }

    private static Quaternionf orientation(Contact contact, Player player, ItemStack stack, Vec3 eye, boolean hanging) {
        Vec3 normal = contact.normal;
        boolean wall = Math.abs(normal.y) < 0.5;
        Vec3 heading = Vec3.directionFromRotation(0.0F, player.getYRot());
        Vec3 up = normal;
        Vec3 front = wall ? WORLD_UP : heading;
        if (player.isShiftKeyDown() && !isBasin(stack)) {
            Vec3 toPlayer = eye.subtract(contact.point);
            up = toPlayer.lengthSqr() < 1.0E-10 ? normal : toPlayer.normalize();
            front = Math.abs(up.y) < 0.99 ? WORLD_UP : heading;
        } else if (hanging || player.isShiftKeyDown() && wall) {
            up = WORLD_UP;
            front = wall ? normal : heading;
        } else if (player.isShiftKeyDown()) {
            up = normal.scale(-1.0);
        }
        front = front.subtract(up.scale(front.dot(up))).normalize();
        Quaternionf rotation = new Quaternionf().lookAlong(front.scale(-1.0).toVector3f(), up.toVector3f()).conjugate();
        if (player.isShiftKeyDown() && FirecrackerItem.isMatchCracker(stack)) {
            rotation.rotateX((float) (Math.PI * 0.5));
        }
        return rotation;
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
        carrier.setFireworks(stack.get(DataComponents.FIREWORKS));
        return carrier;
    }

    private static final class Obstacle {
        final OrientedBox shape;
        final AABB bounds;

        Obstacle(OrientedBox shape, AABB bounds) {
            this.shape = shape;
            this.bounds = bounds;
        }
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

        Contact at(Vec3 position) {
            return new Contact(support == null ? block : BlockPos.containing(position), position, normal, support, water);
        }
    }
}
