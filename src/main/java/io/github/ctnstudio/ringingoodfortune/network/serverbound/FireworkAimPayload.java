package io.github.ctnstudio.ringingoodfortune.network.serverbound;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.events.FireworkAimEvents;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class FireworkAimPayload implements CustomPacketPayload {
    private static final Type<FireworkAimPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "firework_aim"));
    private static final StreamCodec<ByteBuf, FireworkAimPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, payload -> payload.yaw, ByteBufCodecs.FLOAT, payload -> payload.pitch,
            FireworkAimPayload::new);

    private final float yaw;
    private final float pitch;

    public FireworkAimPayload(float yaw, float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) {
                FireworkAimEvents.confirm(player, payload.yaw, payload.pitch);
            }
        });
    }

    @Override
    public Type<FireworkAimPayload> type() {
        return TYPE;
    }
}
