package io.github.realyusufismail.harrypotter.capabilities;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record StarterKit(boolean firstJoinDone, boolean handbookReceived) {
    public static final StarterKit NOT_GIVEN = new StarterKit(false, false);

    public static final Codec<StarterKit> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.lenientOptionalFieldOf("first_join", false).forGetter(StarterKit::firstJoinDone),
            Codec.BOOL.lenientOptionalFieldOf("received_handbook", false).forGetter(StarterKit::handbookReceived)
    ).apply(instance, StarterKit::new));
}
