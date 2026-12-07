package io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public record FuseState(UUID id, int duration, long deadline, @Nullable UUID owner) {
    public static final int STANDARD_DURATION = 100;
    public static final Codec<FuseState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(FuseState::id),
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("duration").forGetter(FuseState::duration),
            Codec.LONG.fieldOf("deadline").forGetter(FuseState::deadline),
            UUIDUtil.CODEC.optionalFieldOf("owner").forGetter(state -> Optional.ofNullable(state.owner()))
    ).apply(instance, (id, duration, deadline, owner) -> new FuseState(id, duration, deadline, owner.orElse(null))));

    public static long now(ServerLevel level) {
        return level.getServer().overworld().getGameTime();
    }

    public static FuseState ignite(ServerLevel level, @Nullable UUID owner) {
        return new FuseState(UUID.randomUUID(), STANDARD_DURATION, now(level) + STANDARD_DURATION, owner);
    }

    public boolean isDue(long now) {
        return now >= deadline;
    }

    public int remaining(long now) {
        return isDue(now) ? 0 : (int) Math.min(duration, deadline - now);
    }

    public FuseState withRemaining(long now, int remaining) {
        return new FuseState(id, duration, now + Math.clamp(remaining, 0, duration), owner);
    }
}
