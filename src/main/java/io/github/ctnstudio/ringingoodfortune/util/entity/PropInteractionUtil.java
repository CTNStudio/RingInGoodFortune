package io.github.ctnstudio.ringingoodfortune.util.entity;

import io.github.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import org.jetbrains.annotations.Nullable;

public final class PropInteractionUtil {
    public static boolean canRecover(Player player, InteractionHand hand) {
        return !player.isSpectator() && player.isShiftKeyDown() && hasEmptyInteractionHand(player, hand);
    }

    public static boolean hasEmptyInteractionHand(Player player, InteractionHand hand) {
        return player.getItemInHand(hand).isEmpty()
                && (hand == InteractionHand.MAIN_HAND || player.getMainHandItem().isEmpty());
    }

    public static boolean hasPendingOffhandIgnition(Player player, InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND && player.getMainHandItem().isEmpty()
                && FuseIgnitionUtil.isIgniter(player.getOffhandItem());
    }

    public static InteractionResult recover(Entity prop, Player player, InteractionHand hand, ItemStack item,
            SoundEvent sound, float volume, float pitch) {
        if (prop.isRemoved() || !canRecover(player, hand)) {
            return InteractionResult.PASS;
        }

        if (prop.level() instanceof ServerLevel server) {
            prop.discard();
            if (!player.getAbilities().instabuild) {
                player.setItemInHand(hand, item);
            }
            server.playSound(null, prop.getX(), prop.getY(), prop.getZ(), sound, SoundSource.BLOCKS, volume, pitch);
        }
        return InteractionResult.sidedSuccess(prop.level().isClientSide);
    }

    public static void breakByPlayer(Entity prop, Player player, ItemStack item, BlockState equivalent,
            SoundEvent sound, float volume, float pitch) {
        if (!(prop.level() instanceof ServerLevel server) || prop.isRemoved() || player.isSpectator()
                || prop.isInvulnerableTo(server.damageSources().playerAttack(player))) {
            return;
        }

        if (!player.mayBuild() && !player.getMainHandItem().canBreakBlockInAdventureMode(
                new BlockInWorld(server, prop.blockPosition(), false) {
                    @Override
                    public BlockState getState() {
                        return equivalent;
                    }

                    @Override
                    public @Nullable BlockEntity getEntity() {
                        return null;
                    }
                })) {
            return;
        }

        if (!player.getAbilities().instabuild) {
            prop.spawnAtLocation(item);
        }
        server.playSound(null, prop.getX(), prop.getY(), prop.getZ(), sound, SoundSource.BLOCKS, volume, pitch);
        prop.discard();
    }
}
