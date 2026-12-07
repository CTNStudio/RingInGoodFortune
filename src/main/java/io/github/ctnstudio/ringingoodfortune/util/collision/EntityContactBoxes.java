package io.github.ctnstudio.ringingoodfortune.util.collision;

import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FestivalFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.RideableFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownSnapCracker;
import net.minecraft.util.Mth;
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
        Vec3 position = new Vec3(entity.xo, entity.yo, entity.zo).lerp(entity.position(), partialTick);
        return at(entity, position, partialTick);
    }

    public static OrientedBox atOffset(Entity entity, Vec3 offset) {
        return at(entity, entity.position().add(offset), 1.0F);
    }

    private static OrientedBox at(Entity entity, Vec3 position, float partialTick) {
        if (entity instanceof ThrownFirecracker firecracker) {
            return propBox(firecracker, position, partialTick, 2, 4, 4, 12, false);
        }

        if (entity instanceof FestivalFireworkEntity firework) {
            return propBox(firework, position, partialTick, 5, 6, 10, 6, false);
        }

        if (entity instanceof RideableFireworkEntity firework) {
            return propBox(firework, position, partialTick, 7.5, 10, 15, 10, false);
        }

        if (entity instanceof FlyingBasinEntity basin) {
            return propBox(basin, position, partialTick, 3, 12, 6, 12, basin.isInverted());
        }

        AABB bounds = entity.getBoundingBox().move(position.subtract(entity.position()));
        if (entity instanceof ThrownSnapCracker) {
            float yaw = -Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
            float pitch = Mth.rotLerp(partialTick, entity.xRotO, entity.getXRot());
            return orientedBox(bounds.getCenter(), new Vec3(bounds.getXsize(), bounds.getYsize(), bounds.getZsize())
                    .scale(0.5), rotation(yaw, pitch, 0.0F));
        }

        return OrientedBox.fromAabb(bounds);
    }

    private static OrientedBox propBox(PhysicsPropEntity prop, Vec3 position, float partialTick,
            double pivot, double width, double height, double depth, boolean inverted) {
        Quaternionf rotation = rotation(prop.getRenderRotY(partialTick), prop.getRenderRotX(partialTick),
                prop.getRenderRotZ(partialTick));
        if (inverted) {
            rotation.rotateZ((float) Math.PI);
        }

        Vec3 halfExtents = new Vec3(width, height, depth).scale(MODEL_UNIT * 0.5);
        double pivotY = pivot * MODEL_UNIT;
        Vec3 center = position.add(0.0, pivotY, 0.0)
                .add(axis(rotation, new Vector3f(0.0F, 1.0F, 0.0F)).scale(halfExtents.y - pivotY));
        return orientedBox(center, halfExtents, rotation);
    }

    private static Quaternionf rotation(float yaw, float pitch, float roll) {
        return new Quaternionf().rotationYXZ((float) Math.toRadians(yaw), (float) Math.toRadians(pitch),
                (float) Math.toRadians(roll));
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
