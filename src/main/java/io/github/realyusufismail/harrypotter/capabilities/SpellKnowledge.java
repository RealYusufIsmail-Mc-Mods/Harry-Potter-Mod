package io.github.realyusufismail.harrypotter.capabilities;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.common.util.INBTSerializable;

import java.util.HashSet;
import java.util.Set;

/**
 * Capability for tracking which spells a player has learned.
 * Players start with NO spells and must learn them through spell books.
 */
public class SpellKnowledge implements INBTSerializable<CompoundTag> {

    private final Set<String> knownSpells = new HashSet<>();

    /**
     * Check if player knows a specific spell
     */
    public boolean knowsSpell(String spellId) {
        return knownSpells.contains(spellId);
    }

    /**
     * Learn a new spell
     * @return true if spell was newly learned, false if already known
     */
    public boolean learnSpell(String spellId) {
        return knownSpells.add(spellId);
    }

    /**
     * Forget a spell (for admin commands or special events)
     */
    public boolean forgetSpell(String spellId) {
        return knownSpells.remove(spellId);
    }

    /**
     * Get all known spells
     */
    public Set<String> getKnownSpells() {
        return new HashSet<>(knownSpells);
    }

    /**
     * Get count of known spells
     */
    public int getSpellCount() {
        return knownSpells.size();
    }

    /**
     * Clear all known spells
     */
    public void clearSpells() {
        knownSpells.clear();
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();

        // Save known spells as a list
        ListTag spellList = new ListTag();
        for (String spell : knownSpells) {
            spellList.add(StringTag.valueOf(spell));
        }
        tag.put("known_spells", spellList);

        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        knownSpells.clear();

        // Load known spells
        if (tag.contains("known_spells", Tag.TAG_LIST)) {
            ListTag spellList = tag.getList("known_spells", Tag.TAG_STRING);
            for (int i = 0; i < spellList.size(); i++) {
                knownSpells.add(spellList.getString(i));
            }
        }
    }
}

