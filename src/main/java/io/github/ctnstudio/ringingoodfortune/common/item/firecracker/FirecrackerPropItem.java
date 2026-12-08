package io.github.ctnstudio.ringingoodfortune.common.item.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.gameplay.placement.PropPlacement;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;

public class FirecrackerPropItem extends BlockItem {
    public FirecrackerPropItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public final InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isShiftKeyDown() || player.getOffhandItem().is(Items.SLIME_BALL)) {
            return InteractionResult.PASS;
        }

        BlockHitResult hit = new BlockHitResult(
                context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside());
        return PropPlacement.place(player, context.getHand(), hit)
                ? InteractionResult.sidedSuccess(context.getLevel().isClientSide())
                : InteractionResult.PASS;
    }

    @Override
    public final InteractionResult place(BlockPlaceContext context) {
        return InteractionResult.PASS;
    }
}
