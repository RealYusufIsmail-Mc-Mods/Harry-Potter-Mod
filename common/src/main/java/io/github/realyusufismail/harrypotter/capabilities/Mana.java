package io.github.realyusufismail.harrypotter.capabilities;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record Mana(int mana, int maxMana) {
    public static final int DEFAULT_MAX = 100;
    public static final Mana DEFAULT = new Mana(DEFAULT_MAX, DEFAULT_MAX);

    public static final Codec<Mana> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.lenientOptionalFieldOf("mana", DEFAULT_MAX).forGetter(Mana::mana),
            Codec.INT.lenientOptionalFieldOf("maxMana", DEFAULT_MAX).forGetter(Mana::maxMana)
    ).apply(instance, Mana::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, Mana> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Mana::mana,
            ByteBufCodecs.VAR_INT, Mana::maxMana,
            Mana::new);

    public Mana withMana(int amount) {
        return new Mana(Math.max(0, Math.min(amount, maxMana)), maxMana);
    }

    public Mana withMaxMana(int amount) {
        int max = Math.max(0, amount);
        return new Mana(Math.min(mana, max), max);
    }
}
