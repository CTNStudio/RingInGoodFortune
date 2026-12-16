package top.ctnstudio.yearecho.events;

import top.ctnstudio.yearecho.network.clientbound.GuidePayload;
import top.ctnstudio.yearecho.common.firework.ShowEditing;
import top.ctnstudio.yearecho.common.firework.ShowPayload;
import top.ctnstudio.yearecho.common.decoration.Ink;
import top.ctnstudio.yearecho.common.decoration.PaperRun;
import top.ctnstudio.yearecho.common.decoration.PaperPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.events.client.FirecrackerClientEvents;
import top.ctnstudio.yearecho.network.clientbound.FirecrackerBurstPayload;
import top.ctnstudio.yearecho.network.clientbound.HeldTubeLaunchPayload;
import top.ctnstudio.yearecho.network.clientbound.FireworkBurstPayload;
import top.ctnstudio.yearecho.network.clientbound.TwoStageBurstPayload;

public final class FirecrackerPayloadEvents {
	private static final String PROTOCOL = "1";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			YearEcho.identifier("effects"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

	public static void register() {
		CHANNEL.messageBuilder(ShowPayload.class, 4, NetworkDirection.PLAY_TO_SERVER)
				.encoder((packet, buffer) -> {
					buffer.writeBlockPos(packet.pos());
					buffer.writeInt(packet.revision());
					buffer.writeUtf(packet.data(), 2048);
				})
				.decoder(buffer -> new ShowPayload(buffer.readBlockPos(), buffer.readInt(), buffer.readUtf(2048)))
				.consumerMainThread((packet, context) -> {
					var player = context.get().getSender();
					if (player != null) ShowEditing.save(player, packet.pos(), packet.revision(), packet.data());
				}).add();
		CHANNEL.messageBuilder(PaperPayload.class, 3, NetworkDirection.PLAY_TO_SERVER)
				.encoder((packet, buffer) -> {
					buffer.writeBlockPos(packet.pos());
					buffer.writeInt(packet.revision());
					buffer.writeUtf(packet.data(), Ink.MAX_DATA);
				})
				.decoder(buffer -> new PaperPayload(buffer.readBlockPos(), buffer.readInt(), buffer.readUtf(Ink.MAX_DATA)))
				.consumerMainThread((packet, context) -> {
					var player = context.get().getSender();
					if (player != null) PaperRun.save(player, packet.pos(), packet.revision(), packet.data());
				}).add();
		CHANNEL.messageBuilder(GuidePayload.class, 6, NetworkDirection.PLAY_TO_CLIENT)
				.encoder((packet, buffer) -> buffer.writeVarInt(packet.page()))
				.decoder(buffer -> new GuidePayload(buffer.readVarInt()))
				.consumerMainThread((packet, context) -> FirecrackerClientEvents.playEffect(packet)).add();
		CHANNEL.messageBuilder(HeldTubeLaunchPayload.class, 5, NetworkDirection.PLAY_TO_CLIENT)
				.encoder((packet, buffer) -> buffer.writeVarInt(packet.playerId()).writeBoolean(packet.offhand()))
				.decoder(buffer -> new HeldTubeLaunchPayload(buffer.readVarInt(), buffer.readBoolean()))
				.consumerMainThread((packet, context) -> FirecrackerClientEvents.playEffect(packet)).add();
		CHANNEL.messageBuilder(FirecrackerBurstPayload.class, 0, NetworkDirection.PLAY_TO_CLIENT)
				.encoder((packet, buffer) -> writePosition(buffer, packet.position()).writeEnum(packet.style()))
				.decoder(buffer -> new FirecrackerBurstPayload(readPosition(buffer), buffer.readEnum(FirecrackerBurstPayload.Style.class)))
				.consumerMainThread((packet, context) -> FirecrackerClientEvents.playEffect(packet)).add();
		CHANNEL.messageBuilder(FireworkBurstPayload.class, 1, NetworkDirection.PLAY_TO_CLIENT)
				.encoder((packet, buffer) -> {
					writePosition(buffer, packet.position()).writeBoolean(packet.large());
					buffer.writeCollection(packet.explosions(), FriendlyByteBuf::writeNbt);
				})
				.decoder(buffer -> new FireworkBurstPayload(readPosition(buffer), buffer.readBoolean(), buffer.readList(FriendlyByteBuf::readNbt)))
				.consumerMainThread((packet, context) -> FirecrackerClientEvents.playEffect(packet)).add();
		CHANNEL.messageBuilder(TwoStageBurstPayload.class, 2, NetworkDirection.PLAY_TO_CLIENT)
				.encoder((packet, buffer) -> {
					writePosition(buffer, packet.position()).writeBoolean(packet.aerial());
					buffer.writeCollection(packet.explosions(), FriendlyByteBuf::writeNbt);
				})
				.decoder(buffer -> new TwoStageBurstPayload(readPosition(buffer), buffer.readBoolean(), buffer.readList(FriendlyByteBuf::readNbt)))
				.consumerMainThread((packet, context) -> FirecrackerClientEvents.playEffect(packet)).add();
	}

	private static FriendlyByteBuf writePosition(FriendlyByteBuf buffer, Vec3 position) {
		buffer.writeDouble(position.x).writeDouble(position.y).writeDouble(position.z);
		return buffer;
	}

	private static Vec3 readPosition(FriendlyByteBuf buffer) {
		return new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
	}

	public static void send(ServerLevel level, ChunkPos chunk, Object packet) {
		var loaded = level.getChunkSource().getChunkNow(chunk.x, chunk.z);
		if (loaded != null) CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(() -> loaded), packet);
	}
}
