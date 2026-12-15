package top.ctnstudio.ringingoodfortune.registry;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import top.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import top.ctnstudio.ringingoodfortune.common.gameplay.firework.Fireworks;

public final class ModDataComponents {
	public static final StackTag<Boolean> TUBE_LAUNCH = new StackTag<>("ring_in_good_fortune:tube_launch", Codec.BOOL);
	public static final StackTag<String> SHOW = new StackTag<>("ring_in_good_fortune:show", Codec.STRING);
	public static final StackTag<Integer> SALVO_INDEX = new StackTag<>("ring_in_good_fortune:salvo_index", Codec.INT);
	public static final StackTag<FuseState> FUSE = new StackTag<>("ring_in_good_fortune:fuse", FuseState.CODEC);
	public static final StackTag<Integer> SPARKLER_REMAINING = new StackTag<>("ring_in_good_fortune:sparkler_remaining", Codec.INT);

	public static final StackTag<Boolean> INCENSE_LIT = new StackTag<>("ring_in_good_fortune:incense_lit", Codec.BOOL);

	public static final StackTag<Boolean> STICKY = new StackTag<>("ring_in_good_fortune:sticky", Codec.BOOL);
	public static final StackTag<Boolean> HONEYCOMB_WATERPROOF = new StackTag<>("ring_in_good_fortune:honeycomb_waterproof", Codec.BOOL);
	public static final StackTag<Fireworks> FIREWORKS = new StackTag<>("Fireworks", Fireworks.CODEC);
	public static final StackTag<CompoundTag> EXPLOSION = new StackTag<>("Explosion", CompoundTag.CODEC);

	public static final class StackTag<Value> {
		private final String key;
		private final Codec<Value> codec;

		private StackTag(String key, Codec<Value> codec) {
			this.key = key;
			this.codec = codec;
		}

		public boolean has(ItemStack stack) {
			return stack.hasTag() && stack.getTag().contains(key);
		}

		public @Nullable Value get(ItemStack stack) {
			Tag tag = stack.hasTag() ? stack.getTag().get(key) : null;
			return tag == null ? null : codec.parse(NbtOps.INSTANCE, tag).result().orElse(null);
		}

		public void set(ItemStack stack, Value value) {
			Tag encoded = codec.encodeStart(NbtOps.INSTANCE, value).result().orElseThrow();
			stack.getOrCreateTag().put(key, encoded.copy());
		}

		public void remove(ItemStack stack) {
			stack.removeTagKey(key);
		}
	}
}
