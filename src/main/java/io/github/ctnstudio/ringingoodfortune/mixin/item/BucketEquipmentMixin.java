package io.github.ctnstudio.ringingoodfortune.mixin.item;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BucketItem.class)
public abstract class BucketEquipmentMixin extends Item {
    private BucketEquipmentMixin(Properties properties) {
        super(properties);
    }

    @Override
    @Nullable
    public EquipmentSlot getEquipmentSlot(ItemStack stack) {
        if (stack.is(Items.BUCKET)) {
            return EquipmentSlot.HEAD;
        }
        return super.getEquipmentSlot(stack);
    }
}
