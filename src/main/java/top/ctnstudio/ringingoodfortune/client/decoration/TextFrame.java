package top.ctnstudio.ringingoodfortune.client.decoration;

import top.ctnstudio.ringingoodfortune.common.decoration.Ink;

final class TextFrame {
	private static final int HANDLE_REACH = 6;
	final double centerX;
	final double centerY;
	final double radians;
	final int half;

	TextFrame(PixelCanvas canvas, double left, double top, double scale, int viewport) {
		var layer = canvas.layer();
		double ratio = scale / Ink.SIZE;
		centerX = left + layer.centerX * ratio;
		centerY = top + layer.centerY * ratio;
		radians = Math.toRadians(layer.rotation);
		double preferred = canvas.textExtent() * ratio * 0.5 + 5;
		half = (int) Math.round(Math.max(12, Math.min(preferred, (viewport - 16) / Math.sqrt(8))));
	}

	boolean corner(double mouseX, double mouseY) {
		double deltaX = mouseX - centerX;
		double deltaY = mouseY - centerY;
		double cosine = Math.cos(radians);
		double sine = Math.sin(radians);
		double localX = Math.abs(deltaX * cosine + deltaY * sine);
		double localY = Math.abs(deltaY * cosine - deltaX * sine);
		return Math.abs(localX - half) <= HANDLE_REACH && Math.abs(localY - half) <= HANDLE_REACH;
	}

	double angle(double mouseX, double mouseY) {
		return Math.toDegrees(Math.atan2(mouseY - centerY, mouseX - centerX));
	}
}
