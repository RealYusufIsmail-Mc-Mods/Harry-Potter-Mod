package io.github.realyusufismail.harrypotter.advancements;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

public enum WizardAdvancement {
    ROOT,
    FIRST_SPELL,
    LUMOS,
    LEAKY_CAULDRON,
    TOM,
    OPEN_WALL,
    DIAGON_ALLEY,
    SPELL_BOOK,
    SECOND_WAND,
    OLLIVANDER,
    ACCIO,
    STUPEFY,
    LUMOS_SOLEM,
    DUEL,
    STRONG_WAND,
    FIVE_SPELLS,
    FIVE_SHOPS,
    EVERY_SHOP,
    KILLING_CURSE;

    public ResourceLocation id() {
        return ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "wizard/" + path());
    }

    public boolean hidden() {
        return this == KILLING_CURSE;
    }

    public String titleKey() {
        return "advancements." + HarryPotterMod.MODID + "." + path() + ".title";
    }

    public String descriptionKey() {
        return "advancements." + HarryPotterMod.MODID + "." + path() + ".description";
    }

    private String path() {
        return name().toLowerCase(Locale.ROOT);
    }
}
