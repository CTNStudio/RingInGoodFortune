package top.ctnstudio.ringingoodfortune.client.render.granular;

import org.lwjgl.opengl.GL;
import org.lwjgl.system.MemoryUtil;

import java.io.IOException;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.IntBuffer;
import java.util.Arrays;

import static org.lwjgl.opengl.GL43C.*;

public final class GrainBatch implements AutoCloseable {
	public static final int LOOSE = 0, AIR = 1, BASIN = 2, PACKED = 3, WALL = 4, CLUMP = 5;
	private static final int STRIDE = 20;
	private static final int[] MOUND_WIDTH = new int[4097];
	static {
		for (int units = 1; units < MOUND_WIDTH.length; units++) MOUND_WIDTH[units] = (int) Math.ceil(Math.cbrt(units * 6.0));
	}
	private static final int MAX_GROUPS = 60000;
	private static final int[] FACES = {0,2,3,0,3,1,4,5,7,4,7,6,0,4,6,0,6,2,1,3,7,1,7,5,0,1,5,0,5,4,2,6,7,2,7,3};
	private static final int[] EMPTY_GRID = new int[8192];
	private final int[] buffers = new int[6];
	private final int[] oldBuffers = new int[5];
	private final long[] offsets = new long[5], sizes = new long[5];
	private final int rigidLimit;
	private int contacts, rigidCount, lastRigidCount;
	private boolean initializeContacts = true;
	private final int limit;
	private IntBuffer work;
	private FloatBuffer groups;
	private int compute, draw, vao, sampler, target;
	private int matrixUniform, deltaUniform;
	private int capacity, count, tasks, groupCount, read = 2, write = 3;
	private Ranges previous = new Ranges(), current = new Ranges();

	private static final class Ranges {
		private final int[] ids = new int[1 << 17];
		private final long[] spans = new long[ids.length];
		private final int[] generations = new int[ids.length];
		private int generation = 1;

		int slot(int id) {
			int index = (id ^ (id >>> 17) * 0x9e3779b9) & (ids.length - 1);
			while (generations[index] == generation && ids[index] != id) index = (index + 1) & (ids.length - 1);
			return index;
		}

		long get(int id) {
			int index = slot(id);
			return generations[index] == generation ? spans[index] : 0;
		}

		boolean insert(int id, long span) {
			int index = slot(id);
			if (generations[index] == generation) return false;
			ids[index] = id;
			spans[index] = span;
			generations[index] = generation;
			return true;
		}

		void clear() {
			if (++generation == 0) {
				Arrays.fill(generations, 0);
				generation = 1;
			}
		}
	}

	public static boolean supported() {
		return GL.getCapabilities().OpenGL43 && glGetInteger(GL_MAX_COMPUTE_SHADER_STORAGE_BLOCKS) >= 5
				&& glGetInteger(GL_MAX_VERTEX_SHADER_STORAGE_BLOCKS) >= 3;
	}

	public GrainBatch(int budget) throws IOException {
		this(budget, 4096);
	}

	public GrainBatch(int budget, int rigidBudget) throws IOException {
		rigidLimit = Math.min(8192, Math.max(0, rigidBudget));
		if (!supported()) throw new IllegalStateException("Missing GL 4.3 compute or vertex SSBO support");
		limit = (int) Math.min(Math.min(Math.max(0, budget), 4_194_304), glGetInteger64(GL_MAX_SHADER_STORAGE_BLOCK_SIZE) / 32);
		int oldVao = glGetInteger(GL_VERTEX_ARRAY_BINDING);
		try {
			compute = program("motion.comp");
			contacts = program("contacts.comp");
			draw = program("cube.vert", "cube.frag");
			matrixUniform = glGetUniformLocation(draw, "viewProjection");
			deltaUniform = glGetUniformLocation(compute, "delta");
			groups = MemoryUtil.memAllocFloat(STRIDE * Math.min(limit, MAX_GROUPS));
			work = MemoryUtil.memAllocInt(Math.min(65535, limit));
			glGenBuffers(buffers);
			vao = glGenVertexArrays();
			glBindVertexArray(vao);
			glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, buffers[4]);
			glBufferData(GL_ELEMENT_ARRAY_BUFFER, FACES, GL_STATIC_DRAW);
			sampler = glGenSamplers();
			glSamplerParameteri(sampler, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
			glSamplerParameteri(sampler, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
			target = glGenFramebuffers();
		} catch (IOException | RuntimeException failure) {
			close();
			throw failure;
		} finally {
			glBindVertexArray(oldVao);
		}
	}

	private static int program(String... files) throws IOException {
		int program = glCreateProgram();
		try {
			for (String name : files) {
				int type = name.endsWith("comp") ? GL_COMPUTE_SHADER : name.endsWith("vert") ? GL_VERTEX_SHADER : GL_FRAGMENT_SHADER;
				try (var stream = GrainBatch.class.getResourceAsStream("/assets/ring_in_good_fortune/shaders/granular/" + name)) {
					if (stream == null) throw new IOException("Missing " + name);
					int shader = glCreateShader(type);
					try {
						glShaderSource(shader, new String(stream.readAllBytes(), StandardCharsets.UTF_8));
						glCompileShader(shader);
						if (glGetShaderi(shader, GL_COMPILE_STATUS) == 0) throw new IOException(name + glGetShaderInfoLog(shader));
						glAttachShader(program, shader);
					} finally {
						glDeleteShader(shader);
					}
				}
			}
			glLinkProgram(program);
			if (glGetProgrami(program, GL_LINK_STATUS) == 0) throw new IOException(glGetProgramInfoLog(program));
			return program;
		} catch (IOException | RuntimeException failure) {
			glDeleteProgram(program);
			throw failure;
		}
	}

	public boolean add(int id, int units, int mode, float east, float up, float south,
	                   float qx, float qy, float qz, float qw, float u0, float v0, float u1, float v1,
	                   float light, boolean snow) {
		if (units < 1 || units > 4096 || units > limit - count || groupCount >= MAX_GROUPS) return false;
		if (work.remaining() < (units + 127) / 128) return false;
		if (!current.insert(id, ((long) count << 32) | units)) return true;
		long last = previous.get(id);
		groups.put(east).put(up).put(south).put(mode);
		groups.put(qx).put(qy).put(qz).put(qw);
		groups.put(u0).put(v0).put(u1).put(v1);
		groups.put(count).put(units).put(last >>> 32).put((int) last);
		groups.put(light).put(snow ? 1 : 0).put(id & 0xffffff).put(mode == AIR ? rigidCount : MOUND_WIDTH[units]);
		if (mode == AIR) rigidCount = Math.min(rigidLimit, rigidCount + units);
		for (int base = 0; base < units; base += 128) work.put((groupCount << 12) | base);
		tasks = work.position();
		count += units;
		groupCount++;
		return true;
	}

	private void allocate() {
		capacity = Math.min(limit, Integer.highestOneBit(Math.max(count - 1, 2048)) * 2);
		for (int index = 2; index <= 3; index++) {
			glBindBuffer(GL_SHADER_STORAGE_BUFFER, buffers[index]);
			glBufferData(GL_SHADER_STORAGE_BUFFER, capacity * 32L, GL_DYNAMIC_COPY);
			if (glGetBufferParameteri64(GL_SHADER_STORAGE_BUFFER, GL_BUFFER_SIZE) != capacity * 32L) {
				throw new IllegalStateException("Granular buffer allocation failed");
			}
		}
		for (int index = 0; index < groupCount; index++) groups.put(index * STRIDE + 15, 0);
	}

	private static void enable(int feature, boolean enabled) {
		if (enabled) glEnable(feature); else glDisable(feature);
	}

	public int size() { return count; }
	public int lastRigidCount() { return lastRigidCount; }

	public void reset() {
		rigidCount = lastRigidCount = 0;
		initializeContacts = true;
		groups.clear();
		work.clear();
		count = groupCount = tasks = 0;
		current.clear();
		previous.clear();
	}

	public void render(float[] matrix, int atlas, float seconds, int color, int depth, int width, int height) {
		if (count == 0) { previous.clear(); return; }
		int oldProgram = glGetInteger(GL_CURRENT_PROGRAM), oldVao = glGetInteger(GL_VERTEX_ARRAY_BINDING);
		int oldStorage = glGetInteger(GL_SHADER_STORAGE_BUFFER_BINDING), oldActive = glGetInteger(GL_ACTIVE_TEXTURE);
		int oldTarget = glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING);
		boolean test = glIsEnabled(GL_DEPTH_TEST), mask = glGetBoolean(GL_DEPTH_WRITEMASK), blend = glIsEnabled(GL_BLEND);
		boolean cull = glIsEnabled(GL_CULL_FACE);
		int[] viewport = new int[4];
		glGetIntegerv(GL_VIEWPORT, viewport);
		glActiveTexture(GL_TEXTURE0);
		int oldTexture = glGetInteger(GL_TEXTURE_BINDING_2D), oldSampler = glGetInteger(GL_SAMPLER_BINDING);
		for (int slot = 0; slot < oldBuffers.length; slot++) {
			oldBuffers[slot] = glGetIntegeri(GL_SHADER_STORAGE_BUFFER_BINDING, slot);
			if (oldBuffers[slot] != 0) {
				offsets[slot] = glGetInteger64i(GL_SHADER_STORAGE_BUFFER_START, slot);
				sizes[slot] = glGetInteger64i(GL_SHADER_STORAGE_BUFFER_SIZE, slot);
			}
		}
		try {
			if (color != 0) {
				glBindFramebuffer(GL_DRAW_FRAMEBUFFER, target);
				glFramebufferTexture2D(GL_DRAW_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, color, 0);
				glFramebufferTexture2D(GL_DRAW_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_TEXTURE_2D, depth, 0);
				if (glCheckFramebufferStatus(GL_DRAW_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) throw new IllegalStateException("Scene framebuffer unavailable");
				glViewport(0, 0, width, height);
			}
			if (capacity < count) allocate();
			glBindBuffer(GL_SHADER_STORAGE_BUFFER, buffers[0]);
			glBufferData(GL_SHADER_STORAGE_BUFFER, groups.flip(), GL_STREAM_DRAW);
			glBindBuffer(GL_SHADER_STORAGE_BUFFER, buffers[1]);
			glBufferData(GL_SHADER_STORAGE_BUFFER, work.flip(), GL_STREAM_DRAW);
			glBindBufferBase(GL_SHADER_STORAGE_BUFFER, 0, buffers[0]);
			glBindBufferBase(GL_SHADER_STORAGE_BUFFER, 1, buffers[1]);
			glBindBufferBase(GL_SHADER_STORAGE_BUFFER, 2, buffers[read]);
			glBindBufferBase(GL_SHADER_STORAGE_BUFFER, 3, buffers[write]);
			glBindBufferBase(GL_SHADER_STORAGE_BUFFER, 4, buffers[5]);
			glMemoryBarrier(GL_BUFFER_UPDATE_BARRIER_BIT);
			if (initializeContacts) {
				glBufferData(GL_SHADER_STORAGE_BUFFER, new int[EMPTY_GRID.length + rigidLimit * 24], GL_DYNAMIC_COPY);
				initializeContacts = false;
			} else if (rigidCount > 0) {
				glBufferSubData(GL_SHADER_STORAGE_BUFFER, 0, EMPTY_GRID);
			}
			glUseProgram(compute);
			glUniform1i(glGetUniformLocation(compute, "rigidLimit"), rigidCount);
			glUniform1f(deltaUniform, Math.min(.05f, Math.max(0, seconds)));
			glDispatchCompute(tasks, 1, 1);
			glMemoryBarrier(GL_SHADER_STORAGE_BARRIER_BIT);
			if (rigidCount > 0) {
				glUseProgram(contacts);
				glUniform1i(glGetUniformLocation(contacts, "activeCount"), rigidCount);
				glUniform1f(glGetUniformLocation(contacts, "delta"), seconds);
				glDispatchCompute((rigidCount + 127) / 128, 1, 1);
				glMemoryBarrier(GL_SHADER_STORAGE_BARRIER_BIT);
			}
			lastRigidCount = rigidCount;
			glUseProgram(draw);
			glUniform1i(glGetUniformLocation(draw, "rigidLimit"), rigidCount);
			glUniformMatrix4fv(matrixUniform, false, matrix);
			glBindTexture(GL_TEXTURE_2D, atlas);
			glBindSampler(0, sampler);
			glEnable(GL_DEPTH_TEST);
			glDepthMask(true);
			glDisable(GL_BLEND);
			glEnable(GL_CULL_FACE);
			glBindVertexArray(vao);
			glDrawElementsInstanced(GL_TRIANGLES, 36, GL_UNSIGNED_INT, 0L, count);
			int swap = read; read = write; write = swap;
			var map = previous; previous = current; current = map;
		} finally {
			glBindVertexArray(oldVao);
			glUseProgram(oldProgram);
			glBindTexture(GL_TEXTURE_2D, oldTexture);
			glBindSampler(0, oldSampler);
			glActiveTexture(oldActive);
			glDepthMask(mask);
			enable(GL_DEPTH_TEST, test);
			enable(GL_BLEND, blend);
			enable(GL_CULL_FACE, cull);
			if (color != 0) {
				glBindFramebuffer(GL_DRAW_FRAMEBUFFER, oldTarget);
				glViewport(viewport[0], viewport[1], viewport[2], viewport[3]);
			}
			for (int slot = 0; slot < oldBuffers.length; slot++) {
				if (oldBuffers[slot] != 0 && sizes[slot] > 0) glBindBufferRange(GL_SHADER_STORAGE_BUFFER, slot, oldBuffers[slot], offsets[slot], sizes[slot]);
				else glBindBufferBase(GL_SHADER_STORAGE_BUFFER, slot, oldBuffers[slot]);
			}
			glBindBuffer(GL_SHADER_STORAGE_BUFFER, oldStorage);
			groups.clear();
			work.clear();
			count = tasks = groupCount = 0;
			rigidCount = 0;
			current.clear();
		}
	}

	@Override
	public void close() {
		if (groups != null) MemoryUtil.memFree(groups);
		if (work != null) MemoryUtil.memFree(work);
		work = null;
		groups = null;
		glDeleteBuffers(buffers);
		glDeleteVertexArrays(vao);
		glDeleteFramebuffers(target);
		glDeleteSamplers(sampler);
		if (compute != 0) glDeleteProgram(compute);
		if (contacts != 0) glDeleteProgram(contacts);
		if (draw != 0) glDeleteProgram(draw);
	}
}
