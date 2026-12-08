package io.github.ctnstudio.ringingoodfortune.common.entity.physics;

import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityMovementContacts;
import io.github.ctnstudio.ringingoodfortune.util.collision.OrientedBox;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class PropRopeSolver {
    private static final int BASE_SUBSTEPS = 8;
    private static final int MAX_SUBSTEPS = 96;
    private static final int ITERATIONS = 5;
    private static final double ROPE_LENGTH = 0.06;
    private static final double ROPE_COMPLIANCE = 0.00008;
    public static final double MAX_SPEED = 4.0;
    private static final double MAX_SPIN = Math.PI;
    private static final double MAX_CONTACT_CORRECTION = 0.12;
    private static final double FRICTION = 0.48;
    private static final double EPSILON = 1.0E-7;
    private static final Map<PhysicsPropEntity, MotionSample> LAST_MOTION =
            Collections.synchronizedMap(new WeakHashMap<>());

    private PropRopeSolver() {
    }

    public static void step(ServerLevel level, Collection<PhysicsPropEntity> props) {
        Map<PhysicsPropEntity, Body> bodies = new LinkedHashMap<>();
        long tick = level.getGameTime();
        for (PhysicsPropEntity prop : props) {
            if (prop.level() == level && prop.isAlive() && prop.ropeMovable()) {
                bodies.computeIfAbsent(prop, Body::new);
            }
        }
        List<Body> dynamic = new ArrayList<>(bodies.values());
        List<Rope> ropes = new ArrayList<>();
        Map<Body, List<Rope>> children = new LinkedHashMap<>();
        for (Body child : dynamic) {
            Vec3 anchorPoint = child.prop.ropeFixedPoint();
            Body parent = null;
            Vec3 previousAnchorPoint = anchorPoint;
            if (child.prop.ropeAnchorId() != null) {
                Entity anchor = child.prop.resolveRopeAnchor(level);
                if (anchor == null || anchor == child.prop) {
                    continue;
                }
                parent = bodies.get(anchor);
                anchorPoint = child.prop.ropeAnchorPoint(anchor);
                if (parent == null) {
                    previousAnchorPoint = child.prop.previousRopeAnchorPoint(anchor);
                }
            }
            if (anchorPoint != null) {
                Rope rope = new Rope(child, parent, anchorPoint, previousAnchorPoint);
                rope.testExternalImpulse(tick);
                child.connection = rope;
                if (parent != null) {
                    children.computeIfAbsent(parent, ignored -> new ArrayList<>()).add(rope);
                }
                ropes.add(rope);
            }
        }

        ArrayDeque<Rope> pending = new ArrayDeque<>();
        for (Rope rope : ropes) {
            if (rope.parent == null || rope.parent.connection == null) {
                pending.add(rope);
            }
        }
        ropes.clear();
        while (!pending.isEmpty()) {
            Rope rope = pending.removeFirst();
            ropes.add(rope);
            pending.addAll(children.getOrDefault(rope.child, List.of()));
        }

        int substeps = BASE_SUBSTEPS;
        for (Body body : dynamic) {
            Vec3 half = EntityContactBoxes.at(body.prop).halfExtents();
            double radius = half.length();
            double targetStep = Math.clamp(Math.min(half.x, Math.min(half.y, half.z)), 0.06, 0.125);
            double travel = body.velocity.length() + body.spin.length() * radius + body.prop.ropeGravity();
            substeps = Math.max(substeps, Math.min(MAX_SUBSTEPS, (int) Math.ceil(2.0 * travel / targetStep)));
        }
        double dt = 1.0 / substeps;
        double linearDamping = Math.pow(0.95, dt);
        double angularDamping = Math.pow(0.92, dt);
        for (int substep = 0; substep < substeps; substep++) {
            for (Body body : dynamic) {
                body.predict(dt);
            }
            double progress = (substep + 1) * dt;
            for (Rope rope : ropes) {
                rope.multiplier = 0.0;
                rope.testBreak(progress);
            }
            List<Contact> contacts = new ArrayList<>();
            int positionIterations = Math.clamp(ropes.size() * 3, ITERATIONS, 32);
            for (int iteration = 0; iteration < positionIterations; iteration++) {
                solveContacts(level, dynamic, bodies, contacts);
                double error = 0.0;
                for (int index = 0; index < ropes.size(); index++) {
                    Rope rope = ropes.get((iteration & 1) == 0 ? index : ropes.size() - index - 1);
                    error = Math.max(error, rope.project(progress, dt));
                }
                if (iteration + 1 >= ITERATIONS && error < 0.001) {
                    break;
                }
            }
            for (Body body : dynamic) {
                body.velocity = body.velocity.scale(linearDamping);
                body.spin = body.spin.scale(angularDamping);
            }
            for (int iteration = 0; iteration < positionIterations; iteration++) {
                for (int index = 0; index < ropes.size(); index++) {
                    Rope rope = ropes.get((iteration & 1) == 0 ? ropes.size() - index - 1 : index);
                    rope.solveVelocity(progress);
                }
                for (Contact contact : contacts) {
                    contact.applyImpulse();
                }
            }
        }
        for (Body body : dynamic) {
            if (!body.prop.ropeMovable()) {
                continue;
            }
            body.prop.applyRopeState(body.center.subtract(body.pivot), body.rotation,
                    limit(body.velocity, MAX_SPEED), limit(body.spin, MAX_SPIN).scale(180.0 / Math.PI), body.grounded);
            LAST_MOTION.put(body.prop, new MotionSample(tick, body.prop.getDeltaMovement(), spinOf(body.prop)));
        }
        for (Body body : dynamic) {
            if (body.prop.ropeMovable()) {
                body.reportImpact();
            }
        }
    }

    private static Vec3 spinOf(PhysicsPropEntity prop) {
        return new Vec3(prop.getAngVelX(), prop.getAngVelY(), prop.getAngVelZ()).scale(Math.PI / 180.0);
    }

    private static Vec3 externalPointDisplacement(Body body, Vec3 localPoint, long tick) {
        MotionSample sample = LAST_MOTION.get(body.prop);
        Vec3 velocity = body.velocity;
        Vec3 spin = body.spin;
        if (sample != null && sample.tick == tick - 1) {
            velocity = velocity.subtract(sample.velocity);
            spin = spin.subtract(sample.spin);
        }
        Quaternionf freeRotation = new Quaternionf(body.rotation);
        turn(freeRotation, spin);
        return velocity.add(rotate(freeRotation, localPoint).subtract(rotate(body.rotation, localPoint)));
    }

    private static void solveContacts(ServerLevel level, List<Body> dynamic,
                                      Map<PhysicsPropEntity, Body> bodies, List<Contact> contacts) {
        for (int index = 0; index < dynamic.size(); index++) {
            Body body = dynamic.get(index);
            if (!body.prop.participatesInObbContact()) {
                continue;
            }
            body.refreshNeighborhood(level, bodies);
            for (OrientedBox block : body.blocks) {
                if (body.bounds().intersects(block.bounds())) {
                    separate(body, null, null, block.parts(), contacts);
                }
            }
            for (int otherIndex = index + 1; otherIndex < dynamic.size(); otherIndex++) {
                Body other = dynamic.get(otherIndex);
                if (other.prop.participatesInObbContact() && body.bounds().intersects(other.bounds())) {
                    separate(body, other, null, other.parts(), contacts);
                }
            }
            for (Entity other : body.neighbors) {
                if (other.isRemoved() || !body.bounds().intersects(other.getBoundingBox())) {
                    continue;
                }
                OrientedBox target = EntityContactBoxes.at(other);
                separate(body, null, other, target.parts(), contacts);
            }
        }
    }

    private static void separate(Body body, @Nullable Body other, @Nullable Entity external,
                                 List<OrientedBox> targets, List<Contact> contacts) {
        Vec3 correction = null;
        OrientedBox ownPart = null;
        OrientedBox targetPart = null;
        for (OrientedBox part : body.parts()) {
            for (OrientedBox target : targets) {
                if (!part.bounds().intersects(target.bounds())) {
                    continue;
                }
                Vec3 overlap = part.minimumTranslationVector(target);
                if (overlap != null && (correction == null || overlap.lengthSqr() > correction.lengthSqr())) {
                    correction = overlap;
                    ownPart = part;
                    targetPart = target;
                }
            }
        }
        if (correction == null || ownPart == null || targetPart == null || correction.lengthSqr() <= EPSILON * EPSILON
                || (external instanceof PhysicsPropEntity prop
                        && (prop.hasTopSupport(body.prop) || body.prop.defersToFreeLanding(prop, correction)))) {
            return;
        }
        double penetration = correction.length();
        Vec3 normal = correction.scale(1.0 / penetration);
        Vec3 ownPoint = ownPart.deepestContactPoint(normal);
        Vec3 targetPoint = targetPart.deepestContactPoint(normal.scale(-1.0));
        Vec3 ownArm = ownPoint.subtract(body.center);
        Vec3 otherArm = other == null ? Vec3.ZERO : targetPoint.subtract(other.center);
        double mass = effectiveMass(body, ownArm, other, otherArm, normal);
        double impulse = Math.min(penetration, MAX_CONTACT_CORRECTION) / mass;
        contacts.add(new Contact(body, other, external, ownArm, otherArm, targetPoint, normal));
        body.project(ownArm, normal.scale(impulse));
        if (other != null) {
            other.project(otherArm, normal.scale(-impulse));
            other.grounded |= normal.y < -0.65;
        }
        body.grounded |= normal.y > 0.65;
    }

    private static double effectiveMass(Body first, Vec3 firstArm, @Nullable Body second, Vec3 secondArm, Vec3 axis) {
        return first.inverseEffectiveMass(firstArm, axis)
                + (second == null ? 0.0 : second.inverseEffectiveMass(secondArm, axis));
    }

    private static Vec3 limit(Vec3 vector, double maximum) {
        double length = vector.length();
        return length > maximum ? vector.scale(maximum / length) : vector;
    }

    private static Vec3 rotate(Quaternionf orientation, Vec3 vector) {
        Vector3f result = orientation.transform(new Vector3f((float) vector.x, (float) vector.y, (float) vector.z));
        return new Vec3(result.x, result.y, result.z);
    }

    private static void turn(Quaternionf orientation, Vec3 radians) {
        double angle = radians.length();
        if (angle > EPSILON) {
            Quaternionf delta = new Quaternionf().rotationAxis((float) angle,
                    (float) (radians.x / angle), (float) (radians.y / angle), (float) (radians.z / angle));
            orientation.premul(delta).normalize();
        }
    }

    private static final class Body {
        private final PhysicsPropEntity prop;
        private @Nullable Rope connection;
        private final List<OrientedBox> blocks = new ArrayList<>();
        private List<Entity> neighbors = List.of();
        private final Map<PhysicsPropEntity, Double> sideContacts = new LinkedHashMap<>();
        private @Nullable AABB neighborhood;
        private final Vec3 pivot;
        private final Vec3 initialCenter;
        private final List<OrientedBox> initialParts;
        private final Quaternionf initialInverse;
        private final Quaternionf rotation;
        private final double inverseMass;
        private final Vec3 inverseInertia;
        private Vec3 center;
        private Vec3 velocity;
        private Vec3 spin;
        private final Vec3 incomingVelocity;
        private boolean grounded;
        private boolean horizontalContact;
        private boolean verticalContact;
        private double groundClosingSpeed;
        private double wallClosingSpeed;
        private @Nullable List<OrientedBox> cachedParts;
        private @Nullable AABB cachedBounds;

        private Body(PhysicsPropEntity prop) {
            this.prop = prop;
            pivot = new Vec3(0.0, EntityContactBoxes.pivotY(prop), 0.0);
            initialCenter = prop.position().add(pivot);
            center = initialCenter;
            rotation = new Quaternionf(EntityContactBoxes.rotation(prop, 1.0F));
            initialInverse = new Quaternionf(rotation).conjugate();
            OrientedBox box = EntityContactBoxes.at(prop);
            initialParts = box.parts();
            Vec3 size = box.halfExtents().scale(2.0);
            double mass = Math.max(0.25, Math.min(6.0, size.x * size.y * size.z * 4.0));
            inverseMass = 1.0 / mass;
            inverseInertia = new Vec3(inverseMoment(mass, size.y, size.z),
                    inverseMoment(mass, size.x, size.z), inverseMoment(mass, size.x, size.y));
            velocity = prop.getDeltaMovement();
            incomingVelocity = velocity;
            spin = new Vec3(prop.getAngVelX(), prop.getAngVelY(), prop.getAngVelZ()).scale(Math.PI / 180.0);
        }

        private static double inverseMoment(double mass, double width, double height) {
            return 1.0 / (mass * Math.max(0.025, (width * width + height * height) / 12.0));
        }

        private void predict(double dt) {
            grounded = false;
            velocity = limit(velocity.add(0.0, -prop.ropeGravity() * dt, 0.0), MAX_SPEED);
            spin = limit(spin, MAX_SPIN);
            center = center.add(velocity.scale(dt));
            turn(rotation, spin.scale(dt));
            invalidateGeometry();
        }

        private Vec3 localPoint(Vec3 point) {
            return rotate(initialInverse, point.subtract(initialCenter));
        }

        private Vec3 applyInverseInertia(Vec3 torque) {
            Vec3 local = rotate(new Quaternionf(rotation).conjugate(), torque);
            return rotate(rotation, local.multiply(inverseInertia));
        }

        private double inverseEffectiveMass(Vec3 arm, Vec3 axis) {
            Vec3 lever = arm.cross(axis);
            return inverseMass + lever.dot(applyInverseInertia(lever));
        }

        private void project(Vec3 arm, Vec3 impulse) {
            Vec3 angle = limit(applyInverseInertia(arm.cross(impulse)), 0.22);
            center = center.add(impulse.scale(inverseMass));
            turn(rotation, angle);
            invalidateGeometry();
        }

        private void impulse(Vec3 arm, Vec3 impulse) {
            velocity = velocity.add(impulse.scale(inverseMass));
            spin = spin.add(applyInverseInertia(arm.cross(impulse)));
        }

        private Vec3 pointVelocity(Vec3 arm) {
            return velocity.add(spin.cross(arm));
        }

        private void recordImpact(Vec3 normal, double closingSpeed) {
            if (Math.abs(normal.y) > 0.65) {
                verticalContact = true;
                if (normal.y > 0.65) {
                    groundClosingSpeed = Math.max(groundClosingSpeed, closingSpeed);
                }
            } else {
                horizontalContact = true;
                wallClosingSpeed = Math.max(wallClosingSpeed, closingSpeed);
            }
        }

        private void refreshNeighborhood(ServerLevel level, Map<PhysicsPropEntity, Body> bodies) {
            AABB box = bounds();
            if (neighborhood != null && neighborhood.contains(box.minX, box.minY, box.minZ)
                    && neighborhood.contains(box.maxX, box.maxY, box.maxZ)) {
                return;
            }
            neighborhood = box.inflate(0.35);
            blocks.clear();
            for (var shape : level.getBlockCollisions(prop, neighborhood)) {
                for (AABB part : shape.toAabbs()) {
                    blocks.add(OrientedBox.fromAabb(part));
                }
            }
            neighbors = level.getEntities(prop, neighborhood.inflate(EntityContactBoxes.BROAD_PHASE_MARGIN),
                    entity -> entity.isAlive() && !bodies.containsKey(entity)
                            && (entity instanceof PhysicsPropEntity other
                                    ? other.participatesInObbContact() && !(other.usesRopeSolver() && other.ropeMovable())
                                    : EntityMovementContacts.yieldsToOrdinaryEntities(prop)
                                            ? EntityMovementContacts.canCollide(prop, entity) : entity.canBeCollidedWith()));
        }

        private void reportImpact() {
            sideContacts.forEach((other, speed) -> {
                prop.notifyRopePropContact(other, incomingVelocity, speed);
                other.notifyRopePropContact(prop, other.getDeltaMovement(), speed);
            });
            prop.finishRopeContactTick(incomingVelocity, horizontalContact, verticalContact,
                    groundClosingSpeed, wallClosingSpeed);
        }

        private List<OrientedBox> parts() {
            if (cachedParts != null) {
                return cachedParts;
            }
            Quaternionf delta = new Quaternionf(rotation).mul(initialInverse);
            List<OrientedBox> transformed = new ArrayList<>(initialParts.size());
            for (OrientedBox part : initialParts) {
                transformed.add(new OrientedBox(center.add(rotate(delta, part.center().subtract(initialCenter))),
                        part.halfExtents(), rotate(delta, part.axisX()), rotate(delta, part.axisY()),
                        rotate(delta, part.axisZ())));
            }
            cachedParts = transformed;
            return transformed;
        }

        private AABB bounds() {
            if (cachedBounds != null) {
                return cachedBounds;
            }
            List<OrientedBox> parts = parts();
            AABB bounds = parts.getFirst().bounds();
            for (int index = 1; index < parts.size(); index++) {
                bounds = bounds.minmax(parts.get(index).bounds());
            }
            cachedBounds = bounds;
            return bounds;
        }

        private void invalidateGeometry() {
            cachedParts = null;
            cachedBounds = null;
        }
    }

    private static final class MotionSample {
        private final long tick;
        private final Vec3 velocity;
        private final Vec3 spin;

        private MotionSample(long tick, Vec3 velocity, Vec3 spin) {
            this.tick = tick;
            this.velocity = velocity;
            this.spin = spin;
        }
    }

    private static final class Rope {
        private final Body child;
        @Nullable
        private final Body parent;
        private final Vec3 childPoint;
        private final Vec3 anchorPoint;
        private final Vec3 previousAnchorPoint;
        private final double breakLength;
        private double multiplier;
        private boolean broken;

        private Rope(Body child, @Nullable Body parent, Vec3 anchorPoint, @Nullable Vec3 previousAnchorPoint) {
            this.child = child;
            this.parent = parent;
            this.childPoint = child.localPoint(child.prop.ropeChildPoint());
            this.anchorPoint = parent == null ? anchorPoint : parent.localPoint(anchorPoint);
            this.previousAnchorPoint = previousAnchorPoint == null ? anchorPoint : previousAnchorPoint;
            breakLength = Math.max(ROPE_LENGTH + EPSILON, child.prop.ropeBreakLength());
        }

        private Vec3 anchorPosition(Vec3 parentArm, double progress) {
            return parent == null ? previousAnchorPoint.lerp(anchorPoint, progress) : parent.center.add(parentArm);
        }

        private void testExternalImpulse(long tick) {
            Vec3 parentArm = parent == null ? Vec3.ZERO : rotate(parent.rotation, anchorPoint);
            Vec3 delta = child.center.add(rotate(child.rotation, childPoint)).subtract(anchorPosition(parentArm, 0.0));
            Vec3 displacement = externalPointDisplacement(child, childPoint, tick);
            if (parent != null) {
                displacement = displacement.subtract(externalPointDisplacement(parent, anchorPoint, tick));
            }
            double projected = delta.add(displacement).length();
            if (projected > breakLength && projected > delta.length() + EPSILON) {
                detach();
            }
        }

        private void testBreak(double progress) {
            if (broken) {
                return;
            }
            Vec3 childArm = rotate(child.rotation, childPoint);
            Vec3 parentArm = parent == null ? Vec3.ZERO : rotate(parent.rotation, anchorPoint);
            double distance = child.center.add(childArm).distanceTo(anchorPosition(parentArm, progress));
            if (distance > breakLength) {
                detach();
            }
        }

        private double project(double progress, double dt) {
            if (broken) {
                return 0.0;
            }
            Vec3 childArm = rotate(child.rotation, childPoint);
            Vec3 parentArm = parent == null ? Vec3.ZERO : rotate(parent.rotation, anchorPoint);
            Vec3 delta = child.center.add(childArm).subtract(anchorPosition(parentArm, progress));
            double distance = delta.length();
            if (distance <= ROPE_LENGTH) {
                return 0.0;
            }
            Vec3 normal = delta.scale(1.0 / distance);
            double inverseMass = effectiveMass(child, childArm, parent, parentArm, normal);
            double compliance = ROPE_COMPLIANCE / (dt * dt);
            double pull = Math.max(0.0, (distance - ROPE_LENGTH - compliance * multiplier) / (inverseMass + compliance));
            multiplier += pull;
            child.project(childArm, normal.scale(-pull));
            if (parent != null) {
                parent.project(parentArm, normal.scale(pull));
            }
            return Math.max(0.0, distance - ROPE_LENGTH);
        }

        private void detach() {
            broken = true;
            child.prop.detachGlue();
        }

        private void solveVelocity(double progress) {
            if (broken) {
                return;
            }
            Vec3 childArm = rotate(child.rotation, childPoint);
            Vec3 parentArm = parent == null ? Vec3.ZERO : rotate(parent.rotation, anchorPoint);
            Vec3 delta = child.center.add(childArm).subtract(anchorPosition(parentArm, progress));
            double distance = delta.length();
            if (distance < EPSILON || (distance < ROPE_LENGTH - EPSILON && multiplier == 0.0)) {
                return;
            }
            Vec3 axis = delta.scale(1.0 / distance);
            Vec3 anchorVelocity = parent == null ? anchorPoint.subtract(previousAnchorPoint)
                    : parent.pointVelocity(parentArm);
            double separatingSpeed = child.pointVelocity(childArm).subtract(anchorVelocity).dot(axis);
            if (separatingSpeed <= EPSILON) {
                return;
            }
            Vec3 impulse = axis.scale(separatingSpeed / effectiveMass(child, childArm, parent, parentArm, axis));
            child.impulse(childArm, impulse.scale(-1.0));
            if (parent != null) {
                parent.impulse(parentArm, impulse);
            }
        }
    }

    private static final class Contact {
        private final Body first;
        @Nullable
        private final Body second;
        @Nullable
        private final Entity external;
        private final Vec3 firstLocalArm;
        private final Vec3 secondLocalArm;
        private final Vec3 targetPoint;
        private final Vec3 normal;

        private Contact(Body first, @Nullable Body second, @Nullable Entity external, Vec3 firstArm,
                        Vec3 secondArm, Vec3 targetPoint, Vec3 normal) {
            this.first = first;
            this.second = second;
            this.external = external;
            this.firstLocalArm = rotate(new Quaternionf(first.rotation).conjugate(), firstArm);
            this.secondLocalArm = second == null ? Vec3.ZERO
                    : rotate(new Quaternionf(second.rotation).conjugate(), secondArm);
            this.targetPoint = targetPoint;
            this.normal = normal;
        }

        private void applyImpulse() {
            Vec3 firstArm = rotate(first.rotation, firstLocalArm);
            Vec3 secondArm = second == null ? Vec3.ZERO : rotate(second.rotation, secondLocalArm);
            PhysicsPropEntity externalProp = external instanceof PhysicsPropEntity prop ? prop : null;
            Vec3 externalArm = Vec3.ZERO;
            double externalInverseInertia = 0.0;
            if (externalProp != null) {
                OrientedBox box = EntityContactBoxes.at(externalProp);
                externalArm = targetPoint.subtract(box.center());
                if (externalProp.ropeMovable()) {
                    externalInverseInertia = 0.25 / Math.max(0.02, box.halfExtents().lengthSqr() / 3.0);
                }
            }
            Vec3 relative = first.pointVelocity(firstArm).subtract(targetVelocity(secondArm, externalProp, externalArm));
            double normalSpeed = relative.dot(normal);
            PhysicsPropEntity otherProp = second != null ? second.prop : externalProp;
            if (otherProp != null && Math.abs(normal.y) <= 0.5 && normalSpeed < -EPSILON) {
                first.sideContacts.merge(otherProp, -normalSpeed, Math::max);
            }
            first.recordImpact(normal, -normalSpeed);
            if (second != null) {
                second.recordImpact(normal.scale(-1.0), -normalSpeed);
            }
            if (normalSpeed >= -EPSILON) {
                return;
            }
            double normalImpulse = -normalSpeed
                    / inverseMassAlong(firstArm, secondArm, normal, externalArm, externalInverseInertia);
            applyPair(firstArm, secondArm, normal.scale(normalImpulse), externalProp, externalInverseInertia);
            Vec3 afterNormal = first.pointVelocity(firstArm).subtract(targetVelocity(secondArm, externalProp, externalArm));
            Vec3 tangent = afterNormal.subtract(normal.scale(afterNormal.dot(normal)));
            double speed = tangent.length();
            if (speed > EPSILON) {
                Vec3 axis = tangent.scale(1.0 / speed);
                double frictionImpulse = Math.min(
                        speed / inverseMassAlong(firstArm, secondArm, axis, externalArm, externalInverseInertia),
                        FRICTION * normalImpulse);
                applyPair(firstArm, secondArm, axis.scale(-frictionImpulse), externalProp, externalInverseInertia);
            }
        }

        private Vec3 targetVelocity(Vec3 secondArm, @Nullable PhysicsPropEntity externalProp, Vec3 externalArm) {
            if (second != null) {
                return second.pointVelocity(secondArm);
            }
            if (externalProp != null) {
                return externalProp.getDeltaMovement().add(spinOf(externalProp).cross(externalArm));
            }
            return external == null ? Vec3.ZERO : external.getDeltaMovement();
        }

        private void applyPair(Vec3 firstArm, Vec3 secondArm, Vec3 impulse,
                               @Nullable PhysicsPropEntity externalProp, double externalInverseInertia) {
            first.impulse(firstArm, impulse);
            if (second != null) {
                second.impulse(secondArm, impulse.scale(-1.0));
            } else if (externalProp != null && externalInverseInertia > 0.0) {
                externalProp.applyRopeContactImpulse(targetPoint, impulse.scale(-1.0));
            }
        }

        private double inverseMassAlong(Vec3 firstArm, Vec3 secondArm, Vec3 axis, Vec3 externalArm,
                                        double externalInverseInertia) {
            double mass = effectiveMass(first, firstArm, second, secondArm, axis);
            return externalInverseInertia > 0.0
                    ? mass + 1.0 + externalArm.cross(axis).lengthSqr() * externalInverseInertia
                    : mass;
        }
    }
}
