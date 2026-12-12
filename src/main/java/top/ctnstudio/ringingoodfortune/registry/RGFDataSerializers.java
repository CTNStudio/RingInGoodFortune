package top.ctnstudio.ringingoodfortune.registry;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;

import java.util.Optional;
import java.util.UUID;

public final class RGFDataSerializers {
	public static final DeferredRegister<EntityDataSerializer<?>> SERIALIZERS =
			DeferredRegister.create(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, RingInGoodFortune.MOD_ID);

	public static final EntityDataSerializer<Optional<UUID>> OPTIONAL_UUID =
			EntityDataSerializer.forValueType(ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC));

	public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<?>> OPTIONAL_UUID_HOLDER =
			SERIALIZERS.register("optional_uuid", () -> OPTIONAL_UUID);

	private RGFDataSerializers() {
	}
}
