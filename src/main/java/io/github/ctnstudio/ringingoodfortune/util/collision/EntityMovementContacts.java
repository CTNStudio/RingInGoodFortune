package io.github.ctnstudio.ringingoodfortune.util.collision;

import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.events.BasinHeadLandingEvents;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class EntityMovementContacts {
    private static final double EPSILON = 1.0E-7;
    private static final double PACKET_INSET = 1.0E-5F;

    private EntityMovementContacts() {
    }

    public static List<VoxelShape> ordinaryShapes(Level level, Entity mover, AABB box) {
        if (mover instanceof PhysicsPropEntity || box.getSize() < EPSILON) {
            return List.of();
        }
        return level.getEntities(mover, box.inflate(EPSILON), target -> !(target instanceof PhysicsPropEntity)
                        && EntitySelector.NO_SPECTATORS.test(target) && mover.canCollideWith(target))
                .stream().map(target -> Shapes.create(target.getBoundingBox())).toList();
    }

    public static boolean enabled(Entity mover) {
        return mover instanceof PhysicsPropEntity || BasinHeadLandingEvents.hasProps(mover.level());
    }

    public static List<OrientedBox> find(Entity mover, Vec3 motion, AABB box) {
        OrientedBox moving = at(mover, box);
        AABB swept = moving.bounds().expandTowards(motion).expandTowards(0.0, mover.maxUpStep(), 0.0).inflate(EPSILON);
        List<OrientedBox> contacts = new ArrayList<>();
        if (mover instanceof PhysicsPropEntity) {
            for (Entity target : mover.level().getEntities(mover, swept,
                    target -> !(target instanceof PhysicsPropEntity) && canCollide(mover, target))) {
                contacts.add(OrientedBox.fromAabb(target.getBoundingBox()));
            }
        }
        for (PhysicsPropEntity target : BasinHeadLandingEvents.nearby(mover.level(), swept)) {
            if (canCollide(mover, target)) {
                contacts.add(EntityContactBoxes.at(target));
            }
        }
        return contacts;
    }

    public static boolean hasNewPropCollision(Entity mover, AABB newBox, AABB oldBox) {
        AABB inset = newBox.deflate(PACKET_INSET);
        OrientedBox current = OrientedBox.fromAabb(inset);
        OrientedBox previous = OrientedBox.fromAabb(oldBox.deflate(PACKET_INSET));
        for (PhysicsPropEntity target : BasinHeadLandingEvents.nearby(mover.level(), inset)) {
            if (canCollide(mover, target)) {
                OrientedBox contact = EntityContactBoxes.at(target);
                if (current.intersects(contact) && !previous.intersects(contact)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static float[] stepHeights(Entity mover, AABB box, float maxStep, float deltaY,
                                      float[] vanilla, List<OrientedBox> contacts) {
        OrientedBox moving = at(mover, box);
        double bottom = moving.bounds().minY;
        float[] merged = Arrays.copyOf(vanilla, vanilla.length + contacts.size());
        int count = vanilla.length;
        for (OrientedBox contact : contacts) {
            double topY = actualContactTopY(moving, contact);
            double rise = topY - bottom;
            if (rise >= 0.0 && rise <= maxStep && rise > deltaY) {
                float rounded = (float) rise;
                merged[count++] = rounded < rise ? Math.nextUp(rounded) : rounded;
            }
        }
        Arrays.sort(merged, 0, count);
        int unique = 0;
        for (int index = 0; index < count; index++) {
            if (unique == 0 || merged[index] != merged[unique - 1]) {
                merged[unique++] = merged[index];
            }
        }
        return Arrays.copyOf(merged, unique);
    }

    private static double actualContactTopY(OrientedBox moving, OrientedBox contact) {
        AABB movingBounds = moving.bounds();
        AABB contactBounds = contact.bounds();
        double clampedX = Math.max(contactBounds.minX, Math.min(moving.center().x, contactBounds.maxX));
        double clampedZ = Math.max(contactBounds.minZ, Math.min(moving.center().z, contactBounds.maxZ));
        double probeBottom = contactBounds.maxY + 0.05;
        double probeOffsetY = probeBottom - movingBounds.minY;
        OrientedBox probe = translate(moving, new Vec3(
                clampedX - moving.center().x, probeOffsetY, clampedZ - moving.center().z));
        double span = (contactBounds.maxY - contactBounds.minY) + 0.1;
        Vec3 down = new Vec3(0.0, -span, 0.0);
        double hit = probe.sweep(contact, down);
        if (Double.isFinite(hit) && hit >= 0.0 && hit <= 1.0) {
            return probeBottom + down.y * hit;
        }
        return contactBounds.maxY;
    }

    public static Vec3 clip(Entity mover, Vec3 motion, AABB box, List<VoxelShape> shapes, List<OrientedBox> contacts) {
        OrientedBox moving = at(mover, box);
        double vertical = clipAxis(Axis.Y, motion.y, box, shapes, moving, contacts);
        Vec3 rise = new Vec3(0.0, vertical, 0.0);
        box = box.move(rise);
        moving = translate(moving, rise);
        boolean zFirst = Math.abs(motion.x) < Math.abs(motion.z);
        Axis firstAxis = zFirst ? Axis.Z : Axis.X;
        Axis secondAxis = zFirst ? Axis.X : Axis.Z;
        double first = clipAxis(firstAxis, zFirst ? motion.z : motion.x, box, shapes, moving, contacts);
        Vec3 firstOffset = Vec3.ZERO.with(firstAxis, first);
        double second = clipAxis(secondAxis, zFirst ? motion.x : motion.z, box.move(firstOffset), shapes,
                translate(moving, firstOffset), contacts);
        return zFirst ? new Vec3(second, vertical, first) : new Vec3(first, vertical, second);
    }

    private static double clipAxis(Axis axis, double delta, AABB box, List<VoxelShape> shapes,
                                   OrientedBox moving, List<OrientedBox> contacts) {
        double clipped = delta == 0.0 ? 0.0 : Shapes.collide(axis, box, shapes, delta);
        if (clipped == 0.0) {
            return 0.0;
        }
        Vec3 travel = Vec3.ZERO.with(axis, clipped);
        double fraction = 1.0;
        AABB movingBounds = moving.bounds();
        for (OrientedBox target : contacts) {
            double hit = moving.sweep(target, travel);
            if (hit >= fraction) {
                continue;
            }
            if (axis == Axis.Y) {
                AABB targetBounds = target.bounds();
                if (clipped < 0.0 && (hit > 0.0 || movingBounds.minY >= targetBounds.maxY - 0.18)) {
                    fraction = Math.min(fraction, hit);
                    continue;
                }
                if (clipped > 0.0 && (hit > 0.0 || movingBounds.maxY <= targetBounds.minY + 0.18)) {
                    fraction = Math.min(fraction, hit);
                    continue;
                }
            }
            if (!increasesPenetration(
                    hit == 0.0 ? moving : translate(moving, travel.scale(hit)),
                    target, travel)) {
                continue;
            }
            fraction = Math.min(fraction, hit);
        }
        return clipped * fraction;
    }

    private static OrientedBox at(Entity mover, AABB box) {
        return mover instanceof PhysicsPropEntity
                ? translate(EntityContactBoxes.at(mover), box.getCenter().subtract(mover.getBoundingBox().getCenter()))
                : OrientedBox.fromAabb(box);
    }

    private static OrientedBox translate(OrientedBox box, Vec3 offset) {
        return new OrientedBox(box.center().add(offset), box.halfExtents(), box.axisX(), box.axisY(), box.axisZ());
    }

    public static boolean canCollide(Entity mover, Entity target) {
        if (mover instanceof Player && target instanceof PhysicsPropEntity && !(target instanceof FlyingBasinEntity)) {
            return false;
        }
        if ((mover instanceof PhysicsPropEntity prop && prop.hasTopSupport(target))
                || (target instanceof PhysicsPropEntity supported && supported.hasTopSupport(mover))) {
            return false;
        }
        if (mover instanceof PrimedTnt tnt && target instanceof FlyingBasinEntity basin && basin.isSupportedByTnt(tnt)) {
            return false;
        }
        if (mover instanceof FlyingBasinEntity basin && target instanceof PrimedTnt tnt && basin.isSupportedByTnt(tnt)) {
            return false;
        }
        if (target instanceof PhysicsPropEntity prop) {
            return mover != target && EntitySelector.NO_SPECTATORS.test(target)
                    && prop.participatesInObbContact() && !mover.isPassengerOfSameVehicle(prop);
        }
        return mover != target && EntitySelector.NO_SPECTATORS.test(target) && mover.canCollideWith(target);
    }

    private static boolean increasesPenetration(OrientedBox moving, OrientedBox target, Vec3 travel) {
        Vec3[] movingAxes = {moving.axisX(), moving.axisY(), moving.axisZ()};
        Vec3[] targetAxes = {target.axisX(), target.axisY(), target.axisZ()};
        Vec3[] axes = new Vec3[15];
        System.arraycopy(movingAxes, 0, axes, 0, 3);
        System.arraycopy(targetAxes, 0, axes, 3, 3);
        int next = 6;
        for (Vec3 movingAxis : movingAxes) {
            for (Vec3 targetAxis : targetAxes) {
                axes[next++] = movingAxis.cross(targetAxis);
            }
        }
        Vec3 separation = moving.center().subtract(target.center());
        double shallowest = Double.POSITIVE_INFINITY;
        double shallowestNonInward = Double.POSITIVE_INFINITY;
        for (Vec3 candidate : axes) {
            double length = candidate.length();
            if (length < EPSILON) {
                continue;
            }
            Vec3 axis = candidate.scale(1.0 / length);
            double offset = separation.dot(axis);
            double depth = radius(moving, axis) + radius(target, axis) - Math.abs(offset);
            double speed = travel.dot(axis);
            shallowest = Math.min(shallowest, depth);
            if (Math.abs(offset) <= EPSILON || Math.abs(speed) <= EPSILON
                    || Math.signum(speed) == Math.signum(offset)) {
                shallowestNonInward = Math.min(shallowestNonInward, depth);
            }
        }
        return shallowestNonInward > shallowest + EPSILON;
    }

    private static double radius(OrientedBox box, Vec3 axis) {
        return box.halfExtents().x * Math.abs(box.axisX().dot(axis))
                + box.halfExtents().y * Math.abs(box.axisY().dot(axis))
                + box.halfExtents().z * Math.abs(box.axisZ().dot(axis));
    }
}
