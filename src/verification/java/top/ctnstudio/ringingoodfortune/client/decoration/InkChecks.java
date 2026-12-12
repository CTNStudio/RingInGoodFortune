package top.ctnstudio.ringingoodfortune.client.decoration;

import top.ctnstudio.ringingoodfortune.common.decoration.Ink;

import java.util.List;

public final class InkChecks {
	public static void run() {
		var line = new Ink.Stroke(false);
		line.point(0.1, 0.5);
		line.point(1.04, 0.5);
		String original = line.appendTo("");
		var erase = new Ink.Stroke(true);
		erase.point(0.5, 0.4);
		erase.point(0.5, 0.6);
		String edited = erase.appendTo(original);
		var before = InkTextures.raster(original);
		var after = InkTextures.raster(edited);
		check(before.getRGB(128, 128) == 0xFF000000, "Pencil color");
		check(after.getRGB(128, 128) == 0 && after.getRGB(64, 128) == 0xFF000000, "Eraser should only clear its path");
		check(after.getRGB(255, 128) == 0xFF000000, "Missing ink at seam");
		check(Ink.tiles("." + edited + ".").equals(List.of("", edited, "")), "Blank end tiles lost");
		check(Ink.tiles(".".repeat(15)).isEmpty(), "Oversized artwork accepted");
		check(!Ink.valid("!!!!") && !Ink.valid("AAAA") && !Ink.valid("a".repeat(Ink.MAX_TILE + 1)), "Malformed ink accepted");
		var dot = new Ink.Stroke(false);
		dot.point(0.5, 0.5);
		check(InkTextures.raster(dot.appendTo("")).getRGB(128, 128) == 0xFF000000, "Single-click dot missing");
	}

	private static void check(boolean result, String message) {
		if (!result) throw new AssertionError(message);
	}
}
