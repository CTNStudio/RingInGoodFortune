package top.ctnstudio.ringingoodfortune.client.decoration;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.decoration.Ink;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.LinkedHashMap;
import java.util.Map;

final class InkTextures {
	private static final int SIZE = 256;
	private static final int CAPACITY = 96;
	private static final BasicStroke PEN = new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
	private static final BasicStroke ERASER = new BasicStroke(22, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
	private static final Map<String, ResourceLocation> PAPER = new LinkedHashMap<>();
	private static final Map<String, ResourceLocation> CACHE = new LinkedHashMap<>(CAPACITY, 0.75F, true);

	static ResourceLocation paper(String name) {
		return PAPER.computeIfAbsent(name, key -> RingInGoodFortune.identifier("textures/block/" + key + ".png"));
	}

	static ResourceLocation ink(String tile) {
		ResourceLocation existing = CACHE.get(tile);
		if (existing != null) return existing;
		var manager = Minecraft.getInstance().getTextureManager();
		ResourceLocation id;
		if (CACHE.size() >= CAPACITY) {
			var oldest = CACHE.keySet().iterator().next();
			id = CACHE.remove(oldest);
			manager.release(id);
		} else {
			id = RingInGoodFortune.identifier("ink/" + CACHE.size());
		}
		var image = raster(tile);
		int[] pixels = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
		var texture = new DynamicTexture(SIZE, SIZE, true);
		var nativeImage = texture.getPixels();
		for (int row = 0; row < SIZE; row++) {
			for (int column = 0; column < SIZE; column++) {
				nativeImage.setPixelRGBA(column, row, pixels[row * SIZE + column]);
			}
		}
		texture.upload();
		manager.register(id, texture);
		CACHE.put(tile, id);
		return id;
	}

	static BufferedImage raster(String tile) {
		var image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		try {
			graphics.setColor(Color.BLACK);
			graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			Path2D.Float path = new Path2D.Float();
			Ink.visit(tile, (horizontal, vertical, start, erase) -> {
				if (start) {
					graphics.draw(path);
					path.reset();
					graphics.setComposite(erase ? AlphaComposite.Clear : AlphaComposite.SrcOver);
					graphics.setStroke(erase ? ERASER : PEN);
					path.moveTo(horizontal * SIZE, vertical * SIZE);
				}
				path.lineTo(horizontal * SIZE, vertical * SIZE);
			});
			graphics.draw(path);
		} finally {
			graphics.dispose();
		}
		return image;
	}
}
