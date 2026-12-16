package top.ctnstudio.yearecho.network.clientbound;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import top.ctnstudio.yearecho.YearEcho;

public record HeldTubeLaunchPayload(int playerId, boolean offhand) implements CustomPacketPayload {
	private static final Type<HeldTubeLaunchPayload> TYPE = new Type<>(YearEcho.identifier("held_tube_launch"));
	private static final StreamCodec<ByteBuf, HeldTubeLaunchPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, HeldTubeLaunchPayload::playerId,
			ByteBufCodecs.BOOL, HeldTubeLaunchPayload::offhand, HeldTubeLaunchPayload::new);

	public static void register(RegisterPayloadHandlersEvent event, IPayloadHandler<HeldTubeLaunchPayload> handler) {
		event.registrar("1").playToClient(TYPE, CODEC, handler);
	}

	@Override
	public Type<HeldTubeLaunchPayload> type() {
		return TYPE;
	}
}
