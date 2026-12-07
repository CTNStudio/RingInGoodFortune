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

public final class TwoStageBurstPayload implements CustomPacketPayload {
    private static final Type<TwoStageBurstPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "two_stage_visual_burst"));
    private static final StreamCodec<ByteBuf, TwoStageBurstPayload> STREAM_CODEC = StreamCodec.composite(
            ModStreamCodecs.VEC3_STREAM_CODEC, TwoStageBurstPayload::position,
            ByteBufCodecs.BOOL, TwoStageBurstPayload::aerial,
            TwoStageBurstPayload::new);

    private final Vec3 position;
    private final boolean aerial;

    public TwoStageBurstPayload(Vec3 position, boolean aerial) {
        this.position = position;
        this.aerial = aerial;
    }

    public Vec3 position() {
        return position;
    }

    public boolean aerial() {
        return aerial;
    }

    public static void register(RegisterPayloadHandlersEvent event, IPayloadHandler<TwoStageBurstPayload> handler) {
        event.registrar("1").playToClient(TYPE, STREAM_CODEC, handler);
    }

    @Override
    public Type<TwoStageBurstPayload> type() {
        return TYPE;
    }
}
