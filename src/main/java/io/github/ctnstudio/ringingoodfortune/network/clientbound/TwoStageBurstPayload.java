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

public final class TwoStageBurstPayload implements CustomPacketPayload {
    private static final Type<TwoStageBurstPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "two_stage_visual_burst"));
    private static final StreamCodec<ByteBuf, TwoStageBurstPayload> STREAM_CODEC = StreamCodec.composite(
            ModStreamCodecs.VEC3_STREAM_CODEC, TwoStageBurstPayload::position,
            ByteBufCodecs.BOOL, TwoStageBurstPayload::aerial,
            FireworkExplosion.STREAM_CODEC.apply(ByteBufCodecs.list()), TwoStageBurstPayload::explosions,
            TwoStageBurstPayload::new);

    private final Vec3 position;
    private final boolean aerial;
    private final List<FireworkExplosion> explosions;

    public TwoStageBurstPayload(Vec3 position, boolean aerial) {
        this(position, aerial, List.of());
    }

    public TwoStageBurstPayload(Vec3 position, boolean aerial, List<FireworkExplosion> explosions) {
        this.position = position;
        this.aerial = aerial;
        this.explosions = explosions == null ? List.of() : List.copyOf(explosions);
    }

    public Vec3 position() {
        return position;
    }

    public boolean aerial() {
        return aerial;
    }

    public List<FireworkExplosion> explosions() {
        return explosions;
    }

    public static void register(RegisterPayloadHandlersEvent event, IPayloadHandler<TwoStageBurstPayload> handler) {
        event.registrar("1").playToClient(TYPE, STREAM_CODEC, handler);
    }

    @Override
    public Type<TwoStageBurstPayload> type() {
        return TYPE;
    }
}
