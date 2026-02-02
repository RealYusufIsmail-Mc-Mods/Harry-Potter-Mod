package io.github.realyusufismail.harrypotter.capabilities;

import io.github.realyusufismail.harrypotter.core.init.HarryPotterAttachments;
import net.minecraft.world.entity.player.Player;

/**
 * Helper class for accessing wizard stats capability.
 */
public class WizardStatsHelper {

    public static WizardStatsCapability getStats(Player player) {
        return player.getData(HarryPotterAttachments.WIZARD_STATS);
    }

    public static int getDuelsWon(Player player) {
        return getStats(player).getDuelsWon();
    }

    public static int getDuelsLost(Player player) {
        return getStats(player).getDuelsLost();
    }

    public static int getSpellsCast(Player player) {
        return getStats(player).getSpellsCast();
    }

    public static String getTitle(Player player) {
        return getStats(player).getCurrentTitle();
    }

    public static void recordDuelWin(Player player) {
        getStats(player).incrementDuelsWon();
    }

    public static void recordDuelLoss(Player player) {
        getStats(player).incrementDuelsLost();
    }

    public static void recordSpellCast(Player player, String spellName) {
        getStats(player).incrementSpellUse(spellName);
    }

    public static void recordMagicKill(Player player) {
        getStats(player).incrementKillsWithMagic();
    }

    public static boolean isInDuel(Player player) {
        return getStats(player).isInDuel();
    }

    public static void startDuel(Player player, Player opponent) {
        getStats(player).startDuel(opponent.getUUID());
        getStats(opponent).startDuel(player.getUUID());
    }

    public static void endDuel(Player player) {
        getStats(player).endDuel();
    }

    public static boolean hasMasteredSpell(Player player, String spellName) {
        return getStats(player).hasMasteredSpell(spellName);
    }
}
