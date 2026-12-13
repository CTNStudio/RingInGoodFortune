package top.ctnstudio.ringingoodfortune.registry;

import top.ctnstudio.ringingoodfortune.common.decoration.Ink;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;

import java.util.Objects;

public final class RGFDataComponents {
	public static final DeferredRegister.DataComponents COMPONENTS =
			DeferredRegister.createDataComponents(Objects.requireNonNull(Registries.DATA_COMPONENT_TYPE), RingInGoodFortune.MOD_ID);

	public static final DeferredHolder<DataComponentType<?>, DataComponentType<FuseState>> FUSE =
			COMPONENTS.registerComponentType("fuse", builder -> builder
					.persistent(FuseState.CODEC)
					.networkSynchronized(FuseState.STREAM_CODEC));

	public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> ARTWORK =
			COMPONENTS.registerComponentType("artwork", builder -> builder
					.persistent(Codec.STRING.xmap(data -> Ink.current(data) ? data : "", data -> data))
					.networkSynchronized(ByteBufCodecs.stringUtf8(Ink.MAX_DATA)));

	public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SPARKLER_REMAINING =
			COMPONENTS.registerComponentType("sparkler_remaining", builder -> builder
					.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

	public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> INCENSE_LIT =
			COMPONENTS.registerComponentType("incense_lit", builder -> builder
					.persistent(Codec.BOOL)
					.networkSynchronized(ByteBufCodecs.BOOL));

	public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> HONEYCOMB_WATERPROOF =
			COMPONENTS.registerComponentType("honeycomb_waterproof", builder -> builder
					.persistent(Codec.BOOL)
					.networkSynchronized(ByteBufCodecs.BOOL));
}
