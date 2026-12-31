package io.github.realyusufismail.harrypotter.capabilities;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.Optional;
import java.util.UUID;

public record Duel(Optional<UUID> opponent, long startTime) {
    private static final String ID = "harrypottermod:duel";
    public static final Duel NONE = new Duel(Optional.empty(), 0);

    public static final Codec<Duel> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            SavedFields.field(ID, "duelOpponent", UUIDUtil.CODEC).forGetter(Duel::opponent),
            SavedFields.field(ID, "duelStartTime", Codec.LONG, 0L).forGetter(Duel::startTime)
    ).apply(instance, Duel::new));
}
