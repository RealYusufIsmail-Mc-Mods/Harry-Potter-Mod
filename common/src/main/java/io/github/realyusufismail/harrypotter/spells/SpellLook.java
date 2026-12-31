package io.github.realyusufismail.harrypotter.spells;

import java.util.Locale;
import java.util.Optional;

public enum SpellLook {
    LUMOS, NOX, LUMOS_MAXIMA, LUMOS_SOLEM, ACCIO, WINGARDIUM_LEVIOSA, ALOHOMORA, REPARO, AGUAMENTI, APARECIUM,
    STUPEFY, EXPELLIARMUS, PETRIFICUS_TOTALUS, INCENDIO, OBLIVIATE, PROTEGO, EPISKEY, REDUCTO, SECTUMSEMPRA,
    AVADA_KEDAVRA;

    public String spellId() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Optional<SpellLook> of(String spellId) {
        for (SpellLook look : values()) {
            if (look.spellId().equals(spellId)) {
                return Optional.of(look);
            }
        }
        return Optional.empty();
    }
}
