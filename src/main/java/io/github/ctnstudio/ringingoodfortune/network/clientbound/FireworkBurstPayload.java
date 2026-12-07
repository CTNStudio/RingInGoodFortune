package io.github.ctnstudio.ringingoodfortune.network.clientbound;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.util.ModStreamCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

public final class FireworkBurstPayload implements CustomPacketPayload {
    private static final Type<FireworkBurstPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "firework_visual_burst"));
    private static final StreamCodec<ByteBuf, FireworkBurstPayload> STREAM_CODEC = StreamCodec.composite(
            ModStreamCodecs.VEC3_STREAM_CODEC, FireworkBurstPayload::position,
            ByteBufCodecs.BOOL, FireworkBurstPayload::large,
            FireworkBurstPayload::new);

    private final Vec3 position;
    private final boolean large;

    public FireworkBurstPayload(Vec3 position, boolean large) {
        this.position = position;
        this.large = large;
    }

    public Vec3 position() {
        return position;
    }

    public boolean large() {
        return large;
    }

    public static void register(RegisterPayloadHandlersEvent event, IPayloadHandler<FireworkBurstPayload> handler) {
        event.registrar("1").playToClient(TYPE, STREAM_CODEC, handler);
    }

    @Override
    public Type<FireworkBurstPayload> type() {
        return TYPE;
    }
}
