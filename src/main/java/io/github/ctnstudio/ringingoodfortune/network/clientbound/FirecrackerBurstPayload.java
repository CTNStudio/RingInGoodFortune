package io.github.ctnstudio.ringingoodfortune.network.clientbound;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.util.ModStreamCodecs;
import io.netty.buffer.ByteBuf;
import java.util.Objects;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

public final class FirecrackerBurstPayload implements CustomPacketPayload {
    public enum Style {
        STANDARD,
        WATER,
        MATCH,
        SNAP,
        STRING_POP,
        STRING_FINALE,
        BAMBOO;

        public static Style fromId(int id) {
            Style[] values = values();
            return id >= 0 && id < values.length ? values[id] : STANDARD;
        }
    }

    private static final Type<FirecrackerBurstPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "firecracker_burst"));
    public static final StreamCodec<ByteBuf, FirecrackerBurstPayload> STREAM_CODEC = StreamCodec.composite(
            ModStreamCodecs.VEC3_STREAM_CODEC, FirecrackerBurstPayload::position,
            ByteBufCodecs.VAR_INT.map(Style::fromId, Style::ordinal), FirecrackerBurstPayload::style,
            FirecrackerBurstPayload::new);

    private final Vec3 position;
    private final Style style;

    public FirecrackerBurstPayload(Vec3 position) {
        this(position, Style.STANDARD);
    }

    public FirecrackerBurstPayload(Vec3 position, Style style) {
        this.position = position;
        this.style = style == null ? Style.STANDARD : style;
    }

    public FirecrackerBurstPayload(double x, double y, double z) {
        this(new Vec3(x, y, z), Style.STANDARD);
    }

    public Vec3 position() {
        return position;
    }

    public Style style() {
        return style;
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
        return Objects.equals(position, that.position) && style == that.style;
    }

    @Override
    public int hashCode() {
        return Objects.hash(position, style);
    }

    @Override
    public String toString() {
        return "FirecrackerBurstPayload[position=" + position + ", style=" + style + "]";
    }
}
