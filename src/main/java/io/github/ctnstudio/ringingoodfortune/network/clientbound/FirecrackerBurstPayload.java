package io.github.ctnstudio.ringingoodfortune.network.clientbound;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.util.ModStreamCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import java.util.Objects;

public final class FirecrackerBurstPayload implements CustomPacketPayload {
    private static final Type<FirecrackerBurstPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "firecracker_burst"));
    public static final StreamCodec<ByteBuf, FirecrackerBurstPayload> STREAM_CODEC = StreamCodec.composite(
            ModStreamCodecs.VEC3_STREAM_CODEC, FirecrackerBurstPayload::position,
            FirecrackerBurstPayload::new);

    private final Vec3 position;

    public FirecrackerBurstPayload(Vec3 position) {
        this.position = position;
    }

    public FirecrackerBurstPayload(double x, double y, double z) {
        this(new Vec3(x, y, z));
    }

    public Vec3 position() {
        return position;
    }

    public static void register(RegisterPayloadHandlersEvent event, IPayloadHandler<FirecrackerBurstPayload> handler) {
        event.registrar("1").playToClient(TYPE, STREAM_CODEC, handler);
    }

    @Override
    public Type<FirecrackerBurstPayload> type() {
        return TYPE;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof FirecrackerBurstPayload that)) {
            return false;
        }
        return Objects.equals(position, that.position);
    }

    @Override
    public int hashCode() {
        return Objects.hash(position);
    }

    @Override
    public String toString() {
        return "FirecrackerBurstPayload[position=" + position + "]";
    }
}
