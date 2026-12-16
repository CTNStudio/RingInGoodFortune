package top.ctnstudio.yearecho.common.gameplay.granular;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.LinkedHashMap;
import java.util.UUID;

/** Per-dimension, bounded archive for late observers. Only changed histograms are written. */
public final class RegionLedger extends SavedData {
	public static final int LIMIT = 512;
	public static final long LIFETIME = 60 * 20;
	public record Entry(long version, long tick, GrainSnapshot snapshot) {}
	private static final Factory<RegionLedger> FACTORY = new Factory<>(RegionLedger::new, RegionLedger::read);
	private final LinkedHashMap<Long, Entry> chunks = new LinkedHashMap<>();
	private UUID namespace = UUID.randomUUID();
	private long serial;

	public RegionLedger() { setDirty(); }

	public static RegionLedger get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(FACTORY, "yearecho_grains");
	}

	public UUID namespace() { return namespace; }

	public void clear(int mask) {
		// Reject late uploads and prevent disconnected clients from reusing pre-clear disk snapshots.
		namespace = UUID.randomUUID();
		var iterator = chunks.entrySet().iterator();
		while (iterator.hasNext()) {
			var pair = iterator.next();
			var previous = pair.getValue();
			var keep = previous.snapshot.bins().stream().filter(bin -> !GrainClear.matches(mask, bin.state())).toList();
			if (keep.isEmpty()) iterator.remove();
			else if (keep.size() != previous.snapshot.bins().size()) pair.setValue(new Entry(++serial, previous.tick, new GrainSnapshot(keep)));
		}
		setDirty();
	}

	public Entry find(long key, long now) {
		Entry entry = chunks.get(key);
		if (entry != null && now - entry.tick > LIFETIME) {
			chunks.remove(key);
			setDirty();
			return null;
		}
		return entry;
	}

	public Entry update(long key, long now, long expected, GrainSnapshot snapshot) {
		Entry old = find(key, now);
		if ((old == null ? 0 : old.version) != expected) return old;
		if (old == null ? snapshot.empty() : old.snapshot.equals(snapshot)) return old;
		Entry entry = new Entry(++serial, now, snapshot);
		chunks.remove(key);
		chunks.put(key, entry);
		while (chunks.size() > LIMIT) chunks.pollFirstEntry();
		setDirty();
		return entry;
	}

	@Override
	public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
		tag.putUUID("World", namespace);
		tag.putLong("Serial", serial);
		ListTag list = new ListTag();
		chunks.forEach((key, entry) -> {
			CompoundTag item = entry.snapshot.save();
			item.putLong("Chunk", key);
			item.putLong("Version", entry.version);
			item.putLong("Tick", entry.tick);
			list.add(item);
		});
		tag.put("Regions", list);
		return tag;
	}

	public static RegionLedger read(CompoundTag tag, HolderLookup.Provider registries) {
		RegionLedger ledger = new RegionLedger();
		if (tag.hasUUID("World")) ledger.namespace = tag.getUUID("World");
		ledger.serial = tag.getLong("Serial");
		for (Tag raw : tag.getList("Regions", Tag.TAG_COMPOUND)) {
			CompoundTag item = (CompoundTag) raw;
			ledger.chunks.put(item.getLong("Chunk"), new Entry(item.getLong("Version"), item.getLong("Tick"),
					GrainSnapshot.load(item, false)));
			if (ledger.chunks.size() == LIMIT) break;
		}
		return ledger;
	}
}
