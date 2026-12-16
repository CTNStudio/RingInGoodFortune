package top.ctnstudio.yearecho.network.serverbound;

import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.inventory.RedEnvelopeMenu;

public final class SealEnvelopePayload {
	private static final String PROTOCOL = "1";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			YearEcho.identifier("seal_envelope"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
	private final int menuId;
	private final String wish;

	public SealEnvelopePayload(int menuId, String wish) {
		this.menuId = menuId;
		this.wish = wish;
	}

	public static void register() {
		CHANNEL.messageBuilder(SealEnvelopePayload.class, 0, NetworkDirection.PLAY_TO_SERVER)
				.encoder((packet, buffer) -> {
					buffer.writeInt(packet.menuId);
					buffer.writeUtf(packet.wish, RedEnvelopeMenu.MAX_WISH);
				})
				.decoder(buffer -> new SealEnvelopePayload(buffer.readInt(), buffer.readUtf(RedEnvelopeMenu.MAX_WISH)))
				.consumerMainThread((packet, context) -> {
					var player = context.get().getSender();
					if (player != null && player.containerMenu instanceof RedEnvelopeMenu menu
							&& menu.containerId == packet.menuId) menu.seal(player, packet.wish);
				}).add();
	}
}
