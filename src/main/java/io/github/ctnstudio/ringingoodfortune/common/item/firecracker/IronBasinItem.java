package io.github.ctnstudio.ringingoodfortune.common.item.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class IronBasinItem extends BlockItem {
    public IronBasinItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    @Nullable
    public EquipmentSlot getEquipmentSlot(ItemStack stack) {
        return EquipmentSlot.HEAD;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        Block block = level.getBlockState(pos).getBlock();
        boolean isFirecracker = block instanceof FirecrackerBlock;
        boolean isTnt = block instanceof TntBlock;
        boolean forceEntity = player != null && player.isShiftKeyDown();

        if (isFirecracker || isTnt || forceEntity) {
            if (level instanceof ServerLevel server) {
                Vec3 spawnPos = computeEntitySpawnPos(pos, context.getClickedFace(), isFirecracker, isTnt);
                FlyingBasinEntity basin = new FlyingBasinEntity(ModEntityTypes.FLYING_BASIN.get(), server);
                basin.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
                basin.setBucket(false);
                basin.setInverted(true);
                if (server.addFreshEntity(basin)) {
                    if (player == null || !player.getAbilities().instabuild) {
                        context.getItemInHand().shrink(1);
                    }
                    server.playSound(null, pos, SoundEvents.LANTERN_PLACE, SoundSource.BLOCKS, 0.9F, 0.85F);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return super.useOn(context);
    }

    public static Vec3 computeEntitySpawnPos(BlockPos pos, Direction face, boolean isFirecracker, boolean isTnt) {
        if (isFirecracker) {
            return new Vec3(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        }
        if (isTnt || face == Direction.UP) {
            return new Vec3(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
        }
        BlockPos adjacent = pos.relative(face);
        return new Vec3(adjacent.getX() + 0.5, adjacent.getY(), adjacent.getZ() + 0.5);
    }
}
