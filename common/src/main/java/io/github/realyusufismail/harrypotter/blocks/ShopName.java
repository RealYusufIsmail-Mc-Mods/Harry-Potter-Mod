package io.github.realyusufismail.harrypotter.blocks;

import net.minecraft.util.StringRepresentable;

import java.util.Locale;

public enum ShopName implements StringRepresentable {
    POTAGES_CAULDRONS, EEYLOPS_OWLS, FLOURISH_AND_BLOTTS, MADAM_MALKINS, OLLIVANDERS, QUALITY_QUIDDITCH,
    SLUG_AND_JIGGERS, SCRIBBULUS, OWL_POST, APOTHECARY, GAMBOL_AND_JAPES, TWILFITTS, FORTESCUES_ICES, WISEACRES,
    MAGICAL_MENAGERIE, OBSCURUS_BOOKS, GRINGOTTS_TOP, GRINGOTTS_MIDDLE, GRINGOTTS_BOTTOM;

    public boolean isBankRow() {
        return this == GRINGOTTS_TOP || this == GRINGOTTS_MIDDLE || this == GRINGOTTS_BOTTOM;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
