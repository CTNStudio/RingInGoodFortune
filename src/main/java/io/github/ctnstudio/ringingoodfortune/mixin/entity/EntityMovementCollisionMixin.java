package io.github.ctnstudio.ringingoodfortune.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityMovementContacts;
import io.github.ctnstudio.ringingoodfortune.util.collision.OrientedBox;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public abstract class EntityMovementCollisionMixin {
    @Shadow
    private static List<VoxelShape> collectColliders(Entity entity, Level level, List<VoxelShape> collisions, AABB box) {
        throw new AssertionError();
    }

    @WrapOperation(method = "collide", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getEntityCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private List<VoxelShape> ringInGoodFortune$entityShapes(Level level, Entity mover, AABB box,
                                                          Operation<List<VoxelShape>> original) {
        return EntityMovementContacts.enabled(mover)
                ? EntityMovementContacts.ordinaryShapes(level, mover, box)
                : original.call(level, mover, box);
    }

    @WrapOperation(method = "collide", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;collideBoundingBox(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Lnet/minecraft/world/level/Level;Ljava/util/List;)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 ringInGoodFortune$clipMovement(Entity mover, Vec3 motion, AABB box, Level level,
                                              List<VoxelShape> shapes, Operation<Vec3> original,
                                              @Share("propContacts") LocalRef<List<OrientedBox>> shared) {
        if (!EntityMovementContacts.enabled(mover)) {
            return original.call(mover, motion, box, level, shapes);
        }
        var contacts = EntityMovementContacts.find(mover, motion, box);
        if (contacts.isEmpty()) {
            return original.call(mover, motion, box, level, shapes);
        }
        shared.set(contacts);
        return EntityMovementContacts.clip(mover, motion, box,
                collectColliders(mover, level, shapes, box.expandTowards(motion)), contacts);
    }

    @WrapOperation(method = "collide", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;collectCandidateStepUpHeights(Lnet/minecraft/world/phys/AABB;Ljava/util/List;FF)[F"))
    private float[] ringInGoodFortune$propStepHeights(AABB box, List<VoxelShape> shapes, float maxStep, float deltaY,
                                                    Operation<float[]> original,
                                                    @Share("propContacts") LocalRef<List<OrientedBox>> shared) {
        float[] heights = original.call(box, shapes, maxStep, deltaY);
        List<OrientedBox> contacts = shared.get();
        return contacts == null ? heights
                : EntityMovementContacts.stepHeights((Entity) (Object) this, box, maxStep, deltaY, heights, contacts);
    }

    @WrapOperation(method = "collide", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;collideWithShapes(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/List;)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 ringInGoodFortune$clipStep(Vec3 motion, AABB box, List<VoxelShape> shapes, Operation<Vec3> original,
                                          @Share("propContacts") LocalRef<List<OrientedBox>> shared) {
        Entity mover = (Entity) (Object) this;
        List<OrientedBox> contacts = shared.get();
        if (contacts == null) {
            return original.call(motion, box, shapes);
        }
        return EntityMovementContacts.clip(mover, motion, box, shapes, contacts);
    }
}
