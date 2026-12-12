package top.ctnstudio.ringingoodfortune.registry;

import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import top.ctnstudio.ringingoodfortune.common.entity.firework.FestivalFireworkEntity;
import top.ctnstudio.ringingoodfortune.common.entity.firework.RideableFireworkEntity;
import top.ctnstudio.ringingoodfortune.common.entity.firework.SimpleFireworkEntity;
import top.ctnstudio.ringingoodfortune.common.entity.firework.TwoStageFirecrackerEntity;
import top.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsItemEntity;
import top.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import top.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownSnapCracker;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntityTypes {
	public static final AABB BIG_FIRECRACKER_BOUNDS = body(6.0, 12.0, 6.0);
	public static final AABB FIREWORK_ROCKET_BOUNDS = body(5.0, 22.4, 5.0);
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

	public static final DeferredRegister<EntityType<?>> ENTITIES =
			DeferredRegister.create(Registries.ENTITY_TYPE, RingInGoodFortune.MOD_ID);

	public static final DeferredHolder<EntityType<?>, EntityType<ThrownFirecracker>> THROWN_FIRECRACKER = registerMiscEntity(
			"firecracker", ThrownFirecracker::new, 0.25F, 0.25F, 4, 3);
	public static final DeferredHolder<EntityType<?>, EntityType<ThrownFirecracker>> BIG_FIRECRACKERS = registerMiscEntity(
			"big_firecrackers", ThrownFirecracker::new, 0.375F, 0.75F, 8, 1);
	public static final DeferredHolder<EntityType<?>, EntityType<ThrownSnapCracker>> THROWN_SNAP_CRACKER = registerMiscEntity(
			"thrown_snap_cracker", ThrownSnapCracker::new, 0.25F, 0.25F, 4, 10);
	public static final DeferredHolder<EntityType<?>, EntityType<FestivalFireworkEntity>> FESTIVAL_FIREWORK = registerMiscEntity(
			"festival_firework", FestivalFireworkEntity::new, 0.4F, 0.65F, 8, 1);
	public static final DeferredHolder<EntityType<?>, EntityType<FestivalFireworkEntity>> FIREWORK_ROCKET = registerMiscEntity(
			"firework_rocket", FestivalFireworkEntity::new, 0.3125F, 1.4F, 8, 1);
	public static final DeferredHolder<EntityType<?>, EntityType<TwoStageFirecrackerEntity>> TWO_STAGE_FIRECRACKER = registerMiscEntity(
			"two_stage_firecracker", TwoStageFirecrackerEntity::new, 0.35F, 0.72F, 8, 1);
	public static final DeferredHolder<EntityType<?>, EntityType<RideableFireworkEntity>> RIDEABLE_FIREWORK = registerMiscEntity(
			"rideable_firework", RideableFireworkEntity::new, 0.65F, 0.95F, 10, 1);
	public static final DeferredHolder<EntityType<?>, EntityType<FlyingBasinEntity>> FLYING_BASIN = registerMiscEntity(
			"flying_basin", FlyingBasinEntity::new, 0.75F, 0.4F, 8, 1);

	public static final DeferredHolder<EntityType<?>, EntityType<SimpleFireworkEntity>> FIRECRACKER_STRING = registerSimpleFirework(
			"firecracker_string", FIRECRACKER_STRING_BOUNDS);
	public static final DeferredHolder<EntityType<?>, EntityType<SimpleFireworkEntity>> EXPLOSIVE_BAMBOO = registerSimpleFirework(
			"explosive_bamboo", EXPLOSIVE_BAMBOO_BOUNDS);
	public static final DeferredHolder<EntityType<?>, EntityType<PhysicsItemEntity>> PHYSICS_ITEM = registerMiscEntity(
			"physics_item", PhysicsItemEntity::new, 0.32F, 0.32F, 6, 1);

	private static AABB body(double width, double height, double depth) {
		double halfWidth = width / 32.0;
		double halfDepth = depth / 32.0;
		return new AABB(-halfWidth, 0.0, -halfDepth, halfWidth, height / 16.0, halfDepth);
	}

	private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> registerMiscEntity(
			String name, EntityType.EntityFactory<T> factory, float width, float height,
			int trackingRange, int updateInterval) {
		return ENTITIES.register(name, id -> EntityType.Builder.of(factory, MobCategory.MISC)
				.sized(width, height).clientTrackingRange(trackingRange).updateInterval(updateInterval)
				.build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
	}

	private static DeferredHolder<EntityType<?>, EntityType<SimpleFireworkEntity>> registerSimpleFirework(
			String name, AABB bounds) {
		return registerMiscEntity(name, SimpleFireworkEntity::new,
				(float) Math.max(bounds.getXsize(), bounds.getZsize()), (float) bounds.getYsize(), 8, 1);
	}
}
