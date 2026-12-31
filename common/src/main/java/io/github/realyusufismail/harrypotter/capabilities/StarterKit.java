package io.github.realyusufismail.harrypotter.capabilities;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record StarterKit(boolean firstJoinDone, boolean handbookReceived) {
    private static final String ID = "harrypottermod:starter_kit";
    public static final StarterKit NOT_GIVEN = new StarterKit(false, false);

    public static final Codec<StarterKit> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            SavedFields.field(ID, "first_join", Codec.BOOL, false).forGetter(StarterKit::firstJoinDone),
            SavedFields.field(ID, "received_handbook", Codec.BOOL, false).forGetter(StarterKit::handbookReceived)
    ).apply(instance, StarterKit::new));
}
