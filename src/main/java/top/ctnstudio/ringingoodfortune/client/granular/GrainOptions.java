package top.ctnstudio.ringingoodfortune.client.granular;

public final class GrainOptions {
	public static final int MAX_BUDGET = 4194304;
	public static final int MAX_RANGE = 128;
	public static final GrainOptions DEFAULT = new GrainOptions(4, true, 0, 0, true);
	public final int detail;
	public final boolean gpu;
	public final int budget;
	public final int range;
	public final boolean adaptive;

	public GrainOptions(int detail, boolean gpu, int budget, int range, boolean adaptive) {
		this.detail = Math.max(1, Math.min(8, detail));
		this.gpu = gpu;
		this.budget = Math.max(0, Math.min(MAX_BUDGET, budget));
		this.range = Math.max(0, Math.min(MAX_RANGE, range));
		this.adaptive = adaptive;
	}

	public boolean enabled() { return gpu && detail > 1; }

	public int limit() {
		if (budget != 0) return budget;
		return detail == 8 ? 1572864 : 8192 << detail;
	}

	public int distance() { return range == 0 ? 8 * detail : range; }
}
