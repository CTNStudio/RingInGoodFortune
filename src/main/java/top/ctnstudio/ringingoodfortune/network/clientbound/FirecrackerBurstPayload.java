package top.ctnstudio.ringingoodfortune.network.clientbound;

import net.minecraft.world.phys.Vec3;

public record FirecrackerBurstPayload(Vec3 position, Style style) {
	public FirecrackerBurstPayload(Vec3 position) {
		this(position, Style.STANDARD);
	}

	public FirecrackerBurstPayload(Vec3 position, Style style) {
		this.position = position;
		this.style = style == null ? Style.STANDARD : style;
	}

	public FirecrackerBurstPayload(double x, double y, double z) {
		this(new Vec3(x, y, z), Style.STANDARD);
	}

	public enum Style {
		STANDARD,
		WATER,
		MATCH,
		SNAP,
		STRING_POP,
		STRING_FINALE,
		TUBE_LAUNCH,
		LAUNCH;

		public static Style fromId(int id) {
			Style[] values = values();
			return id >= 0 && id < values.length ? values[id] : STANDARD;
		}
	}
}
