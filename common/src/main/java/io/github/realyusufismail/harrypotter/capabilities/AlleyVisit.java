package io.github.realyusufismail.harrypotter.capabilities;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.realyusufismail.harrypotter.alley.WayBack;

import java.util.Optional;

public record AlleyVisit(Optional<WayBack> wayBack, int streetVersion) {
    private static final String ID = "harrypottermod:alley";
    public static final AlleyVisit NEVER = new AlleyVisit(Optional.empty(), 1);

    public static final Codec<AlleyVisit> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            SavedFields.field(ID, "way_back", WayBack.CODEC).forGetter(AlleyVisit::wayBack),
            SavedFields.field(ID, "street_version", Codec.INT, 1).forGetter(AlleyVisit::streetVersion)
    ).apply(instance, AlleyVisit::new));
}
