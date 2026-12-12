package top.ctnstudio.ringingoodfortune.client.render.item;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;

public record SparklerLitProperty() implements RangeSelectItemModelProperty {
	public static final Identifier ID = RingInGoodFortune.id("sparkler_lit");
	public static final MapCodec<SparklerLitProperty> MAP_CODEC = MapCodec.unit(new SparklerLitProperty());

	@Override
	public float get(@NonNull ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
		return SparklerItem.isLit(stack) ? 1.0F : 0.0F;
	}

	@Override
	public @NonNull MapCodec<SparklerLitProperty> type() {
		return MAP_CODEC;
	}
}
