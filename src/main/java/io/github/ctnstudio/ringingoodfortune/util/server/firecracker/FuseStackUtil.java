package io.github.ctnstudio.ringingoodfortune.util.server.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerContainerIndex;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class FuseStackUtil {
    private FuseStackUtil() {}

    public static @Nullable FuseState explosiveFuse(ItemStack stack) {
        return FirecrackerContainerIndex.isExplosiveStack(stack) ? stack.get(ModDataComponents.FUSE.get()) : null;
    }

    public static @Nullable FuseState fuse(ItemStack stack) {
        return stack.getItem() instanceof SparklerItem
                ? stack.get(ModDataComponents.FUSE.get())
                : explosiveFuse(stack);
    }

    public static ItemStack igniteForChain(ServerLevel level, ItemStack stack, @Nullable UUID owner) {
        long now = FuseState.now(level);
        int blastDuration = FuseState.DEFAULT_BLAST_DURATION;
        FuseState existing = stack.get(ModDataComponents.FUSE.get());
        FuseState next;
        if (existing != null && existing.deadline() <= now + blastDuration) {
            if (existing.wasEnvironmentExposed()) {
                return stack;
            }
            next = existing;
        } else if (existing != null) {
            next = existing.owner() == null && owner != null
                    ? new FuseState(existing.id(), existing.duration(), now + blastDuration, owner)
                    : existing.withRemaining(now, blastDuration);
        } else {
            int duration = FirecrackerItem.isMatchCracker(stack)
                    ? FuseState.MATCH_CRACKER_DURATION : FuseState.STANDARD_DURATION;
            next = FuseState.ignite(level, owner, duration).withRemaining(now, blastDuration);
        }
        ItemStack lit = stack.copy();
        lit.set(ModDataComponents.FUSE.get(), next.withEnvironmentExposed(true));
        return lit;
    }

    public static boolean consume(ItemStack stack, @Nullable FuseState fuse, long now, Set<UUID> consumed,
                                  Consumer<ItemStack> write, Consumer<FuseState> trigger) {
        if (fuse == null || !fuse.isDue(now)) {
            return false;
        }

        boolean first = consumed.add(fuse.id());
        ItemStack remainder = FirecrackerContainerIndex.isExplosiveStack(stack)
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
