package io.github.ctnstudio.ringingoodfortune.util.collision;

import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FestivalFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.RideableFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownSnapCracker;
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

    private static OrientedBox at(Entity entity, Vec3 position, float partialTick) {
        if (entity instanceof PhysicsPropEntity prop) {
            PropLayout layout = layout(prop);
            if (layout != null) {
                Quaternionf rotation = rotation(prop, partialTick);
                Vec3 localCenter = new Vec3(0.0, layout.halfExtents.y, 0.0);
                Vec3 center = transformPosition(prop, localCenter, position, layout.pivotY, partialTick, rotation);
                return orientedBox(center, layout.halfExtents, rotation);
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
        Quaternionf rotation = prop.getPhysicsRotation(partialTick);
        if (prop instanceof FlyingBasinEntity basin && basin.isInverted()) {
            rotation.rotateZ((float) Math.PI);
        }

        return rotation;
    }

    public static double pivotY(PhysicsPropEntity prop) {
        PropLayout layout = layout(prop);
        return layout == null ? prop.getBbHeight() * 0.5 : layout.pivotY;
    }

    public static double renderOffsetY(PhysicsPropEntity prop, float partialTick) {
        return prop.getContactGroundOffset(partialTick);
    }

    public static Vec3 localToWorldPosition(PhysicsPropEntity prop, Vec3 local, float partialTick) {
        return transformPosition(prop, local, position(prop, partialTick), pivotY(prop), partialTick,
                rotation(prop, partialTick));
    }

    public static Vec3 localToWorldVector(PhysicsPropEntity prop, Vec3 local, float partialTick) {
        return axis(rotation(prop, partialTick), new Vector3f((float) local.x, (float) local.y, (float) local.z));
    }

    private static Vec3 transformPosition(PhysicsPropEntity prop, Vec3 local, Vec3 position, double pivotY,
            float partialTick, Quaternionf rotation) {
        Vec3 relative = axis(rotation, new Vector3f((float) local.x, (float) (local.y - pivotY), (float) local.z));
        return position.add(0.0, pivotY + renderOffsetY(prop, partialTick), 0.0).add(relative);
    }

    private static Vec3 position(Entity entity, float partialTick) {
        return new Vec3(entity.xo, entity.yo, entity.zo).lerp(entity.position(), partialTick);
    }

    private static PropLayout layout(PhysicsPropEntity prop) {
        if (prop instanceof ThrownFirecracker) {
            return PropLayout.FIRECRACKER;
        }

        if (prop instanceof FestivalFireworkEntity) {
            return PropLayout.FESTIVAL_FIREWORK;
        }

        if (prop instanceof RideableFireworkEntity) {
            return PropLayout.RIDEABLE_FIREWORK;
        }

        return prop instanceof FlyingBasinEntity ? PropLayout.BASIN : null;
    }

    private enum PropLayout {
        FIRECRACKER(2, 4, 4, 12),
        FESTIVAL_FIREWORK(5, 6, 10, 6),
        RIDEABLE_FIREWORK(7.5, 10, 15, 10),
        BASIN(3, 12, 6, 12);

        private final double pivotY;
        private final Vec3 halfExtents;

        PropLayout(double pivot, double width, double height, double depth) {
            this.pivotY = pivot * MODEL_UNIT;
            this.halfExtents = new Vec3(width, height, depth).scale(MODEL_UNIT * 0.5);
        }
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
