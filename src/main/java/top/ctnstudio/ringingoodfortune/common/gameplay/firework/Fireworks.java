package top.ctnstudio.ringingoodfortune.common.gameplay.firework;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.FireworkRocketItem;

import java.util.List;

public record Fireworks(int flightDuration, List<CompoundTag> explosions) {
	public static final Codec<Fireworks> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.BYTE.optionalFieldOf("Flight", (byte) 1).forGetter(value -> (byte) value.flightDuration()),
			CompoundTag.CODEC.listOf().optionalFieldOf("Explosions", List.of()).forGetter(Fireworks::explosions)
	).apply(instance, (flight, effects) -> new Fireworks(Byte.toUnsignedInt(flight), effects)));

	public Fireworks {
		explosions = explosions.stream().map(CompoundTag::copy).toList();
	}

	public static CompoundTag effect(FireworkRocketItem.Shape shape,
			IntList colors, IntList fadeColors, boolean trail, boolean flicker) {
		CompoundTag effect = new CompoundTag();
		effect.putByte("Type", (byte) shape.getId());
		effect.putIntArray("Colors", colors.toIntArray());
		effect.putIntArray("FadeColors", fadeColors.toIntArray());
		effect.putBoolean("Trail", trail);
		effect.putBoolean("Flicker", flicker);
		return effect;
	}

	public static CompoundTag effectTag(List<CompoundTag> effects) {
		CompoundTag result = new CompoundTag();
		ListTag list = new ListTag();
		list.addAll(effects);
		result.put("Explosions", list);
		return result;
	}
}
