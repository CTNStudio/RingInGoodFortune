package io.github.ctnstudio.ringingoodfortune.common.item.firecracker;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class IronBasinItem extends Item {
    public IronBasinItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    @Nullable
    public EquipmentSlot getEquipmentSlot(ItemStack stack) {
        return EquipmentSlot.HEAD;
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
