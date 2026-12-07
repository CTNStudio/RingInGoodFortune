package io.github.ctnstudio.ringingoodfortune.firecracker;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;

public record FirecrackerBurstPayload(Vec3 position) implements CustomPacketPayload {
    private static final Type<FirecrackerBurstPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "firecracker_burst"));
    private static final StreamCodec<ByteBuf, FirecrackerBurstPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, payload -> payload.position.x,
            ByteBufCodecs.DOUBLE, payload -> payload.position.y,
            ByteBufCodecs.DOUBLE, payload -> payload.position.z,
            (x, y, z) -> new FirecrackerBurstPayload(new Vec3(x, y, z)));

    public static void register(RegisterPayloadHandlersEvent event, IPayloadHandler<FirecrackerBurstPayload> handler) {
        event.registrar("1").playToClient(TYPE, CODEC, handler);
    }

    @Override
    public Type<FirecrackerBurstPayload> type() {
        return TYPE;
    }

    @EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, value = Dist.DEDICATED_SERVER)
    public static final class ServerRegistration {
        @SubscribeEvent
        public static void registerPayload(RegisterPayloadHandlersEvent event) {
            register(event, (payload, context) -> {
                throw new IllegalStateException("Clientbound firecracker effect received on a dedicated server");
            });
        }
    }
}
