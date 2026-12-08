package io.github.ctnstudio.ringingoodfortune.common.entity.physics;

import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.events.EntityGlueTickEvents;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityMovementContacts;
import io.github.ctnstudio.ringingoodfortune.util.collision.OrientedBox;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class PropRopeSolver {
    private static final int SHORT_CHAIN_SUBSTEPS = 4;
    private static final int LONG_CHAIN_SUBSTEPS = 8;
    private static final int SHORT_CHAIN_LIMIT = 4;
    private static final int MAX_SUBSTEPS = 96;
    private static final int ITERATIONS = 5;
    private static final int DIRECT_PAIR_LIMIT = 4;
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
                Entity anchor = child.prop.isPhysicsSleeping()
                        ? level.getEntity(child.prop.ropeAnchorId()) : child.prop.resolveRopeAnchor(level);
                if (anchor == null || anchor == child.prop) {
                    continue;
                }
                parent = bodies.get(anchor);
                anchorPoint = child.prop.ropeAnchorPoint(anchor);
                previousAnchorPoint = anchorPoint;
                if (parent == null) {
                    if (child.prop.isPhysicsSleeping()) {
                        child.unsampledAnchor = anchor;
                    } else {
                        previousAnchorPoint = child.prop.previousRopeAnchorPoint(anchor);
                    }
                }
            }
            if (anchorPoint != null) {
                Rope rope = new Rope(child, parent, anchorPoint, previousAnchorPoint);
                if (!child.prop.isPhysicsSleeping()) {
                    rope.testExternalImpulse(tick);
                }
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
        int substeps = SHORT_CHAIN_SUBSTEPS;
        for (int depth = 1; !pending.isEmpty(); depth++) {
            for (int remaining = pending.size(); remaining > 0; remaining--) {
                Rope rope = pending.removeFirst();
                if (depth > SHORT_CHAIN_LIMIT && !rope.child.prop.isPhysicsSleeping()) {
                    substeps = LONG_CHAIN_SUBSTEPS;
                }
                ropes.add(rope);
                pending.addAll(children.getOrDefault(rope.child, List.of()));
            }
        }

        for (Body body : dynamic) {
            if (body.prop.isPhysicsSleeping()) {
                continue;
            }
            Vec3 half = body.initialShell.halfExtents();
            double radius = half.length();
            double targetStep = Math.clamp(Math.min(half.x, Math.min(half.y, half.z)), 0.06, 0.125);
            double travel = body.velocity.length() + body.spin.length() * radius + body.prop.ropeGravity();
            Rope connection = body.connection;
            if (connection != null && !connection.broken && connection.parent == null) {
                travel += connection.anchorPoint.distanceTo(connection.previousAnchorPoint);
            }
            substeps = Math.max(substeps, Math.min(MAX_SUBSTEPS, (int) Math.ceil(2.0 * travel / targetStep)));
        }
        double dt = 1.0 / substeps;
        double linearDamping = Math.pow(0.95, dt);
        double angularDamping = Math.pow(0.92, dt);
        ContactGrid grid = dynamic.size() > DIRECT_PAIR_LIMIT ? new ContactGrid(dynamic) : null;
        ContactSet contacts = new ContactSet();
        for (int substep = 0; substep < substeps; substep++) {
            for (Body body : dynamic) {
                if (!body.prop.isPhysicsSleeping()) {
                    body.predict(dt);
                }
            }
            double progress = (substep + 1) * dt;
            for (Rope rope : ropes) {
                rope.multiplier = 0.0;
                if (!rope.child.prop.isPhysicsSleeping()) {
                    rope.testBreak(progress);
                }
            }
            contacts.clear();
            int positionIterations = ITERATIONS;
            for (int iteration = 0; iteration < positionIterations; iteration++) {
                solveContacts(level, dynamic, bodies, grid, contacts);
                double error = 0.0;
                int activeRopes = 0;
                for (int index = 0; index < ropes.size(); index++) {
                    Rope rope = ropes.get((iteration & 1) == 0 ? index : ropes.size() - index - 1);
                    if (rope.child.prop.isPhysicsSleeping()) {
                        continue;
                    }
                    activeRopes++;
                    error = Math.max(error, rope.project(progress, dt));
                }
                positionIterations = Math.clamp(activeRopes * 3, ITERATIONS, 32);
                if (iteration + 1 >= ITERATIONS && error < 0.001) {
                    break;
                }
            }
            for (Body body : dynamic) {
                if (body.prop.isPhysicsSleeping()) {
                    continue;
                }
                body.velocity = body.velocity.scale(linearDamping);
                body.spin = body.spin.scale(angularDamping);
            }
            for (int iteration = 0; iteration < positionIterations; iteration++) {
                for (int index = 0; index < ropes.size(); index++) {
                    Rope rope = ropes.get((iteration & 1) == 0 ? ropes.size() - index - 1 : index);
                    if (!rope.child.prop.isPhysicsSleeping()) {
                        rope.solveVelocity(progress);
                    }
                }
                for (int index = 0; index < contacts.ordered.size(); index++) {
                    contacts.ordered.get(index).applyImpulse();
                }
            }
        }
        for (Body body : dynamic) {
            if (body.prop.isPhysicsSleeping() || !body.prop.ropeMovable()) {
                continue;
            }
            body.prop.applyRopeState(body.center.subtract(body.pivot), body.rotation,
                    limit(body.velocity, MAX_SPEED), limit(body.spin, MAX_SPIN).scale(180.0 / Math.PI), body.grounded);
            sampleMotion(level, body.prop);
            if (body.unsampledAnchor != null && body.connection != null && !body.connection.broken) {
                body.prop.previousRopeAnchorPoint(body.unsampledAnchor);
            }
        }
        for (Body body : dynamic) {
            if (!body.prop.isPhysicsSleeping() && body.prop.ropeMovable()) {
                body.reportImpact();
            }
        }
        sleepConnectedBodies(level, dynamic, ropes, contacts);
    }

    private static void sampleMotion(ServerLevel level, PhysicsPropEntity prop) {
        LAST_MOTION.put(prop, new MotionSample(level.getGameTime(), prop.getDeltaMovement(), spinOf(prop)));
    }

    public static void forgetMotion(PhysicsPropEntity prop) {
        LAST_MOTION.remove(prop);
    }

    private static void sleepConnectedBodies(ServerLevel level, List<Body> bodies, List<Rope> ropes, ContactSet contacts) {
        SupportEdges supports = new SupportEdges(ropes.size() + contacts.ordered.size());
        for (Body body : bodies) {
            body.sleepCandidate = !body.prop.isPhysicsSleeping();
        }
        for (Rope rope : ropes) {
            Body child = rope.child;
            if (!child.sleepCandidate || rope.broken) {
                continue;
            }
            Vec3 parentArm = rope.parent == null ? Vec3.ZERO : rotate(rope.parent.rotation, rope.anchorPoint);
            Vec3 childPoint = rope.child.center.add(rotate(rope.child.rotation, rope.childPoint));
            Vec3 lift = rope.anchorPosition(parentArm, 1.0).subtract(childPoint);
            child.ropeExcess = Math.max(0.0, lift.length() - ROPE_LENGTH);
            Body parent = rope.parent;
            boolean bearing = rope.multiplier > 0.0 && lift.y > EPSILON;
            if (parent != null && parent.sleepCandidate) {
                child.linkSleepComponent(parent);
                if (bearing) {
                    supports.add(parent, child);
                } else if (rope.multiplier > 0.0 && lift.y < -EPSILON) {
                    supports.add(child, parent);
                }
            } else if (rope.parent == null && rope.anchorPoint.distanceToSqr(rope.previousAnchorPoint) <= EPSILON * EPSILON) {
                child.supported |= bearing;
            } else {
                child.blocked = true;
            }
        }
        for (Contact contact : contacts.ordered) {
            Body first = contact.first;
            Body second = contact.second;
            if (!first.sleepCandidate) {
                continue;
            }
            if (second != null && second.sleepCandidate) {
                first.linkSleepComponent(second);
                if (contact.normal.y > 0.65) {
                    supports.add(second, first);
                } else if (contact.normal.y < -0.65) {
                    supports.add(first, second);
                }
            } else if (contact.external == null && contact.second == null) {
                first.supported |= contact.normal.y > 0.65;
            } else {
                first.blocked = true;
            }
        }
        ArrayDeque<Body> queue = new ArrayDeque<>();
        for (Body body : bodies) {
            if (body.supported) {
                queue.add(body);
            }
        }
        while (!queue.isEmpty()) {
            for (int edge = queue.removeFirst().firstSupport; edge >= 0; edge = supports.next[edge]) {
                Body dependent = supports.targets[edge];
                if (!dependent.supported) {
                    dependent.supported = true;
                    queue.add(dependent);
                }
            }
        }
        for (Body body : bodies) {
            if (!body.sleepCandidate) {
                continue;
            }
            PhysicsPropEntity prop = body.prop;
            boolean valid = prop.isAlive() && prop.ropeMovable() && prop.usesRopeSolver()
                    && (!prop.isGlued() || (body.connection != null && !body.connection.broken));
            boolean supported = valid && body.supported && !body.blocked;
            boolean ready = prop.canSleepAfterMotion(supported, body.ropeExcess);
            body.sleepRoot().sleepReady &= supported && ready;
        }
        Map<Body, List<PhysicsPropEntity>> readyGroups = new LinkedHashMap<>();
        for (Body body : bodies) {
            if (body.sleepCandidate) {
                Body root = body.sleepRoot();
                if (root.sleepReady) {
                    readyGroups.computeIfAbsent(root, ignored -> new ArrayList<>()).add(body.prop);
                }
            }
        }
        for (List<PhysicsPropEntity> members : readyGroups.values()) {
            EntityGlueTickEvents.sleepGroup(level, members);
        }
    }

    private static final class SupportEdges {
        private final Body[] targets;
        private final int[] next;
        private int size;

        private SupportEdges(int capacity) {
            targets = new Body[capacity];
            next = new int[capacity];
        }

        private void add(Body source, Body dependent) {
            targets[size] = dependent;
            next[size] = source.firstSupport;
            source.firstSupport = size++;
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
                                      Map<PhysicsPropEntity, Body> bodies, @Nullable ContactGrid grid,
                                      ContactSet contacts) {
        if (grid != null) {
            for (int index = 0; index < dynamic.size(); index++) {
                if (grid.enabled[index]) {
                    grid.refresh(index);
                }
            }
        }
        for (int index = 0; index < dynamic.size(); index++) {
            Body body = dynamic.get(index);
            if (grid == null ? !body.prop.participatesInObbContact() : !grid.enabled[index]) {
                continue;
            }
            if (body.prop.isPhysicsSleeping()) {
                solveBodyPairs(dynamic, index, grid, contacts);
                continue;
            }
            body.refreshNeighborhood(level, bodies);
            for (OrientedBox block : body.blocks) {
                AABB blockBounds = block.bounds();
                if (body.bounds().intersects(blockBounds)) {
                    separate(body, null, null, blockBounds, block.parts(), contacts);
                }
            }
            solveBodyPairs(dynamic, index, grid, contacts);
            for (Entity other : body.neighbors) {
                if (other.isRemoved() || !body.bounds().intersects(other.getBoundingBox())) {
                    continue;
                }
                OrientedBox target = EntityContactBoxes.at(other);
                separate(body, null, other, other, target.parts(), contacts);
            }
            if (grid != null) {
                grid.refresh(index);
            }
        }
    }

    private static void solveBodyPairs(List<Body> dynamic, int index, @Nullable ContactGrid grid, ContactSet contacts) {
        Body body = dynamic.get(index);
        if (grid == null) {
            for (int otherIndex = index + 1; otherIndex < dynamic.size(); otherIndex++) {
                Body other = dynamic.get(otherIndex);
                if (other.prop.participatesInObbContact()) {
                    solveBodyPair(body, other, contacts);
                }
            }
            return;
        }

        grid.refresh(index);
        BitSet candidates = grid.candidates(index);
        for (int otherIndex = candidates.nextSetBit(index + 1); otherIndex >= 0;
                otherIndex = candidates.nextSetBit(otherIndex + 1)) {
            if (solveBodyPair(body, dynamic.get(otherIndex), contacts)) {
                grid.refresh(otherIndex);
                if (grid.refresh(index)) {
                    grid.candidates(index);
                }
            }
        }
    }

    private static boolean solveBodyPair(Body body, Body other, ContactSet contacts) {
        if ((body.prop.isPhysicsSleeping() && other.prop.isPhysicsSleeping())
                || !body.bounds().intersects(other.bounds())) {
            return false;
        }
        if (body.prop instanceof FlyingBasinEntity && other.prop instanceof FlyingBasinEntity) {
            OrientedBox first = body.shell();
            OrientedBox second = other.shell();
            Vec3 overlap = first.minimumTranslationVector(second);
            return overlap != null && resolveContact(body, other, null, other, first, second, 0, 0, overlap, contacts);
        }
        return separate(body, other, null, other, other.parts(), contacts);
    }

    private static boolean separate(Body body, @Nullable Body other, @Nullable Entity external,
                                    Object targetKey, List<OrientedBox> targets, ContactSet contacts) {
        Vec3 correction = null;
        OrientedBox ownPart = null;
        OrientedBox targetPart = null;
        int ownPartIndex = 0;
        int targetPartIndex = 0;
        List<OrientedBox> parts = body.parts();
        for (int partIndex = 0; partIndex < parts.size(); partIndex++) {
            OrientedBox part = parts.get(partIndex);
            AABB partBounds = part.bounds();
            for (int index = 0; index < targets.size(); index++) {
                OrientedBox target = targets.get(index);
                if (!partBounds.intersects(target.bounds())) {
                    continue;
                }
                Vec3 overlap = part.minimumTranslationVector(target);
                if (overlap != null && (correction == null || overlap.lengthSqr() > correction.lengthSqr())) {
                    correction = overlap;
                    ownPart = part;
                    targetPart = target;
                    ownPartIndex = partIndex;
                    targetPartIndex = index;
                }
            }
        }
        return correction != null && ownPart != null && targetPart != null
                && resolveContact(body, other, external, targetKey, ownPart, targetPart, ownPartIndex, targetPartIndex, correction, contacts);
    }

    private static boolean resolveContact(Body body, @Nullable Body other, @Nullable Entity external, Object targetKey,
                                          OrientedBox ownPart, OrientedBox targetPart, int ownPartIndex, int targetPartIndex,
                                          Vec3 correction, ContactSet contacts) {
        if (correction.lengthSqr() <= EPSILON * EPSILON
                || (external instanceof PhysicsPropEntity prop
                        && (prop.hasTopSupport(body.prop) || body.prop.defersToFreeLanding(prop, correction)))) {
            return false;
        }
        double penetration = correction.length();
        Vec3 normal = correction.scale(1.0 / penetration);
        if (body.prop.isPhysicsSleeping()) {
            body.prop.wakePhysics();
        }
        if (other != null && other.prop.isPhysicsSleeping()) {
            other.prop.wakePhysics();
        }
        if (external instanceof PhysicsPropEntity prop && prop.isPhysicsSleeping()) {
            prop.wakePhysics();
        }
        Vec3 ownPoint = ownPart.deepestContactPoint(normal);
        Vec3 targetPoint = targetPart.deepestContactPoint(normal.scale(-1.0));
        Vec3 ownArm = ownPoint.subtract(body.center);
        Vec3 otherArm = other == null ? Vec3.ZERO : targetPoint.subtract(other.center);
        double mass = effectiveMass(body, ownArm, other, otherArm, normal);
        double impulse = Math.min(penetration, MAX_CONTACT_CORRECTION) / mass;
        int faces = contactFace(ownPart, normal) * 6 + contactFace(targetPart, normal.scale(-1.0));
        contacts.add(body, other, external, targetKey, ownPartIndex, targetPartIndex, faces,
                ownArm, otherArm, targetPoint, normal);
        body.project(ownArm, normal.scale(impulse));
        if (other != null) {
            other.project(otherArm, normal.scale(-impulse));
            other.grounded |= normal.y < -0.65;
        }
        body.grounded |= normal.y > 0.65;
        return true;
    }

    private static int contactFace(OrientedBox part, Vec3 normal) {
        double alongX = normal.dot(part.axisX());
        double alongY = normal.dot(part.axisY());
        double alongZ = normal.dot(part.axisZ());
        if (Math.abs(alongX) >= Math.max(Math.abs(alongY), Math.abs(alongZ))) {
            return alongX < 0.0 ? 0 : 1;
        }
        if (Math.abs(alongY) >= Math.abs(alongZ)) {
            return alongY < 0.0 ? 2 : 3;
        }
        return alongZ < 0.0 ? 4 : 5;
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
        private @Nullable Entity unsampledAnchor;
        private Body sleepParent = this;
        private int firstSupport = -1;
        private double ropeExcess;
        private boolean sleepCandidate;
        private boolean sleepReady = true;
        private boolean supported;
        private boolean blocked;
        private @Nullable Rope connection;
        private final List<OrientedBox> blocks = new ArrayList<>();
        private List<Entity> neighbors = List.of();
        private final Map<PhysicsPropEntity, Double> sideContacts = new LinkedHashMap<>();
        private @Nullable AABB neighborhood;
        private final Vec3 pivot;
        private final Vec3 initialCenter;
        private final OrientedBox initialShell;
        private @Nullable List<OrientedBox> initialParts;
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
        private @Nullable OrientedBox cachedShell;
        private @Nullable AABB cachedBounds;

        private Body(PhysicsPropEntity prop) {
            this.prop = prop;
            pivot = new Vec3(0.0, EntityContactBoxes.pivotY(prop), 0.0);
            initialCenter = prop.position().add(pivot);
            center = initialCenter;
            rotation = new Quaternionf(EntityContactBoxes.rotation(prop, 1.0F));
            initialInverse = new Quaternionf(rotation).conjugate();
            initialShell = prop instanceof FlyingBasinEntity basin ? EntityContactBoxes.basinShell(basin) : EntityContactBoxes.at(prop);
            cachedShell = initialShell;
            Vec3 size = initialShell.halfExtents().scale(2.0);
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

        private Body sleepRoot() {
            Body node = this;
            while (node.sleepParent != node) {
                node.sleepParent = node.sleepParent.sleepParent;
                node = node.sleepParent;
            }
            return node;
        }

        private void linkSleepComponent(Body other) {
            sleepRoot().sleepParent = other.sleepRoot();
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
            if (!(prop instanceof FlyingBasinEntity)) {
                cachedParts = shell().parts();
                return cachedParts;
            }
            if (initialParts == null) {
                initialParts = EntityContactBoxes.at(prop).parts();
            }
            Quaternionf delta = new Quaternionf(rotation).mul(initialInverse);
            List<OrientedBox> transformed = new ArrayList<>(initialParts.size());
            for (OrientedBox part : initialParts) {
                transformed.add(transform(part, delta));
            }
            cachedParts = transformed;
            return transformed;
        }

        private OrientedBox transform(OrientedBox part, Quaternionf delta) {
            return new OrientedBox(center.add(rotate(delta, part.center().subtract(initialCenter))),
                    part.halfExtents(), rotate(delta, part.axisX()), rotate(delta, part.axisY()), rotate(delta, part.axisZ()));
        }

        private OrientedBox shell() {
            if (cachedShell == null) {
                cachedShell = transform(initialShell, new Quaternionf(rotation).mul(initialInverse));
            }
            return cachedShell;
        }

        private AABB bounds() {
            if (cachedBounds == null) {
                cachedBounds = shell().bounds();
            }
            return cachedBounds;
        }

        private void invalidateGeometry() {
            cachedShell = null;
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

    private static final class ContactGrid {
        private final List<Body> bodies;
        private final boolean[] enabled;
        private final CellRange[] ranges;
        private final Long2ObjectOpenHashMap<IntArrayList> cells = new Long2ObjectOpenHashMap<>();
        private final ArrayDeque<IntArrayList> spareBuckets = new ArrayDeque<>();
        private final BitSet candidates = new BitSet();

        private ContactGrid(List<Body> bodies) {
            this.bodies = bodies;
            enabled = new boolean[bodies.size()];
            ranges = new CellRange[bodies.size()];
            for (int index = 0; index < bodies.size(); index++) {
                enabled[index] = bodies.get(index).prop.participatesInObbContact();
                if (enabled[index]) {
                    ranges[index] = new CellRange();
                }
            }
        }

        private boolean refresh(int index) {
            CellRange range = ranges[index];
            AABB bounds = bodies.get(index).bounds();
            int minX = Mth.floor(bounds.minX);
            int minY = Mth.floor(bounds.minY);
            int minZ = Mth.floor(bounds.minZ);
            int maxX = Mth.floor(bounds.maxX);
            int maxY = Mth.floor(bounds.maxY);
            int maxZ = Mth.floor(bounds.maxZ);
            if (range.minX == minX && range.minY == minY && range.minZ == minZ
                    && range.maxX == maxX && range.maxY == maxY && range.maxZ == maxZ) {
                return false;
            }
            for (int cellX = range.minX; cellX <= range.maxX; cellX++) {
                for (int cellY = range.minY; cellY <= range.maxY; cellY++) {
                    for (int cellZ = range.minZ; cellZ <= range.maxZ; cellZ++) {
                        if (cellX >= minX && cellX <= maxX && cellY >= minY && cellY <= maxY
                                && cellZ >= minZ && cellZ <= maxZ) {
                            continue;
                        }
                        long key = BlockPos.asLong(cellX, cellY, cellZ);
                        IntArrayList bucket = cells.get(key);
                        bucket.rem(index);
                        if (bucket.isEmpty()) {
                            cells.remove(key);
                            spareBuckets.addLast(bucket);
                        }
                    }
                }
            }
            for (int cellX = minX; cellX <= maxX; cellX++) {
                for (int cellY = minY; cellY <= maxY; cellY++) {
                    for (int cellZ = minZ; cellZ <= maxZ; cellZ++) {
                        if (cellX >= range.minX && cellX <= range.maxX && cellY >= range.minY && cellY <= range.maxY
                                && cellZ >= range.minZ && cellZ <= range.maxZ) {
                            continue;
                        }
                        long key = BlockPos.asLong(cellX, cellY, cellZ);
                        IntArrayList bucket = cells.get(key);
                        if (bucket == null) {
                            bucket = spareBuckets.isEmpty() ? new IntArrayList() : spareBuckets.removeLast();
                            cells.put(key, bucket);
                        }
                        bucket.add(index);
                    }
                }
            }
            range.minX = minX;
            range.minY = minY;
            range.minZ = minZ;
            range.maxX = maxX;
            range.maxY = maxY;
            range.maxZ = maxZ;
            return true;
        }

        private BitSet candidates(int index) {
            candidates.clear();
            CellRange range = ranges[index];
            for (int cellX = range.minX; cellX <= range.maxX; cellX++) {
                for (int cellY = range.minY; cellY <= range.maxY; cellY++) {
                    for (int cellZ = range.minZ; cellZ <= range.maxZ; cellZ++) {
                        IntArrayList bucket = cells.get(BlockPos.asLong(cellX, cellY, cellZ));
                        for (int entry = 0; entry < bucket.size(); entry++) {
                            int otherIndex = bucket.getInt(entry);
                            if (otherIndex > index) {
                                candidates.set(otherIndex);
                            }
                        }
                    }
                }
            }
            return candidates;
        }
    }

    private static final class CellRange {
        private int minX = 1;
        private int minY = 1;
        private int minZ = 1;
        private int maxX;
        private int maxY;
        private int maxZ;
    }

    private static final class ContactSet {
        private static final double POINT_TOLERANCE_SQUARED = 0.025 * 0.025;
        private static final double MIN_NORMAL_DOT = 0.98;
        private final Map<ContactKey, Contact> byFeature = new HashMap<>();
        private final List<Contact> ordered = new ArrayList<>();
        private final ContactKey probe = new ContactKey();

        private void clear() {
            byFeature.clear();
            ordered.clear();
        }

        private void add(Body first, @Nullable Body second, @Nullable Entity external, Object target,
                         int ownPart, int targetPart, int faces, Vec3 firstArm, Vec3 secondArm,
                         Vec3 targetPoint, Vec3 normal) {
            probe.set(first, target, ownPart, targetPart, faces);
            Contact head = byFeature.get(probe);
            Vec3 firstLocal = rotate(new Quaternionf(first.rotation).conjugate(), firstArm);
            Vec3 secondLocal = second == null ? targetPoint
                    : rotate(new Quaternionf(second.rotation).conjugate(), secondArm);
            for (Contact contact = head; contact != null; contact = contact.nextFeature) {
                if (contact.referenceFirst.distanceToSqr(firstLocal) <= POINT_TOLERANCE_SQUARED
                        && contact.referenceSecond.distanceToSqr(secondLocal) <= POINT_TOLERANCE_SQUARED
                        && contact.referenceNormal.dot(normal) >= MIN_NORMAL_DOT) {
                    contact.update(firstLocal, secondLocal, targetPoint, normal);
                    return;
                }
            }

            Contact contact = new Contact(first, second, external, firstLocal, secondLocal, normal, head);
            contact.update(firstLocal, secondLocal, targetPoint, normal);
            if (head == null) {
                ContactKey key = new ContactKey();
                key.set(first, target, ownPart, targetPart, faces);
                byFeature.put(key, contact);
            } else {
                byFeature.replace(probe, contact);
            }
            ordered.add(contact);
        }
    }

    private static final class ContactKey {
        private Body first;
        private Object target;
        private int ownPart;
        private int targetPart;
        private int faces;

        private void set(Body first, Object target, int ownPart, int targetPart, int faces) {
            this.first = first;
            this.target = target;
            this.ownPart = ownPart;
            this.targetPart = targetPart;
            this.faces = faces;
        }

        @Override
        public int hashCode() {
            int hash = 31 * System.identityHashCode(first) + target.hashCode();
            hash = 31 * hash + ownPart;
            hash = 31 * hash + targetPart;
            return 31 * hash + faces;
        }

        @Override
        public boolean equals(Object object) {
            return object instanceof ContactKey key && first == key.first && target.equals(key.target)
                    && ownPart == key.ownPart && targetPart == key.targetPart && faces == key.faces;
        }
    }

    private static final class Contact {
        private final Body first;
        @Nullable
        private final Body second;
        @Nullable
        private final Entity external;
        @Nullable
        private final Contact nextFeature;
        private final Vec3 referenceFirst;
        private final Vec3 referenceSecond;
        private final Vec3 referenceNormal;
        private Vec3 firstLocalArm;
        private Vec3 secondLocalArm;
        private Vec3 targetPoint;
        private Vec3 normal;

        private Contact(Body first, @Nullable Body second, @Nullable Entity external,
                        Vec3 firstLocal, Vec3 secondLocal, Vec3 normal, @Nullable Contact nextFeature) {
            this.first = first;
            this.second = second;
            this.external = external;
            this.referenceFirst = firstLocal;
            this.referenceSecond = secondLocal;
            this.referenceNormal = normal;
            this.nextFeature = nextFeature;
        }

        private void update(Vec3 firstLocal, Vec3 secondLocal, Vec3 targetPoint, Vec3 normal) {
            this.firstLocalArm = firstLocal;
            this.secondLocalArm = secondLocal;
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
