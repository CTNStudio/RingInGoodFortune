package io.github.ctnstudio.ringingoodfortune.mixin.entity;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerGamePacketListenerImpl.class)
public interface ServerPlayerTeleportSequenceAccessor {
    @Accessor("awaitingTeleport")
    int ringInGoodFortune$getTeleportSequence();
}
