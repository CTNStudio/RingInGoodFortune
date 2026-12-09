package io.github.ctnstudio.ringingoodfortune.util.collision;

import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FestivalFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.RideableFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.SimpleFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.TwoStageFirecrackerEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsItemEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownSnapCracker;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class EntityContactBoxes {
    public static final double BROAD_PHASE_MARGIN = 1.0;
    private static final double MODEL_UNIT = 1.0 / 16.0;

    public static OrientedBox at(Entity entity) {
        return at(entity, entity.position(), 1.0F);
    }

    public static OrientedBox previous(Entity entity) {
        return at(entity, 0.0F);
    }

    public static OrientedBox at(Entity entity, float partialTick) {
        return at(entity, position(entity, partialTick), partialTick);
    }

    public static OrientedBox atOffset(Entity entity, Vec3 offset) {
        return at(entity, entity.position().add(offset), 1.0F);
    }

    public static OrientedBox at(Entity entity, Vec3 position, float partialTick) {
        if (entity instanceof FlyingBasinEntity basin) {
            return basinBox(basin, position, partialTick, true);
        }
        if (entity instanceof PhysicsPropEntity prop) {
            AABB local = bodyBounds(prop);
            if (local != null) {
                Quaternionf rotation = rotation(prop, partialTick);
                Vec3 halfExtents = new Vec3(local.getXsize(), local.getYsize(), local.getZsize()).scale(0.5);
                Vec3 center = position.add(0.0, halfExtents.y, 0.0);
                return orientedBox(center, halfExtents, rotation);
            }
        }

        AABB bounds = entity.getBoundingBox().move(position.subtract(entity.position()));
        if (entity instanceof ThrownSnapCracker snap) {
            return orientedBox(bounds.getCenter(), new Vec3(bounds.getXsize(), bounds.getYsize(), bounds.getZsize())
                    .scale(0.5), snap.getFlightRotation(partialTick));
        }

        return OrientedBox.fromAabb(bounds);
    }

    public static Quaternionf rotation(PhysicsPropEntity prop, float partialTick) {
        return prop.getPhysicsRotation(partialTick);
    }

    public static double pivotY(PhysicsPropEntity prop) {
        if (prop instanceof FlyingBasinEntity basin) {
            return basinHeight(basin) * basinScale(basin) * MODEL_UNIT * 0.5;
        }
        AABB local = bodyBounds(prop);
        return local == null ? prop.getBbHeight() * 0.5 : local.getYsize() * 0.5;
    }

    public static float basinScale(FlyingBasinEntity basin) {
        return basin.isBucket() ? ModEntityTypes.BUCKET_SCALE : 1.0F;
    }

    public static double basinOffsetZ(FlyingBasinEntity basin) {
        return basin.isBucket() ? ModEntityTypes.BUCKET_OFFSET_Z : 0.0;
    }

    private static double basinHeight(FlyingBasinEntity basin) {
        return basin.isBucket() ? ModEntityTypes.BUCKET_HEIGHT : ModEntityTypes.BASIN_HEIGHT;
    }

    private static double basinWidth(FlyingBasinEntity basin) {
        return basin.isBucket() ? ModEntityTypes.BUCKET_WIDTH : ModEntityTypes.BASIN_WIDTH;
    }

    public static Vec3 localBodyCenter(FlyingBasinEntity basin) {
        double width = basinWidth(basin);
        double height = basinHeight(basin);
        double baseVolume = width * width;
        double wallVolume = (4.0 * width - 4.0) * (height - 1.0);
        double centerY = (baseVolume * 0.5 + wallVolume * (height + 1.0) * 0.5) / (baseVolume + wallVolume);
        return new Vec3(0.0, centerY * MODEL_UNIT * basinScale(basin), basinOffsetZ(basin));
    }

    public static Vec3 worldBodyCenter(FlyingBasinEntity basin) {
        return localToWorldPosition(basin, localBodyCenter(basin), 1.0F);
    }

    public static Optional<ContactRayHit> clip(Entity entity, Vec3 start, Vec3 end) {
        return clip(at(entity), start, end);
    }

    public static Optional<ContactRayHit> clip(OrientedBox shape, Vec3 start, Vec3 end) {
        ContactRayHit nearest = null;
        double nearestDistance = Double.POSITIVE_INFINITY;
        for (OrientedBox part : shape.parts()) {
            Vec3 half = part.halfExtents();
            AABB localBounds = new AABB(-half.x, -half.y, -half.z, half.x, half.y, half.z);
            Vec3 localStart = toLocal(part, start);
            Vec3 localEnd = toLocal(part, end);
            Vec3 localHit = localBounds.contains(localStart) ? localStart : localBounds.clip(localStart, localEnd).orElse(null);
            if (localHit == null) {
                continue;
            }
            double distance = localStart.distanceToSqr(localHit);
            if (distance >= nearestDistance) {
                continue;
            }
            double faceX = Math.abs(Math.abs(localHit.x) - half.x);
            double faceY = Math.abs(Math.abs(localHit.y) - half.y);
            double faceZ = Math.abs(Math.abs(localHit.z) - half.z);
            Vec3 normal = faceX <= faceY && faceX <= faceZ ? part.axisX().scale(Math.copySign(1.0, localHit.x))
                    : faceY <= faceZ ? part.axisY().scale(Math.copySign(1.0, localHit.y))
                    : part.axisZ().scale(Math.copySign(1.0, localHit.z));
            Vec3 worldHit = part.center().add(part.axisX().scale(localHit.x))
                    .add(part.axisY().scale(localHit.y)).add(part.axisZ().scale(localHit.z));
            nearest = new ContactRayHit(worldHit, normal);
            nearestDistance = distance;
        }
        return Optional.ofNullable(nearest);
    }

    private static Vec3 toLocal(OrientedBox part, Vec3 point) {
        Vec3 offset = point.subtract(part.center());
        return new Vec3(offset.dot(part.axisX()), offset.dot(part.axisY()), offset.dot(part.axisZ()));
    }

    public static final class ContactRayHit {
        private final Vec3 position;
        private final Vec3 normal;

        private ContactRayHit(Vec3 position, Vec3 normal) {
            this.position = position;
            this.normal = normal;
        }

        public Vec3 position() {
            return position;
        }

        public Vec3 normal() {
            return normal;
        }
    }

    public static OrientedBox basinShell(FlyingBasinEntity basin) {
        return basinBox(basin, basin.position(), 1.0F, false);
    }

    private static OrientedBox basinBox(FlyingBasinEntity basin, Vec3 position, float partialTick, boolean includeWalls) {
        double unit = MODEL_UNIT * basinScale(basin);
        double width = basinWidth(basin);
        double height = basinHeight(basin);
        double half = width * 0.5;
        double pivot = height * unit * 0.5;
        double offsetZ = basinOffsetZ(basin);
        Quaternionf rotation = rotation(basin, partialTick);
        Vec3 axisX = axis(rotation, new Vector3f(1.0F, 0.0F, 0.0F));
        Vec3 axisY = axis(rotation, new Vector3f(0.0F, 1.0F, 0.0F));
        Vec3 axisZ = axis(rotation, new Vector3f(0.0F, 0.0F, 1.0F));
        Vec3 center = transformPosition(new Vec3(0.0, pivot, offsetZ), position, pivot, rotation);
        OrientedBox shell = new OrientedBox(center, new Vec3(half * unit, pivot, half * unit), axisX, axisY, axisZ);
        if (!includeWalls) {
            return shell;
        }
        double wallCenter = (half - 0.5) * unit;
        Vec3 endWall = new Vec3(half * unit, (height - 1.0) * unit * 0.5, unit * 0.5);
        Vec3 sideWall = new Vec3(unit * 0.5, endWall.y, (half - 1.0) * unit);
        Vec3 walls = center.add(axisY.scale(unit * 0.5));
        return shell.withParts(List.of(
                new OrientedBox(center.add(axisY.scale(unit * 0.5 - pivot)),
                        new Vec3(half * unit, unit * 0.5, half * unit), axisX, axisY, axisZ),
                new OrientedBox(walls.add(axisZ.scale(-wallCenter)), endWall, axisX, axisY, axisZ),
                new OrientedBox(walls.add(axisZ.scale(wallCenter)), endWall, axisX, axisY, axisZ),
                new OrientedBox(walls.add(axisX.scale(-wallCenter)), sideWall, axisX, axisY, axisZ),
                new OrientedBox(walls.add(axisX.scale(wallCenter)), sideWall, axisX, axisY, axisZ)));
    }

    public static Vec3 localToWorldPosition(PhysicsPropEntity prop, Vec3 local, float partialTick) {
        return transformPosition(local, position(prop, partialTick), pivotY(prop), rotation(prop, partialTick));
    }

    public static Vec3 localToWorldVector(PhysicsPropEntity prop, Vec3 local, float partialTick) {
        return axis(rotation(prop, partialTick), new Vector3f((float) local.x, (float) local.y, (float) local.z));
    }

    private static Vec3 transformPosition(Vec3 local, Vec3 position, double pivotY, Quaternionf rotation) {
        Vec3 relative = axis(rotation, new Vector3f((float) local.x, (float) (local.y - pivotY), (float) local.z));
        return position.add(0.0, pivotY, 0.0).add(relative);
    }

    private static Vec3 position(Entity entity, float partialTick) {
        return new Vec3(entity.xo, entity.yo, entity.zo).lerp(entity.position(), partialTick);
    }

    private static AABB bodyBounds(PhysicsPropEntity prop) {
        return switch (prop) {
            case ThrownFirecracker thrown -> thrown.isMatchCracker()
                    ? ModEntityTypes.MATCH_CRACKER_BOUNDS : ModEntityTypes.FIRECRACKER_BOUNDS;
            case SimpleFireworkEntity firework -> firework.localContactBounds();
            case FestivalFireworkEntity ignored -> ModEntityTypes.FESTIVAL_FIREWORK_BOUNDS;
            case TwoStageFirecrackerEntity ignored -> ModEntityTypes.TWO_STAGE_FIRECRACKER_BOUNDS;
            case RideableFireworkEntity ignored -> ModEntityTypes.RIDEABLE_FIREWORK_BOUNDS;
            case PhysicsItemEntity ignored -> ModEntityTypes.PHYSICS_ITEM_BOUNDS;
            default -> null;
        };
    }

    private static OrientedBox orientedBox(Vec3 center, Vec3 halfExtents, Quaternionf rotation) {
        return new OrientedBox(center, halfExtents, axis(rotation, new Vector3f(1.0F, 0.0F, 0.0F)),
                axis(rotation, new Vector3f(0.0F, 1.0F, 0.0F)), axis(rotation, new Vector3f(0.0F, 0.0F, 1.0F)));
    }

    private static Vec3 axis(Quaternionf rotation, Vector3f axis) {
        rotation.transform(axis);
        return new Vec3(axis.x, axis.y, axis.z);
    }
}
