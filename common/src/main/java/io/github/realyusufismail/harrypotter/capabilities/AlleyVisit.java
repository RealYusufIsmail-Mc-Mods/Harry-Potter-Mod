package io.github.realyusufismail.harrypotter.capabilities;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.realyusufismail.harrypotter.alley.WayBack;

import java.util.Optional;

public record AlleyVisit(Optional<WayBack> wayBack, int streetVersion) {
    public static final AlleyVisit NEVER = new AlleyVisit(Optional.empty(), 1);

    public static final Codec<AlleyVisit> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            WayBack.CODEC.lenientOptionalFieldOf("way_back").forGetter(AlleyVisit::wayBack),
            Codec.INT.lenientOptionalFieldOf("street_version", 1).forGetter(AlleyVisit::streetVersion)
    ).apply(instance, AlleyVisit::new));
}
