package top.ctnstudio.yearecho.network.clientbound;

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

	// Client debris radius in blocks and speed in blocks per tick.
	public enum Blast {
		DEFAULT(3, .42), SNAP(3, .43), MATCH(3.4, .48), STANDARD(3.75, .55), LARGE(3.75, 1.10);

		public final double radius, speed;

		Blast(double radius, double speed) {
			this.radius = radius;
			this.speed = speed;
		}
	}

	public enum Style {
		STANDARD,
		WATER,
		MATCH,
		SNAP,
		STRING_POP,
		STRING_FINALE,
		TUBE_LAUNCH,
		LAUNCH,
		PRIME,
		TWO_STAGE_PRIME,
		INSTANT,
		LARGE;

		public Blast blast() {
			return switch (this) {
				case SNAP, STRING_POP, STRING_FINALE -> Blast.SNAP;
				case MATCH -> Blast.MATCH;
				case STANDARD, INSTANT, WATER -> Blast.STANDARD;
				case LARGE -> Blast.LARGE;
				default -> Blast.DEFAULT;
			};
		}

		public boolean isPriming() {
			return this == PRIME || this == TWO_STAGE_PRIME;
		}

		public static Style fromId(int id) {
			Style[] values = values();
			return id >= 0 && id < values.length ? values[id] : STANDARD;
		}
	}
}
