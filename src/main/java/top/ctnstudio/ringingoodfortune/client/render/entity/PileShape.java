package top.ctnstudio.ringingoodfortune.client.render.entity;

import top.ctnstudio.ringingoodfortune.common.gameplay.granular.GrainSculpture;
import top.ctnstudio.ringingoodfortune.client.granular.GrainConfig;
import top.ctnstudio.ringingoodfortune.client.render.granular.GrainBatch;

final class PileShape {
	static void sculpted(PileUv.Vertex out, GrainSculpture shape) {
		for (var part : shape.boxes()) {
			PileUv.box(out, part.east() - 8, part.up(), part.south() - 8, part.width(), part.height(), part.depth());
		}
	}

	static void draw(PileUv.Vertex out, int units, int mode) {
		int detail = GrainConfig.current().detail;
		if (mode == GrainBatch.WALL) {
			box(out, 0, -3.34f, 0, (float) Math.sqrt(units), 1);
		} else if (mode == GrainBatch.CLUMP || mode == GrainBatch.PACKED) {
			float side = (float) Math.cbrt(units);
			box(out, 0, 0, 0, side, side);
		} else if (mode == GrainBatch.BASIN) {
			box(out, 0, -2, 0, 10, units / 100f);
		} else if (mode == GrainBatch.LOOSE) {
			int layers = Math.min(detail, Math.max(1, (int) Math.cbrt(units) / 2));
			float width = (float) Math.cbrt(units * 3.0);
			float totalArea = 0;
			for (int index = 0; index < layers; index++) {
				float size = width * (1 - .7f * index / layers);
				totalArea += size * size;
			}
			float height = units / totalArea;
			for (int index = 0; index < layers; index++) {
				box(out, 0, height * index, 0, width * (1 - .7f * index / layers), height);
			}
		} else {
			int pieces = Math.min(detail, units);
			float size = (float) Math.cbrt((double) units / pieces);
			for (int index = 0; index < pieces; index++) {
				box(out, (index % 2 - .5f) * size, index * size * .48f, (index % 3 - 1) * size * .8f, size, size);
			}
		}
	}

	private static void box(PileUv.Vertex out, float east, float up, float south, float width, float height) {
		PileUv.box(out, east - width * .5f, up, south - width * .5f, width, height, width);
	}
}
