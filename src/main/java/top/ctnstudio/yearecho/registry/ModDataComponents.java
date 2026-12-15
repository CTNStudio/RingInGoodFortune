package top.ctnstudio.yearecho.registry;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import top.ctnstudio.yearecho.common.gameplay.firecracker.fuse.FuseState;
import top.ctnstudio.yearecho.common.gameplay.firework.Fireworks;

public final class ModDataComponents {
	public static final StackTag<Boolean> TUBE_LAUNCH = new StackTag<>("yearecho:tube_launch", Codec.BOOL);
	public static final StackTag<String> SHOW = new StackTag<>("yearecho:show", Codec.STRING);
	public static final StackTag<Integer> SALVO_INDEX = new StackTag<>("yearecho:salvo_index", Codec.INT);
	public static final StackTag<FuseState> FUSE = new StackTag<>("yearecho:fuse", FuseState.CODEC);
	public static final StackTag<Integer> SPARKLER_REMAINING = new StackTag<>("yearecho:sparkler_remaining", Codec.INT);

	public static final StackTag<Boolean> INCENSE_LIT = new StackTag<>("yearecho:incense_lit", Codec.BOOL);

	public static final StackTag<Boolean> STICKY = new StackTag<>("yearecho:sticky", Codec.BOOL);
	public static final StackTag<Boolean> HONEYCOMB_WATERPROOF = new StackTag<>("yearecho:honeycomb_waterproof", Codec.BOOL);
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
