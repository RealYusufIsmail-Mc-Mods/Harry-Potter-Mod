package io.github.realyusufismail.harrypotter.items;

import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;

import java.util.Optional;

public record WandHint(Spell spell, boolean putsOut, boolean tooLittleMana) {
    public record State(boolean enabled, boolean holdsWand, boolean hideGui, boolean debugScreen, boolean spectator,
                        boolean otherScreen, String selected, boolean knowsSelected, boolean lumosLit, int mana,
                        boolean creative) {
    }

    public static Optional<WandHint> of(State state) {
        if (!state.enabled() || !state.holdsWand() || state.hideGui() || state.debugScreen() || state.spectator()
                || state.otherScreen()) {
            return Optional.empty();
        }
        Spell spell = state.knowsSelected() ? SpellRegistry.getSpell(state.selected()).orElse(null) : null;
        if (spell == null) {
            return Optional.of(new WandHint(null, false, false));
        }
        boolean putsOut = spell == SpellRegistry.LUMOS && state.lumosLit();
        boolean tooLittle = !putsOut && !state.creative() && state.mana() < spell.getManaCost();
        return Optional.of(new WandHint(spell, putsOut, tooLittle));
    }
}
