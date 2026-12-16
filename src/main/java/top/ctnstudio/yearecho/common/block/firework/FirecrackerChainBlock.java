package top.ctnstudio.yearecho.common.block.firework;

import top.ctnstudio.yearecho.common.decoration.IncenseItem;
import top.ctnstudio.yearecho.server.firecracker.PyroProgress;
import top.ctnstudio.yearecho.common.resource.FireworkLocators;
import top.ctnstudio.yearecho.registry.YearEchoSounds;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.yearecho.common.block.geo.GeoPropBlock;
import top.ctnstudio.yearecho.common.entity.firework.FirecrackerChainEntity;
import top.ctnstudio.yearecho.network.clientbound.FirecrackerBurstPayload.Style;
import top.ctnstudio.yearecho.registry.YearEchoEntityTypes;
import top.ctnstudio.yearecho.server.firecracker.FirecrackerExplosion;
import top.ctnstudio.yearecho.server.firecracker.FirecrackerScheduler;
import top.ctnstudio.yearecho.util.firecracker.FuseIgnitionUtil;

import java.util.UUID;

public class FirecrackerChainBlock extends GeoPropBlock {
	public static final MapCodec<FirecrackerChainBlock> CODEC = simpleCodec(FirecrackerChainBlock::new);

	public FirecrackerChainBlock(BlockBehaviour.Properties properties) {
		super(properties, Block.box(4, 0, 4, 12, 16, 12));
	}

	public static void spawnBurningString(ServerLevel server, Vec3 bottomCenter, UUID owner) {
		FirecrackerChainEntity entity = new FirecrackerChainEntity(YearEchoEntityTypes.FIRECRACKER_CHAIN.get(), server);
		entity.setPos(bottomCenter.x, bottomCenter.y, bottomCenter.z);
		entity.setOldPosAndRot();
		if (server.addFreshEntity(entity)) {
			entity.ignite(server, owner);
		} else {
			triggerFirecrackerString(server, bottomCenter.add(0.0, 0.5, 0.0), owner);
		}
	}

	public static void trigger(ServerLevel server, Vec3 origin, UUID owner) {
		YearEchoSounds.ignite(server, origin);
		triggerFirecrackerString(server, origin, owner);
	}

	private static void triggerFirecrackerString(ServerLevel server, Vec3 origin, UUID owner) {
		PyroProgress.stringPop(server, null, owner);
		Vec3 base = origin.add(0, -0.5, 0);
		for (int index = 0; index < FireworkLocators.BURSTS.size(); index++) {
			int delay = index * FirecrackerChainEntity.STRING_POP_INTERVAL_TICKS;
			Vec3 pos = base.add(FireworkLocators.BURSTS.get(index));
			boolean finale = index == FireworkLocators.BURSTS.size() - 1;
			scheduleDelayed(server, delay, () -> FirecrackerExplosion.burstLight(server, pos, null, owner,
					finale ? Style.STRING_FINALE : Style.STRING_POP));
		}
	}

	private static void scheduleDelayed(ServerLevel server, int delayTicks, Runnable action) {
		if (delayTicks <= 0) {
			action.run();
			return;
		}
		FirecrackerScheduler.queue(server, () -> scheduleDelayed(server, delayTicks - 1, action));
	}

	@Override
	protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	@Override
	protected boolean canSurvive(@NotNull BlockState state, @NotNull LevelReader level, BlockPos pos) {
		return Block.canSupportCenter(level, pos.below(), Direction.UP);
	}

	@Override
	protected @NotNull BlockState updateShape(
			@NotNull BlockState state,
			@NotNull Direction direction,
			@NotNull BlockState neighborState,
			@NotNull LevelAccessor level,
			@NotNull BlockPos pos,
			@NotNull BlockPos neighborPos) {
		if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
	}

	@Override
	protected @NotNull ItemInteractionResult useItemOn(
			@NotNull ItemStack stack,
			@NotNull BlockState state,
			@NotNull Level level,
			@NotNull BlockPos pos,
			@NotNull Player player,
			@NotNull InteractionHand hand,
			@NotNull BlockHitResult hit) {
		if (!FuseIgnitionUtil.isIgniter(stack)) {
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		}

		if (level instanceof ServerLevel server) {
			if (!server.removeBlock(pos, false)) {
				return ItemInteractionResult.FAIL;
			}
			if (IncenseItem.isLit(stack)) IncenseItem.litCracker(player);
			FuseIgnitionUtil.consumeIgniter(player, hand, stack);
			spawnBurningString(server, Vec3.atBottomCenterOf(pos), player.getUUID());
		}

		return ItemInteractionResult.sidedSuccess(level.isClientSide);
	}
}
