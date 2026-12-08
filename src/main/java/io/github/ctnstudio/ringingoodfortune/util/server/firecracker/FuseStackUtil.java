package io.github.ctnstudio.ringingoodfortune.util.server.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class FuseStackUtil {
    private FuseStackUtil() {}

    public static @Nullable FuseState firecrackerFuse(ItemStack stack) {
        return stack.getItem() instanceof FirecrackerItem ? stack.get(ModDataComponents.FUSE.get()) : null;
    }

    public static @Nullable FuseState fuse(ItemStack stack) {
        return stack.getItem() instanceof SparklerItem
                ? stack.get(ModDataComponents.FUSE.get())
                : firecrackerFuse(stack);
    }

    public static boolean consume(ItemStack stack, @Nullable FuseState fuse, long now, Set<UUID> consumed,
                                  Consumer<ItemStack> write, Consumer<FuseState> trigger) {
        if (fuse == null || !fuse.isDue(now)) {
            return false;
        }

        boolean first = consumed.add(fuse.id());
        ItemStack remainder = stack.getItem() instanceof FirecrackerItem
                ? ItemStack.EMPTY
                : stack.copyWithCount(stack.getCount() - 1);
        if (!remainder.isEmpty()) {
            remainder.remove(ModDataComponents.FUSE.get());
        }

        write.accept(remainder);
        if (first) {
            trigger.accept(fuse);
        }
        return true;
    }
}
