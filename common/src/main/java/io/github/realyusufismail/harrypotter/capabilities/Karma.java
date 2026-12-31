package io.github.realyusufismail.harrypotter.capabilities;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record Karma(int karma, int unforgivableCount) {
    private static final String ID = "harrypottermod:karma";
    public static final int MIN_KARMA = -100;
    public static final int MAX_KARMA = 100;
    public static final int DARK_WIZARD_THRESHOLD = -30;
    public static final int LIGHT_WIZARD_THRESHOLD = 30;
    public static final int HEALTH_PENALTY_PER_CURSE = 1;
    public static final Karma NEUTRAL = new Karma(0, 0);

    public static final Codec<Karma> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            SavedFields.field(ID, "karma", Codec.INT, 0).forGetter(Karma::karma),
            SavedFields.field(ID, "unforgivableCount", Codec.INT, 0).forGetter(Karma::unforgivableCount)
    ).apply(instance, Karma::new));

    public Karma withKarma(int amount) {
        return new Karma(Math.max(MIN_KARMA, Math.min(amount, MAX_KARMA)), unforgivableCount);
    }

    public Karma afterUnforgivableCurse(int karmaChange) {
        return new Karma(karma, unforgivableCount + 1).withKarma(karma + karmaChange);
    }

    public int healthPenalty() {
        return unforgivableCount * HEALTH_PENALTY_PER_CURSE;
    }
}
