package io.github.realyusufismail.harrypotter.capabilities;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.Optional;
import java.util.UUID;

public record Duel(Optional<UUID> opponent, long startTime) {
    public static final Duel NONE = new Duel(Optional.empty(), 0);

    public static final Codec<Duel> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.lenientOptionalFieldOf("duelOpponent").forGetter(Duel::opponent),
            Codec.LONG.lenientOptionalFieldOf("duelStartTime", 0L).forGetter(Duel::startTime)
    ).apply(instance, Duel::new));
}
