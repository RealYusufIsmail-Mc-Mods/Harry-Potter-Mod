package io.github.realyusufismail.harrypotter.capabilities;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

import java.util.UUID;

/**
 * Tracks wizard statistics for dueling and progression.
 */
public class WizardStatsCapability implements INBTSerializable<CompoundTag> {

    // Dueling stats
    private int duelsWon = 0;
    private int duelsLost = 0;
    private int spellsCast = 0;
    private int killsWithMagic = 0;

    // Spell mastery tracking
    private int lumosUses = 0;
    private int stupefyUses = 0;
    private int protegoUses = 0;
    private int expelliarmusUses = 0;
    private int accioUses = 0;

    // Title tracking
    private String currentTitle = "Apprentice Wizard";

    // Active duel tracking
    private UUID duelOpponent = null;
    private long duelStartTime = 0;
    private boolean inDuel = false;

    public int getDuelsWon() {
        return duelsWon;
    }

    public void incrementDuelsWon() {
        this.duelsWon++;
        updateTitle();
    }

    public int getDuelsLost() {
        return duelsLost;
    }

    public void incrementDuelsLost() {
        this.duelsLost++;
    }

    public int getSpellsCast() {
        return spellsCast;
    }

    public void incrementSpellsCast() {
        this.spellsCast++;
        updateTitle();
    }

    public int getKillsWithMagic() {
        return killsWithMagic;
    }

    public void incrementKillsWithMagic() {
        this.killsWithMagic++;
        updateTitle();
    }

    public String getCurrentTitle() {
        return currentTitle;
    }

    public void incrementSpellUse(String spellName) {
        switch (spellName.toLowerCase()) {
            case "lumos" -> lumosUses++;
            case "stupefy" -> stupefyUses++;
            case "protego" -> protegoUses++;
            case "expelliarmus" -> expelliarmusUses++;
            case "accio" -> accioUses++;
        }
        incrementSpellsCast();
    }

    public int getSpellMastery(String spellName) {
        return switch (spellName.toLowerCase()) {
            case "lumos" -> lumosUses;
            case "stupefy" -> stupefyUses;
            case "protego" -> protegoUses;
            case "expelliarmus" -> expelliarmusUses;
            case "accio" -> accioUses;
            default -> 0;
        };
    }

    /**
     * Check if player has mastered a spell (used it 50+ times)
     */
    public boolean hasMasteredSpell(String spellName) {
        return getSpellMastery(spellName) >= 50;
    }

    // Duel management
    public boolean isInDuel() {
        return inDuel;
    }

    public void startDuel(UUID opponent) {
        this.duelOpponent = opponent;
        this.duelStartTime = System.currentTimeMillis();
        this.inDuel = true;
    }

    public void endDuel() {
        this.duelOpponent = null;
        this.duelStartTime = 0;
        this.inDuel = false;
    }

    public UUID getDuelOpponent() {
        return duelOpponent;
    }

    public long getDuelStartTime() {
        return duelStartTime;
    }

    private void updateTitle() {
        // Update title based on achievements
        if (duelsWon >= 100 && spellsCast >= 1000) {
            currentTitle = "Legendary Wizard";
        } else if (duelsWon >= 50 && spellsCast >= 500) {
            currentTitle = "Master Wizard";
        } else if (duelsWon >= 25 && spellsCast >= 200) {
            currentTitle = "Expert Wizard";
        } else if (duelsWon >= 10 && spellsCast >= 100) {
            currentTitle = "Skilled Wizard";
        } else if (spellsCast >= 50) {
            currentTitle = "Journeyman Wizard";
        } else if (spellsCast >= 10) {
            currentTitle = "Novice Wizard";
        } else {
            currentTitle = "Apprentice Wizard";
        }
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("duelsWon", duelsWon);
        tag.putInt("duelsLost", duelsLost);
        tag.putInt("spellsCast", spellsCast);
        tag.putInt("killsWithMagic", killsWithMagic);
        tag.putInt("lumosUses", lumosUses);
        tag.putInt("stupefyUses", stupefyUses);
        tag.putInt("protegoUses", protegoUses);
        tag.putInt("expelliarmusUses", expelliarmusUses);
        tag.putInt("accioUses", accioUses);
        tag.putString("currentTitle", currentTitle);
        tag.putBoolean("inDuel", inDuel);
        if (duelOpponent != null) {
            tag.putUUID("duelOpponent", duelOpponent);
        }
        tag.putLong("duelStartTime", duelStartTime);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.duelsWon = tag.getInt("duelsWon");
        this.duelsLost = tag.getInt("duelsLost");
        this.spellsCast = tag.getInt("spellsCast");
        this.killsWithMagic = tag.getInt("killsWithMagic");
        this.lumosUses = tag.getInt("lumosUses");
        this.stupefyUses = tag.getInt("stupefyUses");
        this.protegoUses = tag.getInt("protegoUses");
        this.expelliarmusUses = tag.getInt("expelliarmusUses");
        this.accioUses = tag.getInt("accioUses");
        this.currentTitle = tag.getString("currentTitle");
        if (currentTitle.isEmpty()) currentTitle = "Apprentice Wizard";
        this.inDuel = tag.getBoolean("inDuel");
        if (tag.contains("duelOpponent")) {
            this.duelOpponent = tag.getUUID("duelOpponent");
        }
        this.duelStartTime = tag.getLong("duelStartTime");
    }

    /**
     * Copies all stats from another capability (used for respawn data persistence).
     *
     * @param other the capability to copy from
     */
    public void copyFrom(WizardStatsCapability other) {
        this.duelsWon = other.duelsWon;
        this.duelsLost = other.duelsLost;
        this.spellsCast = other.spellsCast;
        this.killsWithMagic = other.killsWithMagic;
        this.lumosUses = other.lumosUses;
        this.stupefyUses = other.stupefyUses;
        this.protegoUses = other.protegoUses;
        this.expelliarmusUses = other.expelliarmusUses;
        this.accioUses = other.accioUses;
        this.currentTitle = other.currentTitle;
        // Don't copy active duel state - duels end on death
        this.inDuel = false;
        this.duelOpponent = null;
        this.duelStartTime = 0;
    }
}
