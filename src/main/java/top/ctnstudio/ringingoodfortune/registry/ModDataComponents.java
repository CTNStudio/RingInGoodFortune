package top.ctnstudio.ringingoodfortune.registry;

import top.ctnstudio.ringingoodfortune.common.decoration.Ink;
import com.mojang.serialization.Codec;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class ModDataComponents {
	public static final DeferredRegister<EntityDataSerializer<?>> SERIALIZERS =
			DeferredRegister.create(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, RingInGoodFortune.MOD_ID);
	public static final EntityDataSerializer<Optional<UUID>> OPTIONAL_UUID =
			EntityDataSerializer.forValueType(ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC));

	static {
		SERIALIZERS.register("optional_uuid", () -> OPTIONAL_UUID);
	}

	public static final DeferredRegister.DataComponents COMPONENTS =
			DeferredRegister.createDataComponents(Objects.requireNonNull(Registries.DATA_COMPONENT_TYPE), RingInGoodFortune.MOD_ID);

	public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> TUBE_LAUNCH =
			COMPONENTS.registerComponentType("tube_launch", builder -> builder.persistent(Codec.BOOL)
					.networkSynchronized(ByteBufCodecs.BOOL));
	public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> SHOW =
			COMPONENTS.registerComponentType("show", builder -> builder.persistent(Codec.STRING)
					.networkSynchronized(ByteBufCodecs.stringUtf8(2048)));
	public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SALVO_INDEX =
			COMPONENTS.registerComponentType("salvo_index", builder -> builder.persistent(Codec.intRange(0, 7))
					.networkSynchronized(ByteBufCodecs.VAR_INT));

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

	public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> STICKY =
			COMPONENTS.registerComponentType("sticky", builder -> builder
					.persistent(Codec.BOOL)
					.networkSynchronized(ByteBufCodecs.BOOL));
	public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> HONEYCOMB_WATERPROOF =
			COMPONENTS.registerComponentType("honeycomb_waterproof", builder -> builder
					.persistent(Codec.BOOL)
					.networkSynchronized(ByteBufCodecs.BOOL));
}
