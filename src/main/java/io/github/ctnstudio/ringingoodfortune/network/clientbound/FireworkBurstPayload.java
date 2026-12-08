package io.github.ctnstudio.ringingoodfortune.network.clientbound;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.util.ModStreamCodecs;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

public final class FireworkBurstPayload implements CustomPacketPayload {
    private static final Type<FireworkBurstPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "firework_visual_burst"));
    private static final StreamCodec<ByteBuf, FireworkBurstPayload> STREAM_CODEC = StreamCodec.composite(
            ModStreamCodecs.VEC3_STREAM_CODEC, FireworkBurstPayload::position,
            ByteBufCodecs.BOOL, FireworkBurstPayload::large,
            FireworkExplosion.STREAM_CODEC.apply(ByteBufCodecs.list()), FireworkBurstPayload::explosions,
            FireworkBurstPayload::new);

    private final Vec3 position;
    private final boolean large;
    private final List<FireworkExplosion> explosions;

    public FireworkBurstPayload(Vec3 position, boolean large) {
        this(position, large, List.of());
    }

    public FireworkBurstPayload(Vec3 position, boolean large, List<FireworkExplosion> explosions) {
        this.position = position;
        this.large = large;
        this.explosions = explosions == null ? List.of() : List.copyOf(explosions);
    }

    public Vec3 position() {
        return position;
    }

    public boolean large() {
        return large;
    }

    public List<FireworkExplosion> explosions() {
        return explosions;
    }

    public static void register(RegisterPayloadHandlersEvent event, IPayloadHandler<FireworkBurstPayload> handler) {
        event.registrar("1").playToClient(TYPE, STREAM_CODEC, handler);
    }

    @Override
    public Type<FireworkBurstPayload> type() {
        return TYPE;
    }
}
