package io.github.realyusufismail.harrypotter.spells;

import net.minecraft.network.chat.Component;
import io.github.realyusufismail.harrypotter.spells.impl.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Central registry for all spells in the mod.
 */
public class SpellRegistry {
    private static final Map<String, Spell> SPELLS = new LinkedHashMap<>();

    // ========== Utility/Charm Spells ==========
    public static final Spell LUMOS = register(new LumosSpell());
    public static final Spell NOX = register(new NoxSpell());
    public static final Spell LUMOS_MAXIMA = register(new LumosMaximaSpell());
    public static final Spell LUMOS_SOLEM = register(new LumosSolemSpell());
    public static final Spell ACCIO = register(new AccioSpell());
    public static final Spell WINGARDIUM_LEVIOSA = register(new WingardiumLeviosaSpell());
    public static final Spell ALOHOMORA = register(new AlohomoraSpell());
    public static final Spell REPARO = register(new ReparoSpell());
    public static final Spell AGUAMENTI = register(new AguamentiSpell());
    public static final Spell APARECIUM = register(new ApareciumSpell());

    // ========== Combat/Jinx Spells ==========
    public static final Spell STUPEFY = register(new StupefySpell());
    public static final Spell EXPELLIARMUS = register(new ExpelliarmusSpell());
    public static final Spell PETRIFICUS_TOTALUS = register(new PetrificusTotalusSpell());
    public static final Spell INCENDIO = register(new IncendioSpell());
    public static final Spell OBLIVIATE = register(new ObliviateSpell());

    // ========== Defensive Spells ==========
    public static final Spell PROTEGO = register(new ProtegoSpell());

    // ========== Healing Spells ==========
    public static final Spell EPISKEY = register(new EpiskeySpell());

    // ========== Dark Curses ==========
    public static final Spell REDUCTO = register(new ReductoSpell());
    public static final Spell SECTUMSEMPRA = register(new SectumsempraSpell());

    // ========== Unforgivable Curses ==========
    public static final Spell AVADA_KEDAVRA = register(new AvadaKedavraSpell());

    private static Spell register(Spell spell) {
        SPELLS.put(spell.getName(), spell);
        return spell;
    }

    public static Optional<Spell> getSpell(String name) {
        return Optional.ofNullable(SPELLS.get(name));
    }

    public static Component getDisplayName(String name) {
        return getSpell(name).map(Spell::getDisplayName).orElseGet(() -> Component.literal(name));
    }

    public static Map<String, Spell> getAllSpells() {
        return SPELLS;
    }
}

