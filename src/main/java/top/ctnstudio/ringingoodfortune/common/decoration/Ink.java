package top.ctnstudio.ringingoodfortune.common.decoration;

import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.List;

public final class Ink {
	public static final int MAX_LENGTH = 15;
	public static final int MAX_TILE = 3800;
	public static final int MAX_DATA = MAX_LENGTH * (MAX_TILE + 1);
	private static final int ERASE = 1 << 20;
	private static final int START = 1 << 21;
	private static final int SCALE = 896;
	private static final int BORDER = 64;

	public static List<String> tiles(String data) {
		if (data.length() > MAX_DATA) return List.of();
		String[] tiles = data.split("\\.", MAX_LENGTH + 1);
		if (tiles.length > MAX_LENGTH) return List.of();
		for (String tile : tiles) {
			if (!valid(tile)) return List.of();
		}
		return List.of(tiles);
	}

	public static boolean valid(String tile) {
		if (tile.isEmpty()) return true;
		if (tile.length() > MAX_TILE || tile.length() % 4 != 0 || tile.indexOf('=') >= 0) return false;
		try {
			byte[] path = Base64.getDecoder().decode(tile);
			for (int offset = 0; offset < path.length; offset += 3) {
				if ((path[offset] & 0xC0) != 0) return false;
				if ((path[offset] & 0x20) == 0 && (offset == 0 || ((path[offset] ^ path[offset - 3]) & 0x10) != 0)) return false;
			}
			return true;
		} catch (IllegalArgumentException malformed) {
			return false;
		}
	}

	public static void visit(String tile, Visitor visitor) {
		byte[] data = Base64.getDecoder().decode(tile);
		for (int offset = 0; offset < data.length; offset += 3) {
			int point = (data[offset] & 255) << 16 | (data[offset + 1] & 255) << 8 | (data[offset + 2] & 255);
			visitor.accept(((point >> 10 & 1023) - BORDER) / (float) SCALE, ((point & 1023) - BORDER) / (float) SCALE,
					(point & START) != 0, (point & ERASE) != 0);
		}
	}

	public interface Visitor {
		void accept(float horizontal, float vertical, boolean start, boolean erase);
	}

	public static final class Stroke {
		private final ByteArrayOutputStream path = new ByteArrayOutputStream();
		private final boolean erase;
		private int last = -1;
		private boolean start = true;
		private int encodedSize;
		private String encoded;

		public Stroke(boolean erase) {
			this.erase = erase;
		}

		public void point(double horizontal, double vertical) {
			int column = (int) Math.round(horizontal * SCALE) + BORDER;
			int row = (int) Math.round(vertical * SCALE) + BORDER;
			if (column < 0 || row < 0 || column > 1023 || row > 1023) {
				start = true;
				return;
			}
			int position = column << 10 | row;
			if ((!start && position == last) || path.size() > MAX_TILE * 3 / 4) return;
			int command = position | (erase ? ERASE : 0) | (start ? START : 0);
			path.write(command >>> 16);
			path.write(command >>> 8);
			path.write(command);
			last = position;
			start = false;
		}

		public String appendTo(String tile) {
			if (path.size() == 0 || erase && tile.isEmpty()) return tile;
			if (tile.length() + path.size() / 3 * 4 > MAX_TILE) return null;
			if (encodedSize != path.size()) {
				encodedSize = path.size();
				encoded = Base64.getEncoder().encodeToString(path.toByteArray());
			}
			return tile + encoded;
		}
	}
}
