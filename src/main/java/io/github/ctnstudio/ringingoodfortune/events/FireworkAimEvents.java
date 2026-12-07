package io.github.ctnstudio.ringingoodfortune.events;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FireworkCarrierEntity;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
public final class FireworkAimEvents {
    public static final String SELECTED_KEY = "message.ring_in_good_fortune.firework_aim.selected";
    public static final String CONFIRMED_KEY = "message.ring_in_good_fortune.firework_aim.confirmed";
    public static final String CANCELLED_KEY = "message.ring_in_good_fortune.firework_aim.cancelled";
    private static final long SELECTION_TICKS = 200L;
    private static final Map<UUID, Selection> SERVER_SELECTIONS = new HashMap<>();
    private static @Nullable Selection clientSelection;

    private FireworkAimEvents() {}

    public static void select(Player player, FireworkCarrierEntity firework) {
        if (!canAimAt(player, firework)) {
            return;
        }
        Selection old = player.level().isClientSide() ? clientSelection : SERVER_SELECTIONS.get(player.getUUID());
        boolean cancel = target(player, old) == firework;
        Selection selected = cancel ? null : new Selection(player, firework);
        if (player.level().isClientSide()) {
            clientSelection = selected;
        } else if (cancel) {
            SERVER_SELECTIONS.remove(player.getUUID());
            notifyCancelled(player);
        } else {
            SERVER_SELECTIONS.put(player.getUUID(), selected);
            player.displayClientMessage(Component.translatableWithFallback(SELECTED_KEY,
                    "Firework selected. Look where it should launch and use the stick again."), true);
        }
    }

    public static boolean takeClientSelection(Player player) {
        if (target(player, clientSelection) == null) {
            return false;
        }
        clientSelection = null;
        return true;
    }

    public static void confirm(ServerPlayer player, float yaw, float pitch) {
        Selection selected = SERVER_SELECTIONS.remove(player.getUUID());
        if (selected == null) {
            return;
        }
        FireworkCarrierEntity target = target(player, selected);
        if (target == null || !Float.isFinite(yaw) || !Float.isFinite(pitch) || pitch < -90.0F || pitch > 90.0F) {
            notifyCancelled(player);
            return;
        }
        target.aimBarrel(Vec3.directionFromRotation(pitch, Mth.wrapDegrees(yaw)));
        player.displayClientMessage(Component.translatableWithFallback(CONFIRMED_KEY, "Firework direction set."), true);
    }

    @SubscribeEvent
    public static void playerTicked(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player instanceof ServerPlayer) {
            Selection selected = SERVER_SELECTIONS.get(player.getUUID());
            if (selected != null && target(player, selected) == null) {
                SERVER_SELECTIONS.remove(player.getUUID());
                notifyCancelled(player);
            }
        } else if (clientSelection != null && clientSelection.belongsTo(player) && target(player, clientSelection) == null) {
            clientSelection = null;
        }
    }

    @SubscribeEvent
    public static void playerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SERVER_SELECTIONS.remove(player.getUUID());
        }
    }

    private static void notifyCancelled(Player player) {
        player.displayClientMessage(Component.translatableWithFallback(CANCELLED_KEY, "Firework selection cleared."), true);
    }

    private static @Nullable FireworkCarrierEntity target(Player player, @Nullable Selection selected) {
        Level level = player.level();
        if (selected == null || !selected.belongsTo(player) || selected.level.get() != level
                || level.getGameTime() >= selected.expiresAt) {
            return null;
        }
        if (level.getEntity(selected.entityId) instanceof FireworkCarrierEntity firework
                && firework.getUUID().equals(selected.entityUuid) && canAimAt(player, firework)) {
            return firework;
        }
        return null;
    }

    private static boolean canAimAt(Player player, FireworkCarrierEntity firework) {
        if (!player.isAlive() || player.isSpectator() || !player.getMainHandItem().is(Items.STICK)
                || firework.level() != player.level() || !firework.isAlive() || firework.isIgnited()) {
            return false;
        }
        double range = player.entityInteractionRange();
        return EntityContactBoxes.at(firework).bounds().distanceToSqr(player.getEyePosition()) <= range * range;
    }

    private static final class Selection {
        private final UUID playerId;
        private final WeakReference<Level> level;
        private final int entityId;
        private final UUID entityUuid;
        private final long expiresAt;

        private Selection(Player player, FireworkCarrierEntity firework) {
            this.playerId = player.getUUID();
            this.level = new WeakReference<>(firework.level());
            this.entityId = firework.getId();
            this.entityUuid = firework.getUUID();
            this.expiresAt = firework.level().getGameTime() + SELECTION_TICKS;
        }

        private boolean belongsTo(Player player) {
            return playerId.equals(player.getUUID());
        }
    }
}
