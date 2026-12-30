package io.github.realyusufismail.harrypotter.capabilities;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

/**
 * Tracks which spell is currently selected by the player.
 * Players can have multiple spells but only one is active at a time.
 */
public class SelectedSpellCapability {

    private String selectedSpellId = "lumos"; // Default to Lumos

    /**
     * Get the currently selected spell ID
     */
    public String getSelectedSpell() {
        return selectedSpellId;
    }

    /**
     * Set the currently selected spell
     */
    public void setSelectedSpell(String spellId) {
        this.selectedSpellId = spellId;
    }

    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putString("selected_spell", selectedSpellId);
        return tag;
    }

    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        if (tag.contains("selected_spell")) {
            selectedSpellId = tag.getString("selected_spell");
        }
    }
}

