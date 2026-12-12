package top.ctnstudio.ringingoodfortune.network.clientbound;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public record FireworkBurstPayload(
		Vec3 position,
		boolean large,
		List<CompoundTag> explosions) {
	public FireworkBurstPayload(Vec3 position, boolean large) {
		this(position, large, List.of());
	}

	public FireworkBurstPayload(Vec3 position, boolean large, List<CompoundTag> explosions) {
		this.position = position;
		this.large = large;
		this.explosions = explosions == null ? List.of() : List.copyOf(explosions);
	}
}
