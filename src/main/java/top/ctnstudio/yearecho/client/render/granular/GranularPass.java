package top.ctnstudio.yearecho.client.render.granular;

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
import top.ctnstudio.yearecho.client.granular.GrainConfig;
import top.ctnstudio.yearecho.client.granular.GrainOptions;
import top.ctnstudio.yearecho.common.entity.firecracker.FlyingBasinEntity;
import top.ctnstudio.yearecho.common.entity.granular.GranularPile;
import top.ctnstudio.yearecho.util.collision.EntityContactBoxes;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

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
	private static boolean checked, compatible;
	private static final Map<GranularPile, GrainEnvironment> environments = new WeakHashMap<>();
	private static final float[] samples = GrainEnvironment.buffer();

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
	                              TextureAtlasSprite sprite, int light, boolean snow, float partialTick) {
		if (options != GrainConfig.current() || !options.enabled() || failed
				|| relative.lengthSqr() > options.distance() * options.distance()) return false;
		requested = true;
		var client = Minecraft.getInstance();
		if (!ready || batch == null || client.level == null || client.level != world || units > budget - batch.size()
				|| !(client.level.getEntity(id) instanceof GranularPile pile)) return false;
		Vec3 eye = client.gameRenderer.getMainCamera().position();
		Vec3 origin = relative.add(eye);
		if (mode == GrainBatch.BASIN && client.level.getEntity(pile.basinId()) instanceof FlyingBasinEntity basin) {
			origin = EntityContactBoxes.localToWorldPosition(basin, EntityContactBoxes.localBodyCenter(basin), partialTick);
			relative = origin.subtract(eye);
		}
		Vec3 velocity = pile.visualVelocity();
		GrainEnvironment surroundings = environments.computeIfAbsent(pile, ignored -> new GrainEnvironment());
		int length = surroundings.write(samples, pile, origin, partialTick);
		float shade = .06f + .94f * Math.max(light & 255, light >>> 16 & 255) / 240f;
		boolean accepted = batch.add(id, units, mode, (float) relative.x, (float) relative.y, (float) relative.z,
				orientation.x, orientation.y, orientation.z, orientation.w, sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1(),
				shade, snow, origin.x, origin.y, origin.z, pile.motionRevision(), pile.sourceId(),
				(float) velocity.x, (float) velocity.y, (float) velocity.z, samples, length);
		return accepted && !compatible;
	}

	public static void finish(RenderLevelStageEvent.AfterOpaqueFeatures event) {
		if (!RenderSystem.isOnRenderThread()) return;
		GrainOptions updated = GrainConfig.current();
		if (options != updated) {
			options = updated;
			budget = options.limit();
			if (batch != null) batch.quality(budget, options.detail);
			requested = failed = false;
		}
		if (!options.enabled() || failed) return;
		var client = Minecraft.getInstance();
		if (world != client.level) {
			clear();
			world = client.level;
		}
		if (!requested || world == null) {
			lastFrame = 0;
			return;
		}
		requested = false;
		try {
			boolean wasCompatible = compatible;
			compatible = shaderPackActive();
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
			if (client.gameRenderer.levelLightmap().texture() instanceof GlTexture light) batch.lightmap(light.glId());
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
			batch.render(MATRIX, atlas.glId(), elapsed, color.glId(), depth.glId(), scene.width, scene.height, !wasCompatible);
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
		environments.clear();
		compatible = false;
		if (batch != null && RenderSystem.isOnRenderThread()) {
			batch.close();
			batch = null;
		}
	}
}
