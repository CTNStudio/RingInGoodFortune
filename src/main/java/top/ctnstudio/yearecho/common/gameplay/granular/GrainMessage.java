package top.ctnstudio.yearecho.common.gameplay.granular;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import org.jetbrains.annotations.Nullable;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.registry.ModItems;

/** Only size adjustments and a discrete left click originate on the client. */
@EventBusSubscriber(modid = YearEcho.MOD_ID)
public record GrainMessage(int size, boolean offhand) implements CustomPacketPayload {
	public static final int THROW = -1;
	public static final int SPRINKLE = 0, TOSS = 1, SWEEP = 2, EMPTY = 3, SNOW_IMPACT = 4;
	private static final Type<GrainMessage> TYPE = new Type<>(YearEcho.identifier("loose_tool"));
	private static final StreamCodec<ByteBuf, GrainMessage> CODEC = StreamCodec.composite(
			ByteBufCodecs.INT, GrainMessage::size,
			ByteBufCodecs.BOOL, GrainMessage::offhand, GrainMessage::new);

	@Override public Type<GrainMessage> type() { return TYPE; }

	@SubscribeEvent
	public static void register(RegisterPayloadHandlersEvent event) {
		event.registrar("1").playToServer(TYPE, CODEC, (packet, context) -> packet.apply(context.player()));
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void snowImpact(ProjectileImpactEvent event) {
		if (!(event.getProjectile() instanceof Snowball ball) || !(ball.level() instanceof ServerLevel level)) return;
		Action action = snowImpactAction(ball, event.getRayTraceResult());
		if (action == null) return;
		Vec3 at = action.position();
		PacketDistributor.sendToPlayersNear(level, null, at.x, at.y, at.z, 64, action);
	}

	@Nullable
	public static Action snowImpactAction(Snowball ball, HitResult hit) {
		if (!ball.getItem().is(Items.SNOWBALL) || hit.getType() == HitResult.Type.MISS) return null;
		Vec3 normal = hit instanceof BlockHitResult block ? Vec3.atLowerCornerOf(block.getDirection().getUnitVec3i())
				: ball.getDeltaMovement().normalize().reverse();
		return new Action(ball.getId(), SNOW_IMPACT, hit.getLocation(), normal, Block.getId(Blocks.SNOW_BLOCK.defaultBlockState()), 24);
	}

	private void apply(Player player) {
		if (!(player.level() instanceof ServerLevel server) || player.isSpectator() || !player.mayBuild()) return;
		InteractionHand hand = offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		var stack = player.getItemInHand(hand);
		if (size == THROW) {
			if (offhand || !stack.is(ModItems.GRAIN_SHOVEL.get()) || player.getCooldowns().isOnCooldown(stack)) return;
			player.getCooldowns().addCooldown(stack, 5);
			emit(server, player, hand, GrainTool.amount(stack) * 2, true);
		} else if (stack.is(ModItems.GRAIN_SHOVEL.get()) || stack.is(ModItems.BROOM.get())) {
			GrainTool.configure(stack, size);
		}
	}

	public record Action(int actor, int kind, Vec3 position, Vec3 direction, int value, int extra) implements CustomPacketPayload {
		private static final Type<Action> TYPE = new Type<>(YearEcho.identifier("loose_action"));
		private static final StreamCodec<FriendlyByteBuf, Action> CODEC = StreamCodec.of((buffer, action) -> {
			buffer.writeVarInt(action.actor);
			buffer.writeByte(action.kind);
			Vec3.STREAM_CODEC.encode(buffer, action.position);
			Vec3.STREAM_CODEC.encode(buffer, action.direction);
			buffer.writeVarInt(action.value);
			buffer.writeVarInt(action.extra);
		}, buffer -> new Action(buffer.readVarInt(), buffer.readByte(), Vec3.STREAM_CODEC.decode(buffer), Vec3.STREAM_CODEC.decode(buffer),
				buffer.readVarInt(), buffer.readVarInt()));
		@Override public Type<Action> type() { return TYPE; }
		public static void register(RegisterPayloadHandlersEvent event, IPayloadHandler<Action> handler) {
			event.registrar("1").playToClient(TYPE, CODEC, handler);
		}
	}

	static void emit(ServerLevel level, Player player, InteractionHand hand, int count, boolean toss) {
		if (hand != InteractionHand.MAIN_HAND) return;
		var material = GrainTool.output(player.getOffhandItem());
		if (material.isAir()) {
			player.sendOverlayMessage(Component.translatable("grain.yearecho.sample"));
			player.stopUsingItem();
			return;
		}
		Vec3 direction = player.getLookAngle();
		Vec3 side = Vec3.directionFromRotation(0, player.getYRot() + 90);
		boolean right = (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT);
		Vec3 eye = player.getEyePosition();
		Vec3 tip = eye.add(direction.scale(.75)).add(side.scale(right ? .22 : -.22)).add(0, -.24, 0);
		var hit = level.clip(new ClipContext(eye, tip, ClipContext.Block.COLLIDER,
				ClipContext.Fluid.NONE, player));
		if (hit.getType() == HitResult.Type.BLOCK) tip = hit.getLocation().lerp(eye, .22);
		int state = Block.getId(material);
		send(level, player, toss ? TOSS : SPRINKLE, tip, state, count);
	}

	static void send(ServerLevel level, Player player, int kind, Vec3 position, int value, int extra) {
		Vec3 direction = kind == SWEEP ? Vec3.directionFromRotation(0, player.getYRot()) : player.getLookAngle();
		PacketDistributor.sendToPlayersNear(level, null, position.x, position.y, position.z, 64,
				new Action(player.getId(), kind, position, direction, value, extra));
	}
}
