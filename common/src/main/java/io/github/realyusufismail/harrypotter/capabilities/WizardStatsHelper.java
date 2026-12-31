package io.github.realyusufismail.harrypotter.capabilities;

import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public class WizardStatsHelper {

    public static WizardStats getStats(Player player) {
        return WizardDataTypes.STATS.get(player);
    }

    public static int getDuelsWon(Player player) {
        return getStats(player).duelsWon();
    }

    public static int getDuelsLost(Player player) {
        return getStats(player).duelsLost();
    }

    public static int getSpellsCast(Player player) {
        return getStats(player).spellsCast();
    }

    public static String getTitle(Player player) {
        return getStats(player).currentTitle();
    }

    public static void recordDuelWin(Player player) {
        WizardDataTypes.STATS.update(player, WizardStats::withDuelWon);
    }

    public static void recordDuelLoss(Player player) {
        WizardDataTypes.STATS.update(player, WizardStats::withDuelLost);
    }

    public static void recordSpellCast(Player player, String spellName) {
        WizardDataTypes.STATS.update(player, stats -> stats.withSpellUse(spellName));
    }

    public static void recordMagicKill(Player player) {
        WizardDataTypes.STATS.update(player, WizardStats::withMagicKill);
    }

    public static boolean isInDuel(Player player) {
        return WizardDataTypes.DUEL.get(player).opponent().isPresent();
    }

    public static @Nullable UUID getDuelOpponent(Player player) {
        return WizardDataTypes.DUEL.get(player).opponent().orElse(null);
    }

    public static void startDuel(Player player, Player opponent) {
        long now = System.currentTimeMillis();
        WizardDataTypes.DUEL.set(player, new Duel(Optional.of(opponent.getUUID()), now));
        WizardDataTypes.DUEL.set(opponent, new Duel(Optional.of(player.getUUID()), now));
    }

    public static void endDuel(Player player) {
        WizardDataTypes.DUEL.set(player, Duel.NONE);
    }

    public static boolean hasMasteredSpell(Player player, String spellName) {
        return getStats(player).spellMastery(spellName) >= 50;
    }
}
