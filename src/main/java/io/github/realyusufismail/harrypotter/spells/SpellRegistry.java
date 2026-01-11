package io.github.realyusufismail.harrypotter.spells;

import io.github.realyusufismail.harrypotter.spells.impl.AccioSpell;
import io.github.realyusufismail.harrypotter.spells.impl.AvadaKedavraSpell;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;
import io.github.realyusufismail.harrypotter.spells.impl.NoxSpell;
import io.github.realyusufismail.harrypotter.spells.impl.StupefySpell;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Central registry for all spells in the mod.
 */
public class SpellRegistry {
    private static final Map<String, Spell> SPELLS = new HashMap<>();

    // Register all spells here
    public static final Spell LUMOS = register(new LumosSpell());
    public static final Spell NOX = register(new NoxSpell());
    public static final Spell ACCIO = register(new AccioSpell());
    public static final Spell STUPEFY = register(new StupefySpell());
    public static final Spell AVADA_KEDAVRA = register(new AvadaKedavraSpell());

    private static Spell register(Spell spell) {
        SPELLS.put(spell.getName(), spell);
        return spell;
    }

    public static Optional<Spell> getSpell(String name) {
        return Optional.ofNullable(SPELLS.get(name));
    }

    public static Map<String, Spell> getAllSpells() {
        return SPELLS;
    }
}

