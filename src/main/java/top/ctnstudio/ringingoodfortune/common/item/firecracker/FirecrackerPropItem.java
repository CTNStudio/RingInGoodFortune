package top.ctnstudio.ringingoodfortune.common.item.firecracker;

import top.ctnstudio.ringingoodfortune.registry.ModCommonItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.common.gameplay.placement.PropPlacement;

public class FirecrackerPropItem extends BlockItem {
	public FirecrackerPropItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public final @NotNull InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (player == null || player.isShiftKeyDown() || player.getOffhandItem().is(ModCommonItemTags.SLIME_BALLS)) {
			return InteractionResult.PASS;
		}

		BlockHitResult hit = new BlockHitResult(
				context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside());
		return PropPlacement.place(player, context.getHand(), hit);
	}

	@Override
	public final @NotNull InteractionResult place(@NotNull BlockPlaceContext context) {
		return InteractionResult.PASS;
	}
}
