package top.ctnstudio.yearecho.client.render.granular;

import net.minecraft.client.renderer.texture.TextureAtlas;
import com.mojang.blaze3d.opengl.GlTexture;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import com.mojang.logging.LogUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Vector3f;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.ctnstudio.yearecho.client.effect.firecracker.PaperDebris;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainMessage;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainClear;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainTool;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainSync;
import top.ctnstudio.yearecho.common.gameplay.granular.SweepPath;
import top.ctnstudio.yearecho.registry.ModItems;
import top.ctnstudio.yearecho.network.clientbound.FirecrackerBurstPayload.Blast;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.slf4j.Logger;
import top.ctnstudio.yearecho.client.granular.GrainConfig;

import java.io.IOException;
import java.lang.reflect.Method;

public final class GranularPass {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final float[] MATRIX = new float[16];
	private static GrainBatch batch;
	private static GrainWorld world;
	private static ClientLevel level;
	private static GrainFallback fallback;
	private static boolean failed;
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

	// Compile and dispatch during client loading, before the first world needs particles.
	public static void prepare() {
		var options = GrainConfig.current();
		if (failed || !options.enabled() || batch != null || !RenderSystem.isOnRenderThread()) return;
		try {
			if (GrainBatch.supported()) batch = GrainBatch.prepare(options.limit());
		} catch (IOException | RuntimeException | LinkageError problem) {
			failed = true;
			LOGGER.warn("Could not prepare grain simulation", problem);
		}
	}

	private static GrainWorld current(ClientLevel next) {
		if (level != next) {
			if (level != null) clear();
			level = next;
			world = new GrainWorld(next);
			fallback = new GrainFallback();
		}
		return world;
	}

	public static boolean inVessel(Vec3 position) { return world != null && world.tools.contains(position); }

	static ToolScene tools() { return world == null ? null : world.tools; }

	public static void snapshot(Level source, GrainSync message) {
		if (!(source instanceof ClientLevel client) || source != Minecraft.getInstance().level
				|| !source.dimension().identifier().equals(message.dimension())) return;
		var scene = current(client);
		if (message.kind() != GrainSync.CLEAR) {
			scene.archive.receive(message);
			return;
		}
		int mask = (int) message.key();
		scene.archive.cleared(message.namespace());
		scene.clear(mask, batch);
		fallback.clear(mask, scene.tools);
		if ((mask & GrainClear.PAPER) != 0) PaperDebris.clearLoose(scene.tools::contains);
	}

	public static void action(Level source, GrainMessage.Action action) {
		if (source instanceof ClientLevel client && source == Minecraft.getInstance().level) current(client).action(action);
	}

	public static void blast(Level source, Vec3 center, Blast blast) {
		if (source instanceof ClientLevel client && source == Minecraft.getInstance().level) {
			var impulse = GrainEnvironment.impulse(center, blast);
			current(client).tools.blast(impulse);
			fallback.blast(impulse);
		}
	}

	public static boolean captureHand(Player player, ItemStack stack, HumanoidArm arm, PoseStack poses) {
		if (!worldHeld(player, stack)) return false;
		Minecraft client = Minecraft.getInstance();
		if (client.level == null || player.level() != client.level) return false;
		if (player == client.getCameraEntity() && client.options.getCameraType().isFirstPerson()) return false;
		// ItemInHandLayer has already applied the arm animation, the slim-arm offset and the grip translation.
		Vector3f offset = poses.last().pose().getTranslation(new Vector3f());
		Vec3 hand = client.gameRenderer.getMainCamera().position().add(offset.x, offset.y, offset.z);
		if (player.distanceToSqr(hand) > 9) return false;
		current(client.level).tools.grip(player.getId(), arm, hand);
		return true;
	}

	public static SweepPath stroke(Player player) {
		var stroke = world == null ? null : world.tools.stroke(player.getId());
		return stroke == null ? null : stroke.path();
	}

	public static double strokePhase(Player player, float partial) {
		var stroke = world == null ? null : world.tools.stroke(player.getId());
		return stroke == null ? -1 : stroke.phase(player.level().getGameTime() + partial);
	}

	public static boolean worldHeld(Player player, ItemStack stack) {
		return GrainTool.vessel(stack)
				|| stack.is(ModItems.GRAIN_SHOVEL.get()) && player.isUsingItem() && player.getUseItem().is(ModItems.GRAIN_SHOVEL.get())
				|| stack.is(ModItems.BROOM.get()) && world != null && world.tools.sweeping(player.getId());
	}

	public static void submit(SubmitCustomGeometryEvent event) {
		var client = Minecraft.getInstance();
		if (client.level == null || client.player == null) return;
		current(client.level);
		var camera = event.getLevelRenderState().cameraRenderState;
		Vec3 eye = camera.pos;
		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(true);
		var buffers = event.getSubmitNodeCollector();
		var poses = event.getPoseStack();
		var view = new Matrix4f(camera.projectionMatrix).mul(camera.viewRotationMatrix);
		world.tools.update(level,partial,eye,poses,buffers);
		if (!world.tools.changes.isEmpty()) PaperDebris.transfer();
		world.archive.tick();
		world.archive.restoreTools(world.tools);
		fallback.render(level, world, eye, poses, buffers, partial, view, failed || !GrainConfig.current().enabled() || compatible);
	}

	private static boolean compatible;

	public static void finish(RenderLevelStageEvent.AfterOpaqueFeatures event) {
		var client = Minecraft.getInstance();
		if (level == null || client.level != level || !RenderSystem.isOnRenderThread()) return;
		var camera = event.getLevelRenderState().cameraRenderState;
		var eye = camera.pos;
		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(true);
		var view = new Matrix4f(camera.projectionMatrix).mul(camera.viewRotationMatrix);
		var options = GrainConfig.current();
		long now = System.nanoTime();
		float elapsed = client.isPaused() || lastFrame == 0 ? 0 : Math.min(.075f,(now-lastFrame)*1e-9f);
		lastFrame = now;
		try {
			compatible = shaderPackActive();
			boolean compute = options.enabled() && !failed && !compatible;
			if (!compute && batch != null) {
				world.fallback(batch, fallback);
				batch.close();
				batch = null;
			}
			if (compute && (batch != null || !world.pending().isEmpty())) {
				if (batch == null) {
					if (!GrainBatch.supported()) throw new IllegalStateException("OpenGL compute unavailable");
					batch = new GrainBatch(options.limit());
					LOGGER.info("World grain simulation active, limit {}",batch.hardwareLimit());
				}
				float stepSeconds = world.submit(batch,eye,options,partial,elapsed,view);
				if (batch.size() > 0) {
					var scene = client.getMainRenderTarget();
					if (!(scene.getColorTexture() instanceof GlTexture color) || !(scene.getDepthTexture() instanceof GlTexture depth)
							|| !(client.getAtlasManager().getAtlasOrThrow(TextureAtlas.LOCATION_BLOCKS).getTexture() instanceof GlTexture atlas)) {
						throw new IllegalStateException("OpenGL grain targets unavailable");
					}
					view.get(MATRIX);
					if (client.gameRenderer.levelLightmap().texture() instanceof GlTexture light) batch.lightmap(light.glId());
					batch.render(MATRIX, atlas.glId(), stepSeconds, color.glId(), depth.glId(), scene.width, scene.height, world.visible());
					if (batch.advanced()) world.tools.consumeBlasts();
				} else world.tools.consumeBlasts();
			}
		} catch (IOException | RuntimeException | ReflectiveOperationException | LinkageError problem) {
			failed = true;
			LOGGER.warn("World grain GPU pass failed, using client particle fallback",problem);
			if (batch != null) batch.close();
			batch = null;
		}
		if (batch == null) world.tools.consumeBlasts();
		world.observe(fallback, batch != null && !failed);
	}

	public static void clear() {
		lastFrame = 0;
		level = null;
		world = null;
		fallback = null;
		failed = false;
		if (batch != null) {
			var closing = batch;
			if (RenderSystem.isOnRenderThread()) closing.close();
			else Minecraft.getInstance().execute(closing::close);
			batch = null;
		}
	}
}
