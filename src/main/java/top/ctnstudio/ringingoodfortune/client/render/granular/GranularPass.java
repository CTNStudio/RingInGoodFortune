package top.ctnstudio.ringingoodfortune.client.render.granular;

import com.mojang.logging.LogUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.opengl.GlTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.slf4j.Logger;
import top.ctnstudio.ringingoodfortune.client.granular.GrainConfig;
import top.ctnstudio.ringingoodfortune.client.granular.GrainOptions;

import java.io.IOException;
import java.lang.reflect.Method;

public final class GranularPass {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static GrainOptions options = GrainOptions.DEFAULT;
	private static int budget = options.limit(), slowFrames, fastFrames;
	private static final float[] MATRIX = new float[16];
	private static GrainBatch batch;
	private static boolean failed, requested, ready;
	private static Object world;
	private static long lastFrame;
	private static Method shaders;
	private static Object iris;
	private static boolean checked;

	private static boolean shaderPackActive() throws ReflectiveOperationException {
		if (!checked) {
			checked = true;
			for (String name : new String[]{"net.irisshaders.iris.api.v0.IrisApi", "net.coderbot.iris.api.v0.IrisApi"}) {
				try {
					Class<?> type = Class.forName(name);
					iris = type.getMethod("getInstance").invoke(null);
					shaders = type.getMethod("isShaderPackInUse");
					break;
				} catch (ClassNotFoundException absent) {
					continue;
				}
			}
		}
		return shaders != null && Boolean.TRUE.equals(shaders.invoke(iris));
	}

	public static boolean enqueue(int id, int units, int mode, Vec3 relative, Quaternionf orientation,
	                              TextureAtlasSprite sprite, int light, boolean snow) {
		if (options != GrainConfig.current() || !options.enabled() || failed
				|| relative.lengthSqr() > options.distance() * options.distance()) return false;
		requested = true;
		if (!ready || batch == null || Minecraft.getInstance().level != world || units > budget - batch.size()) return false;
		float shade = .25f + .75f * Math.max(light & 255, light >>> 16 & 255) / 240f;
		return batch.add(id, units, mode, (float) relative.x, (float) relative.y, (float) relative.z,
				orientation.x, orientation.y, orientation.z, orientation.w, sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1(), shade, snow);
	}

	public static void finish(RenderLevelStageEvent.AfterOpaqueFeatures event) {
		if (!RenderSystem.isOnRenderThread()) return;
		GrainOptions updated = GrainConfig.current();
		if (options != updated) {
			options = updated;
			clear();
			requested = failed = false;
		}
		if (!options.enabled() || failed) return;
		var client = Minecraft.getInstance();
		if (world != client.level) {
			clear();
			world = client.level;
		}
		if (!requested || world == null) {
			if (batch != null) batch.reset();
			ready = false;
			return;
		}
		requested = false;
		try {
			if (shaderPackActive()) {
				ready = false;
				if (batch != null) batch.reset();
				return;
			}
			var scene = client.getMainRenderTarget();
			if (!(scene.getColorTexture() instanceof GlTexture color) || !(scene.getDepthTexture() instanceof GlTexture depth)
					|| !(client.getAtlasManager().getAtlasOrThrow(TextureAtlas.LOCATION_BLOCKS).getTexture() instanceof GlTexture atlas)) {
				ready = false;
				return;
			}
			var camera = event.getLevelRenderState().cameraRenderState;
			new Matrix4f(camera.projectionMatrix).mul(camera.viewRotationMatrix).get(MATRIX);
			if (batch == null) {
				if (!GrainBatch.supported()) { failed = true; return; }
				batch = new GrainBatch(options.limit(), Math.min(8192, 128 << (options.detail - 1)));
				LOGGER.info("Granular GPU active: budget={}, range={}", options.limit(), options.distance());
			}
			long now = System.nanoTime();
			float elapsed = client.isPaused() || lastFrame == 0 ? 0 : (now - lastFrame) * 1e-9f;
			if (options.adaptive && elapsed > 0 && elapsed < .25f) {
				slowFrames = elapsed > .025f ? slowFrames + 1 : Math.max(0, slowFrames - 1);
				fastFrames = elapsed < .019f ? fastFrames + 1 : 0;
				if (slowFrames >= 8) {
					budget = Math.min(options.limit(), Math.max(4096, budget / 2));
					slowFrames = 0;
				} else if (fastFrames >= 90) {
					budget = Math.min(options.limit(), budget + Math.max(4096, budget / 4));
					fastFrames = 0;
				}
			}
			lastFrame = now;
			batch.render(MATRIX, atlas.glId(), elapsed, color.glId(), depth.glId(), scene.width, scene.height);
			ready = true;
		} catch (IOException | RuntimeException | ReflectiveOperationException | LinkageError problem) {
			failed = true;
			LOGGER.warn("Granular GPU disabled, using merged models", problem);
			clear();
		}
	}

	public static void clear() {
		lastFrame = 0;
		budget = options.limit();
		slowFrames = fastFrames = 0;
		ready = false;
		world = null;
		if (batch != null && RenderSystem.isOnRenderThread()) {
			batch.close();
			batch = null;
		}
	}
}
