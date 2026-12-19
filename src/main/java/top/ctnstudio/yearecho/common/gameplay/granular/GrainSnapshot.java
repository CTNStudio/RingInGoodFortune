package top.ctnstudio.yearecho.common.gameplay.granular;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A sparse material histogram. The air entry represents decorative paper. */
public record GrainSnapshot(List<Bin> bins) {
	public static final GrainSnapshot EMPTY = new GrainSnapshot(List.of());
	public static final int CAPACITY = 4096;
	private static final int PAPER_LIMIT = 512;
	public static final int MAX_BINS = 1024;
	public static final int MAX_TOTAL = 131072;
	private static final String CONTENTS = "YearechoLoad";

	public record Bin(int cell, BlockState state, int amount, int remaining) {
		public Bin(int cell, BlockState state, int amount) { this(cell, state, amount, 0); }

		// Legacy bins and cargo use only the low 13 bits. Ground bins also carry their remaining ticks.
		int packedAmount() { return amount | remaining << 13; }
		static Bin unpack(int cell, BlockState state, int packed) {
			return new Bin(cell, state, packed & 8191, packed >>> 13);
		}
		public boolean paper() { return state.is(Blocks.AIR); }
	}

	public GrainSnapshot {
		bins = List.copyOf(bins);
	}

	public boolean empty() { return bins.isEmpty(); }

	public boolean valid(boolean vessel) {
		if (bins.size() > (vessel ? 128 : MAX_BINS)) return false;
		int total = 0, paper = 0;
		for (Bin bin : bins) {
			if (bin.remaining < 0 || bin.remaining > RegionLedger.LIFETIME || vessel && bin.remaining != 0) return false;
			if (bin.amount <= 0 || bin.amount > CAPACITY) return false;
			if (vessel && (bin.cell < 0 || bin.cell >= 4)) return false;
			if (!vessel && !bin.paper() && (bin.cell >>> 26) > (GrainTool.isSnow(bin.state) ? 4 : 0)) return false;
			if (bin.paper()) paper += bin.amount;
			else if (!GrainTool.isPowder(bin.state) || bin.state != bin.state.getBlock().defaultBlockState()) return false;
			total += bin.amount;
		}
		return total <= (vessel ? CAPACITY : MAX_TOTAL) && paper <= (vessel ? PAPER_LIMIT : 4096);
	}

	public Map<BlockState, Integer> counts() {
		var counts = new LinkedHashMap<BlockState, Integer>();
		for (var bin : bins) counts.merge(bin.state, bin.amount, Integer::sum);
		return counts;
	}

	public long fingerprint() {
		long hash = 1;
		for (var bin : bins) {
			hash = 31 * hash + bin.cell;
			hash = 31 * hash + Block.getId(bin.state);
			hash = 31 * hash + bin.amount;
		}
		return hash;
	}

	public int total() {
		int total = 0;
		for (var bin : bins) total += bin.amount;
		return total;
	}

	public CompoundTag save() {
		CompoundTag tag = new CompoundTag();
		var palette = new LinkedHashMap<BlockState, Integer>();
		int[] values = new int[bins.size() * 3];
		int cursor = 0;
		for (var bin : bins) {
			values[cursor++] = bin.cell;
			values[cursor++] = palette.computeIfAbsent(bin.state, ignored -> palette.size());
			values[cursor++] = bin.packedAmount();
		}
		ListTag names = new ListTag();
		for (var state : palette.keySet()) {
			String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
			names.add(StringTag.valueOf(name));
		}
		tag.put("Palette", names);
		tag.putIntArray("Bins", values);
		return tag;
	}

	public static GrainSnapshot load(CompoundTag tag, boolean vessel) {
		var palette = tag.getListOrEmpty("Palette");
		int[] data = tag.getIntArray("Bins").orElseGet(() -> new int[0]);
		if (palette.size() > MAX_BINS || data.length > MAX_BINS * 3 || data.length % 3 != 0) return EMPTY;
		var states = new BlockState[palette.size()];
		for (int i = 0; i < states.length; i++) {
			var id = Identifier.tryParse(palette.getStringOr(i, ""));
			if (id != null && BuiltInRegistries.BLOCK.containsKey(id)) states[i] = BuiltInRegistries.BLOCK.getValue(id).defaultBlockState();
		}
		var bins = new ArrayList<Bin>();
		for (int i = 0; i < data.length; i += 3) {
			int index = data[i+1];
			if (index < 0 || index >= states.length) return EMPTY;
			if (states[index] != null) bins.add(Bin.unpack(data[i], states[index], data[i+2]));
		}
		var result = new GrainSnapshot(bins);
		return result.valid(vessel) ? result : EMPTY;
	}

	static GrainSnapshot legacyPan(CompoundTag contents) {
		if (contents.isEmpty()) return EMPTY;
		var bins = new ArrayList<Bin>();
		int remaining = CAPACITY;
		for (Tag raw : contents.getListOrEmpty("Layers")) {
			var entry = (CompoundTag) raw;
			var state = BlockState.CODEC.parse(NbtOps.INSTANCE, entry.getCompoundOrEmpty("State")).result().orElse(null);
			int amount = Math.min(remaining, entry.getIntOr("Amount", 0));
			if (amount <= 0 || state == null || !GrainTool.isPowder(state)) continue;
			bins.add(new Bin(Math.min(3, bins.size()), state.getBlock().defaultBlockState(), amount));
			remaining -= amount;
			if (remaining == 0 || bins.size() == 127) break;
		}
		int paper = Math.min(Math.min(remaining, PAPER_LIMIT), contents.getIntOr("Paper", 0));
		if (paper > 0) bins.add(new Bin(3, Blocks.AIR.defaultBlockState(), paper));
		return new GrainSnapshot(bins);
	}

	public static boolean hasLoad(ItemStack stack) {
		return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).contains(CONTENTS);
	}

	public static GrainSnapshot read(ItemStack stack) {
		var data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
		if (!data.contains(CONTENTS)) return EMPTY;
		return load(data.copyTag().getCompoundOrEmpty(CONTENTS), true);
	}

	public void write(ItemStack stack) {
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
			if (empty()) tag.remove(CONTENTS);
			else tag.put(CONTENTS, save());
		});
	}
}
