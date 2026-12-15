package top.ctnstudio.ringingoodfortune.common.firework;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
public record ShowPayload(BlockPos pos, int revision, String data) implements CustomPacketPayload {
	private static final Type<ShowPayload> TYPE = new Type<>(RingInGoodFortune.identifier("firework_program"));
	private static final StreamCodec<ByteBuf, ShowPayload> CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, ShowPayload::pos, ByteBufCodecs.INT, ShowPayload::revision,
			ByteBufCodecs.stringUtf8(2048), ShowPayload::data, ShowPayload::new);

	@SubscribeEvent
	public static void register(RegisterPayloadHandlersEvent event) {
		event.registrar("1").playToServer(TYPE, CODEC, (packet, context) ->
				ShowEditing.save(context.player(), packet.pos(), packet.revision(), packet.data()));
	}

	@Override
	public Type<ShowPayload> type() {
		return TYPE;
	}
}
