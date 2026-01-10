package io.github.realyusufismail.harrypotter.capabilities;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

public class SpellKnowledgeCapability implements INBTSerializable<CompoundTag> {
    private final Set<String> knownSpells = new HashSet<>();

    public boolean knowsSpell(String spellName) {
        return knownSpells.contains(spellName);
    }

    public void learnSpell(String spellName) {
        knownSpells.add(spellName);
    }

    public void forgetSpell(String spellName) {
        knownSpells.remove(spellName);
    }

    public Set<String> getKnownSpells() {
        return new HashSet<>(knownSpells);
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        int i = 0;
        for (String spell : knownSpells) {
            tag.putString("spell_" + i, spell);
            i++;
        }
        tag.putInt("count", knownSpells.size());
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        knownSpells.clear();
        int count = tag.getInt("count");
        for (int i = 0; i < count; i++) {
            String spell = tag.getString("spell_" + i);
            if (!spell.isEmpty()) {
                knownSpells.add(spell);
            }
        }
    }
}

