package io.github.ctnstudio.ringingoodfortune.registry;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.entity.PlannedEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FestivalFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.RideableFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.SimpleFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.TwoStageFirecrackerEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsItemEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownSnapCracker;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntityTypes {
    public static final AABB FIRECRACKER_BOUNDS = body(2.0, 6.0, 2.0);
    public static final AABB MATCH_CRACKER_BOUNDS = body(4.0, 4.0, 10.0);
    public static final AABB FESTIVAL_FIREWORK_BOUNDS = body(6.0, 10.0, 6.0);
    public static final AABB TWO_STAGE_FIRECRACKER_BOUNDS = body(5.0, 11.5, 5.0);
    public static final AABB RIDEABLE_FIREWORK_BOUNDS = body(10.0, 15.0, 10.0);
    public static final AABB FIRECRACKER_STRING_BOUNDS = body(2.0, 16.0, 2.0);
    public static final AABB EXPLOSIVE_BAMBOO_BOUNDS = body(6.7, 12.0, 6.7);
    public static final AABB PHYSICS_ITEM_BOUNDS = body(5.0, 5.0, 5.0);
    public static final double BASIN_WIDTH = 12.0;
    public static final double BASIN_HEIGHT = 6.0;
    public static final double BUCKET_WIDTH = 10.0;
    public static final double BUCKET_HEIGHT = 11.0;
    public static final float BUCKET_SCALE = 0.85F;
    public static final double BUCKET_OFFSET_Z = 2.0 / 16.0;

    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, RingInGoodFortune.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<ThrownFirecracker>> THROWN_FIRECRACKER =
            ENTITIES.register("firecracker", id -> EntityType.Builder.<ThrownFirecracker>of(ThrownFirecracker::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(3)
                    .build(id.toString()));
    public static final DeferredHolder<EntityType<?>, EntityType<ThrownSnapCracker>> THROWN_SNAP_CRACKER =
            ENTITIES.register("thrown_snap_cracker", id -> EntityType.Builder.<ThrownSnapCracker>of(ThrownSnapCracker::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10)
                    .build(id.toString()));
    public static final DeferredHolder<EntityType<?>, EntityType<FestivalFireworkEntity>> FESTIVAL_FIREWORK =
            ENTITIES.register("festival_firework", id -> EntityType.Builder.<FestivalFireworkEntity>of(FestivalFireworkEntity::new, MobCategory.MISC)
                    .sized(0.4F, 0.65F).clientTrackingRange(8).updateInterval(1)
                    .build(id.toString()));
    public static final DeferredHolder<EntityType<?>, EntityType<TwoStageFirecrackerEntity>> TWO_STAGE_FIRECRACKER =
            ENTITIES.register("two_stage_firecracker", id -> EntityType.Builder.<TwoStageFirecrackerEntity>of(TwoStageFirecrackerEntity::new, MobCategory.MISC)
                    .sized(0.35F, 0.72F).clientTrackingRange(8).updateInterval(1)
                    .build(id.toString()));
    public static final DeferredHolder<EntityType<?>, EntityType<RideableFireworkEntity>> RIDEABLE_FIREWORK =
            ENTITIES.register("rideable_firework", id -> EntityType.Builder.<RideableFireworkEntity>of(RideableFireworkEntity::new, MobCategory.MISC)
                    .sized(0.65F, 0.95F).clientTrackingRange(10).updateInterval(1)
                    .build(id.toString()));
    public static final DeferredHolder<EntityType<?>, EntityType<FlyingBasinEntity>> FLYING_BASIN =
            ENTITIES.register("flying_basin", id -> EntityType.Builder.<FlyingBasinEntity>of(FlyingBasinEntity::new, MobCategory.MISC)
                    .sized(0.75F, 0.4F).clientTrackingRange(8).updateInterval(1)
                    .build(id.toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<SimpleFireworkEntity>> FIRECRACKER_STRING =
            registerSimpleFirework("firecracker_string", FIRECRACKER_STRING_BOUNDS);
    public static final DeferredHolder<EntityType<?>, EntityType<SimpleFireworkEntity>> EXPLOSIVE_BAMBOO =
            registerSimpleFirework("explosive_bamboo", EXPLOSIVE_BAMBOO_BOUNDS);
    public static final DeferredHolder<EntityType<?>, EntityType<PhysicsItemEntity>> PHYSICS_ITEM =
            ENTITIES.register("physics_item", id -> EntityType.Builder.<PhysicsItemEntity>of(PhysicsItemEntity::new, MobCategory.MISC)
                    .sized(0.32F, 0.32F).clientTrackingRange(6).updateInterval(1)
                    .build(id.toString()));
    public static final DeferredHolder<EntityType<?>, EntityType<PlannedEntity>> NIAN_BEAST =
            registerPlanned("nian_beast", 1.4F, 1.8F);
    public static final DeferredHolder<EntityType<?>, EntityType<PlannedEntity>> CAISHEN =
            registerPlanned("caishen", 0.6F, 1.8F);
    public static final DeferredHolder<EntityType<?>, EntityType<PlannedEntity>> FESTIVAL_CHILD =
            registerPlanned("festival_child", 0.4F, 0.95F);

    private ModEntityTypes() {}

    private static AABB body(double width, double height, double depth) {
        double halfWidth = width / 32.0;
        double halfDepth = depth / 32.0;
        return new AABB(-halfWidth, 0.0, -halfDepth, halfWidth, height / 16.0, halfDepth);
    }

    private static DeferredHolder<EntityType<?>, EntityType<PlannedEntity>> registerPlanned(
            String name, float width, float height) {
        return ENTITIES.register(name, id -> EntityType.Builder.<PlannedEntity>of(PlannedEntity::new, MobCategory.MISC)
                .sized(width, height).build(id.toString()));
    }

    private static DeferredHolder<EntityType<?>, EntityType<SimpleFireworkEntity>> registerSimpleFirework(String name, AABB bounds) {
        return ENTITIES.register(name, id -> EntityType.Builder.<SimpleFireworkEntity>of(SimpleFireworkEntity::new, MobCategory.MISC)
                .sized((float) Math.max(bounds.getXsize(), bounds.getZsize()), (float) bounds.getYsize())
                .clientTrackingRange(8).updateInterval(1)
                .build(id.toString()));
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
    }
}
