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

public record FirecrackerBurstPayload(Vec3 position) implements CustomPacketPayload {
    private static final Type<FirecrackerBurstPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "firecracker_burst"));
    private static final StreamCodec<ByteBuf, FirecrackerBurstPayload> CODEC = StreamCodec.composite(
            ModStreamCodecs.VEC3_STREAM_CODEC, FirecrackerBurstPayload::position,
            FirecrackerBurstPayload::new);

    public FirecrackerBurstPayload(double x, double y, double z) {
        this(new Vec3(x, y, z));
    }

    public static void register(RegisterPayloadHandlersEvent event, IPayloadHandler<FirecrackerBurstPayload> handler) {
        event.registrar("1").playToClient(TYPE, CODEC, handler);
    }

    @Override
    public Type<FirecrackerBurstPayload> type() {
        return TYPE;
    }
}
