package top.ctnstudio.ringingoodfortune.common.gameplay.granular;

import java.util.ArrayList;
import java.util.Base64;
import java.util.BitSet;
import java.util.List;

public final class GrainSculpture {
	public static final int SIDE = 16;
	private final BitSet cells;
	private final int total;
	private List<Box> mesh;

	public record Box(int east, int up, int south, int width, int height, int depth) {}

	private GrainSculpture(BitSet cells, int total) {
		this.cells = cells;
		this.total = total;
	}

	public static GrainSculpture solid(int units) {
		if (units < 1 || units > 4096) throw new IllegalArgumentException("Invalid volume");
		BitSet cells = new BitSet(4096);
		cells.set(0, units);
		return new GrainSculpture(cells, units);
	}

	public static GrainSculpture decode(String value, int units) {
		if (value.isEmpty() || value.length() > 684 || units < 1 || units > 4096) return null;
		try {
			BitSet cells = BitSet.valueOf(Base64.getDecoder().decode(value));
			if (cells.isEmpty() || cells.length() > 4096 || cells.cardinality() > units) return null;
			return new GrainSculpture(cells, units);
		} catch (IllegalArgumentException invalid) {
			return null;
		}
	}

	public int reserve() { return total - cells.cardinality(); }
	public String encode() { return Base64.getEncoder().encodeToString(cells.toByteArray()); }

	public GrainSculpture edit(double east, double up, double south, double dx, double dy, double dz, boolean fill) {
		int occupied = cells.cardinality();
		if (fill ? occupied >= total : occupied <= 1) return this;
		double[] start = {east, up, south}, ray = {dx, dy, dz};
		double enter = 0, exit = 1;
		for (int axis = 0; axis < 3; axis++) {
			if (!Double.isFinite(start[axis]) || !Double.isFinite(ray[axis])) return this;
			if (Math.abs(ray[axis]) < 1e-10) {
				if (start[axis] < 0 || start[axis] >= SIDE) return this;
				continue;
			}
			double first = -start[axis] / ray[axis], last = (SIDE - start[axis]) / ray[axis];
			enter = Math.max(enter, Math.min(first, last));
			exit = Math.min(exit, Math.max(first, last));
		}
		int target = -1;
		for (int pass = 0; pass < SIDE * 3 && enter + 1e-9 < exit; pass++) {
			double next = exit;
			int cell = 0;
			for (int axis = 0; axis < 3; axis++) {
				int coordinate = (int) Math.floor(start[axis] + (enter + 1e-9) * ray[axis]);
				if (coordinate < 0 || coordinate >= SIDE) return this;
				cell |= coordinate << (axis == 1 ? 8 : axis == 2 ? 4 : 0);
				if (Math.abs(ray[axis]) > 1e-10) {
					double edge = ray[axis] > 0 ? coordinate + 1 : coordinate;
					next = Math.min(next, (edge - start[axis]) / ray[axis]);
				}
			}
			if (cells.get(cell)) {
				if (!fill) target = cell;
				break;
			}
			if (fill) target = cell;
			enter = next;
		}
		if (target < 0) return this;
		BitSet updated = (BitSet) cells.clone();
		updated.set(target, fill);
		return new GrainSculpture(updated, total);
	}

	public List<Box> boxes() {
		if (mesh != null) return mesh;
		BitSet left = (BitSet) cells.clone();
		List<Box> result = new ArrayList<>();
		for (int index = left.nextSetBit(0); index >= 0; index = left.nextSetBit(index)) {
			int east = index & 15, south = index >> 4 & 15, up = index >> 8;
			int width = Math.min(16 - east, left.nextClearBit(index) - index);
			int depth = 1, height = 1;
			while (depth + south < 16 && left.nextClearBit(index + depth * 16) >= index + depth * 16 + width) depth++;
			layers: while (height + up < 16) {
				for (int row = 0; row < depth; row++) {
					int base = index + height * 256 + row * 16;
					if (left.nextClearBit(base) < base + width) break layers;
				}
				height++;
			}
			for (int layer = 0; layer < height; layer++) for (int row = 0; row < depth; row++) {
				int base = index + layer * 256 + row * 16;
				left.clear(base, base + width);
			}
			result.add(new Box(east, up, south, width, height, depth));
		}
		mesh = List.copyOf(result);
		return mesh;
	}
}
