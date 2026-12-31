package io.github.realyusufismail.harrypotter.handbook;

import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Locale;

public enum HandbookTab {
    START, SPELLS, WANDS, POTIONS, PLACES, DUELS;

    public Component title() {
        return HandbookText.of("tab." + name().toLowerCase(Locale.ROOT));
    }

    public ItemStack icon() {
        return new ItemStack(switch (this) {
            case START -> HarryPotterItemsInit.WIZARDS_HANDBOOK.get();
            case SPELLS -> HarryPotterItemsInit.SPELL_BOOK_STUPEFY.get();
            case WANDS -> HarryPotterItemsInit.BASIC_WAND.get();
            case POTIONS -> HarryPotterItemsInit.MANA_POTION.get();
            case PLACES -> Items.CAULDRON;
            case DUELS -> Items.IRON_SWORD;
        });
    }
}
