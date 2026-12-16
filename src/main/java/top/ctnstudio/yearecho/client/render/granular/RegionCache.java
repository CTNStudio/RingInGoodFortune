package top.ctnstudio.yearecho.client.render.granular;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.ChunkPos;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainSnapshot;
import top.ctnstudio.yearecho.common.gameplay.granular.RegionLedger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** One bounded, compressed index per server save and dimension. Disk work never runs on the render thread. */
final class RegionCache {
	private static CompletableFuture<Void> writes = CompletableFuture.completedFuture(null);
	private final Path path;
	private final CompletableFuture<LinkedHashMap<Long, RegionLedger.Entry>> loading;
	private final LinkedHashMap<Long, RegionLedger.Entry> entries = new LinkedHashMap<>();
	private boolean loaded, dirty;
	private long nextSave;

	RegionCache(UUID namespace) {
		path = Minecraft.getInstance().gameDirectory.toPath().resolve("yearecho/grains").resolve(namespace + ".nbt");
		loading = writes.thenApplyAsync(ignored -> {
			var data = new LinkedHashMap<Long, RegionLedger.Entry>();
			if (Files.isRegularFile(path)) {
				try {
					var root = NbtIo.readCompressed(path, NbtAccounter.create(32L << 20));
					for (Tag raw : root.getList("Chunks", Tag.TAG_COMPOUND)) {
						CompoundTag chunk = (CompoundTag) raw;
						long key = ChunkPos.asLong(chunk.getInt("X"), chunk.getInt("Z"));
						data.put(key, new RegionLedger.Entry(chunk.getLong("Version"), chunk.getLong("Tick"), GrainSnapshot.load(chunk, false)));
						if (data.size() == RegionLedger.LIMIT) break;
					}
				} catch (IOException | RuntimeException failure) {
					LogUtils.getLogger().warn("Ignoring unreadable grain cache", failure);
				}
			}
			return data;
		});
	}

	boolean ready(long now) {
		if (loaded) return true;
		if (!loading.isDone()) return false;
		var data = loading.join();
		data.forEach((key, entry) -> {
			if (entry.tick() <= now && now - entry.tick() <= RegionLedger.LIFETIME) entries.putIfAbsent(key, entry);
		});
		data.clear();
		loaded = true;
		return true;
	}

	RegionLedger.Entry get(long key) { return entries.get(key); }

	void put(long key, RegionLedger.Entry entry) {
		if (entry.equals(entries.get(key))) return;
		entries.remove(key);
		entries.put(key, entry);
		while (entries.size() > RegionLedger.LIMIT) entries.pollFirstEntry();
		dirty = true;
	}

	void discard() {
		writes = CompletableFuture.allOf(writes, loading).thenRunAsync(() -> {
			try {
				Files.deleteIfExists(path);
			} catch (IOException failure) {
				LogUtils.getLogger().warn("Could not remove superseded grain cache", failure);
			}
		}).exceptionally(failure -> {
			LogUtils.getLogger().warn("Could not retire grain cache", failure);
			return null;
		});
	}

	void flush(long now, boolean closing) {
		if (!dirty || !ready(now) || !closing && (now < nextSave || !writes.isDone())) return;
		dirty = false;
		nextSave = now + 100;
		var copy = new LinkedHashMap<>(entries);
		writes = writes.thenRunAsync(() -> {
			var list = new ListTag();
			copy.forEach((key, entry) -> {
				var tag = entry.snapshot().save();
				tag.putInt("X", ChunkPos.getX(key));
				tag.putInt("Z", ChunkPos.getZ(key));
				tag.putLong("Tick", entry.tick());
				tag.putLong("Version", entry.version());
				list.add(tag);
			});
			var tag = new CompoundTag();
			tag.put("Chunks", list);
			try {
				Files.createDirectories(path.getParent());
				Path tmp = Files.createTempFile(path.getParent(), "grains-", ".tmp");
				try {
					NbtIo.writeCompressed(tag, tmp);
					Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
				} finally {
					Files.deleteIfExists(tmp);
				}
			} catch (IOException failure) {
				LogUtils.getLogger().warn("Could not persist grain cache", failure);
			}
		}).exceptionally(failure -> {
			LogUtils.getLogger().warn("Could not encode grain cache", failure);
			return null;
		});
	}
}
