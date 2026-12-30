package io.github.realyusufismail.harrypotter.util;

import io.github.realyusufismail.harrypotter.capabilities.IManaCapability;
import io.github.realyusufismail.harrypotter.capabilities.ManaCapability;
import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeCapability;
import io.github.realyusufismail.harrypotter.capabilities.WizardData;

import net.minecraft.world.entity.player.Player;

/**
 * Helper class for accessing player capabilities.
 */
public class PlayerDataHelper {

    public static IManaCapability getMana(Player player) {
        return WizardData.get(player).getMana();
    }

    public static SpellKnowledgeCapability getSpellKnowledge(Player player) {
        return WizardData.get(player).getSpellKnowledge();
    }

    /**
     * Give the player starter spells when they first join.
     */
    public static void initializeNewPlayer(Player player) {
        SpellKnowledgeCapability knowledge = getSpellKnowledge(player);

        // Start with basic light spells (Lumos and Nox are paired)
        knowledge.learnSpell("lumos");
        knowledge.learnSpell("nox");

        // Start with full mana
        IManaCapability mana = getMana(player);
        mana.setMana(mana.getMaxMana());
    }
}

