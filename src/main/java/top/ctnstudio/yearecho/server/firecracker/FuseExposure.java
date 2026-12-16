package top.ctnstudio.yearecho.server.firecracker;

import top.ctnstudio.yearecho.common.blockentity.firecracker.FuseWireBlockEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.server.level.ServerPlayer;
import top.ctnstudio.yearecho.common.gameplay.festival.FestivalProgress;
import top.ctnstudio.yearecho.common.blockentity.firecracker.FirecrackerBlockEntity;
import top.ctnstudio.yearecho.common.entity.firework.FireworkCarrierEntity;
import top.ctnstudio.yearecho.common.entity.projectile.firecracker.ThrownFirecracker;
import top.ctnstudio.yearecho.common.gameplay.firecracker.fuse.FuseState;
import top.ctnstudio.yearecho.common.item.firecracker.FirecrackerItem;
import top.ctnstudio.yearecho.common.item.firecracker.SparklerItem;
import top.ctnstudio.yearecho.registry.ModDataComponents;
import top.ctnstudio.yearecho.util.firecracker.FirecrackerWaterproof;
import top.ctnstudio.yearecho.util.server.firecracker.FuseStackUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import top.ctnstudio.yearecho.common.entity.granular.GranularPile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("deprecation")
public final class FuseExposure {
	private static final double CONTACT_EPSILON = 1.0E-6;
	private static final float WATER_CHANCE = 0.70F;
	private static final float SNOW_CHANCE = 0.30F;

	public static boolean tickStack(ServerLevel level, ItemStack stack, Vec3 point, @Nullable AABB contact) {
		return contact == null ? clearEnvironmentExposure(stack) : updateExposure(level, stack, point, contact, false) != null;
	}

	static @Nullable ItemStack exposedCopy(ServerLevel level, ItemStack stack, Vec3 point, AABB contact) {
		return updateExposure(level, stack, point, contact, true);
	}

	private static @Nullable ItemStack updateExposure(ServerLevel level, ItemStack stack, Vec3 point, AABB contact,
	                                                 boolean copyOnChange) {
		FuseState fuse = vulnerableFuse(stack);
		if (fuse == null) {
			return null;
		}
		float chance = exposure(level, point, contact);
		boolean exposed = chance > 0.0F;
		if (exposed == fuse.wasEnvironmentExposed()) {
			return null;
		}
		ItemStack updated = copyOnChange ? stack.copy() : stack;
		if (exposed && roll(level, chance, point)) {
			if (stack.getItem() instanceof FirecrackerItem) weatherDud(level, fuse, point, chance);
			SparklerItem.extinguish(updated, FuseState.now(level));
		} else {
			updated.set(ModDataComponents.FUSE.get(), fuse.withEnvironmentExposed(exposed));
		}
		return updated;
	}

	public static boolean clearEnvironmentExposure(ItemStack stack) {
		FuseState fuse = FuseStackUtil.fuse(stack);
		if (fuse == null || !fuse.wasEnvironmentExposed()) {
			return false;
		}
		stack.set(ModDataComponents.FUSE.get(), fuse.withEnvironmentExposed(false));
		return true;
	}

	public static void tickThrown(ServerLevel level, ThrownFirecracker entity) {
		ItemStack original = entity.getItem();
		ItemStack updated = exposedCopy(level, original, entity.position(), entity.getBoundingBox());
		if (updated != null) {
			entity.setItem(updated);
		}
	}

	public static float exposure(ServerLevel level, Vec3 point, AABB contact) {
		BlockPos position = BlockPos.containing(point);
		BlockPos upper = BlockPos.containing(point.x, Math.max(point.y, contact.maxY - CONTACT_EPSILON), point.z);
		Biome.Precipitation lowerWeather = precipitationAt(level, position);
		Biome.Precipitation upperWeather = upper.equals(position) ? lowerWeather : precipitationAt(level, upper);
		if (lowerWeather == Biome.Precipitation.RAIN || upperWeather == Biome.Precipitation.RAIN) {
			return WATER_CHANCE;
		}
		boolean snow = lowerWeather == Biome.Precipitation.SNOW || upperWeather == Biome.Precipitation.SNOW;
		AABB probe = contact.inflate(CONTACT_EPSILON);
		for (BlockPos candidate : BlockPos.betweenClosed(BlockPos.containing(probe.minX, probe.minY, probe.minZ),
				BlockPos.containing(probe.maxX, probe.maxY, probe.maxZ))) {
			if (!level.hasChunkAt(candidate)) {
				continue;
			}
			FluidState fluid = level.getFluidState(candidate);
			if (fluid.is(FluidTags.WATER) && probe.intersects(new AABB(candidate.getX(), candidate.getY(),
					candidate.getZ(), candidate.getX() + 1, candidate.getY() + fluid.getHeight(level, candidate),
					candidate.getZ() + 1))) {
				return WATER_CHANCE;
			}
			BlockState block = level.getBlockState(candidate);
			if (block.is(Blocks.SNOW_BLOCK) || block.is(Blocks.POWDER_SNOW)) {
				snow = true;
			} else if (block.is(Blocks.SNOW)) {
				snow |= block.getShape(level, candidate).toAabbs().stream()
						.anyMatch(shape -> shape.move(candidate).intersects(probe));
			}
		}
		if (!snow) snow = !level.getEntitiesOfClass(GranularPile.class, probe, GranularPile::isSnow).isEmpty();
		return snow ? SNOW_CHANCE : 0.0F;
	}

	private static Biome.Precipitation precipitationAt(ServerLevel level, BlockPos pos) {
		if (!level.isRaining()
				|| !level.hasChunkAt(pos)
				|| !level.canSeeSky(pos)
				|| level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).getY() > pos.getY()) {
			return Biome.Precipitation.NONE;
		}
		return level.getBiome(pos).value().getPrecipitationAt(pos, level.getSeaLevel());
	}

	public static Vec3 handPoint(Player player, InteractionHand hand) {
		Vec3 forward = player.getViewVector(1.0F);
		Vec3 side = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
		boolean right = (player.getMainArm() == HumanoidArm.RIGHT) == (hand == InteractionHand.MAIN_HAND);
		return player.getEyePosition().add(forward.scale(0.65)).add(0.0, -0.35, 0.0)
				.add(side.scale(right ? 0.26 : -0.26));
	}

	public static boolean roll(ServerLevel level, float chance, Vec3 point) {
		if (level.getRandom().nextFloat() >= chance) {
			return false;
		}
		level.playSound(null, point.x, point.y, point.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 1.5F);
		return true;
	}

	public static void weatherDud(ServerLevel level, FuseState fuse, Vec3 point, float chance) {
		if (fuse.owner() == null) return;
		if (chance == SNOW_CHANCE || precipitationAt(level, BlockPos.containing(point)) != Biome.Precipitation.NONE) {
			FestivalProgress.trigger(level.getServer().getPlayerList().getPlayer(fuse.owner()), "rain_snow_dud");
		}
	}

	public static void splash(ServerLevel level, Entity bottle, Vec3 impact) {
		boolean extinguished = false;
		AABB area = bottle.getBoundingBox().move(impact.subtract(bottle.position())).inflate(4.0, 2.0, 4.0);
		for (Entity target : level.getEntities(bottle, area, entity -> entity.isAlive()
				&& (entity instanceof ItemEntity || entity instanceof ThrownFirecracker
				|| entity instanceof FireworkCarrierEntity || entity instanceof Player))) {
			if (target instanceof Player player) {
				if (player.isSpectator()) {
					continue;
				}
				for (InteractionHand hand : InteractionHand.values()) {
					Vec3 point = handPoint(player, hand);
					ItemStack stack = player.getItemInHand(hand);
					if (area.contains(point) && point.distanceToSqr(impact) < 16.0 && splashStack(level, stack, point)) {
						extinguished |= stack.getItem() instanceof FirecrackerItem;
						player.getInventory().setChanged();
						player.containerMenu.broadcastChanges();
					}
				}
			} else if (target.distanceToSqr(impact) < 16.0) {
				switch (target) {
					case ItemEntity item when vulnerableFuse(item.getItem()) != null -> {
						ItemStack updated = item.getItem().copy();
						if (splashStack(level, updated, item.position())) {
							extinguished |= updated.getItem() instanceof FirecrackerItem;
							item.setItem(updated);
						}
					}
					case ThrownFirecracker thrown when vulnerableFuse(thrown.getItem()) != null -> {
						ItemStack updated = thrown.getItem().copy();
						if (splashStack(level, updated, thrown.position())) {
							extinguished |= updated.getItem() instanceof FirecrackerItem;
							thrown.setItem(updated);
						}
					}
					case FireworkCarrierEntity firework -> firework.splashFuse(level, WATER_CHANCE);
					default -> {
					}
				}
			}
		}
		for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(area.minX, area.minY, area.minZ),
				BlockPos.containing(area.maxX, area.maxY, area.maxZ))) {
			if (Vec3.atCenterOf(pos).distanceToSqr(impact) >= 16.0 || !level.hasChunkAt(pos)) continue;
			var block = level.getBlockEntity(pos);
			if (block instanceof FirecrackerBlockEntity firecracker) {
				extinguished |= firecracker.splashFuse(level, WATER_CHANCE);
			} else if (block instanceof FuseWireBlockEntity wire && wire.isBurning()
					&& roll(level, WATER_CHANCE, Vec3.atCenterOf(pos))) {
				extinguished |= wire.extinguish(level);
			}
		}
		if (extinguished && bottle instanceof Projectile projectile && projectile.getOwner() instanceof ServerPlayer player) {
			FestivalProgress.trigger(player, "splash_water_extinguish");
		}
	}

	private static boolean splashStack(ServerLevel level, ItemStack stack, Vec3 point) {
		if (vulnerableFuse(stack) == null || !roll(level, WATER_CHANCE, point)) {
			return false;
		}
		SparklerItem.extinguish(stack, FuseState.now(level));
		return true;
	}

	private static FuseState vulnerableFuse(ItemStack stack) {
		return (stack.getItem() instanceof FirecrackerItem || stack.getItem() instanceof SparklerItem)
				&& !FirecrackerWaterproof.isWaterproof(stack)
				? stack.get(ModDataComponents.FUSE.get()) : null;
	}
}
