package top.ctnstudio.yearecho.network.clientbound;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import top.ctnstudio.yearecho.YearEcho;

public record GuidePayload(int page) implements CustomPacketPayload {
	private static final Type<GuidePayload> TYPE = new Type<>(YearEcho.identifier("festival_guide"));
	private static final StreamCodec<ByteBuf, GuidePayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, GuidePayload::page, GuidePayload::new);

	public static void register(RegisterPayloadHandlersEvent event, IPayloadHandler<GuidePayload> handler) {
		event.registrar("1").playToClient(TYPE, CODEC, handler);
	}

	@Override
	public Type<GuidePayload> type() {
		return TYPE;
	}
}
