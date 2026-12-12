package top.ctnstudio.ringingoodfortune.network.clientbound;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public record TwoStageBurstPayload(
		Vec3 position,
		boolean aerial,
		List<CompoundTag> explosions) {
	public TwoStageBurstPayload(Vec3 position, boolean aerial) {
		this(position, aerial, List.of());
	}

	public TwoStageBurstPayload(Vec3 position, boolean aerial, List<CompoundTag> explosions) {
		this.position = position;
		this.aerial = aerial;
		this.explosions = explosions == null ? List.of() : List.copyOf(explosions);
	}
}
