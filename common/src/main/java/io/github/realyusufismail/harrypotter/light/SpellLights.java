package io.github.realyusufismail.harrypotter.light;

import io.github.realyusufismail.yusufcore.light.LightStyle;

public final class SpellLights {
    private static final int WAND_WHITE = 0xFFF2E0;

    public static final LightStyle LUMOS = LightStyle.of(WAND_WHITE).radius(14).strength(14).fade(300, 400)
            .flickering();
    public static final LightStyle KILLING_CURSE = bolt("avada_kedavra");
    public static final LightStyle MAXIMA = LightStyle.of(colourOf("lumos_maxima")).radius(14).strength(15)
            .fade(200, 600);
    public static final LightStyle SOLEM = LightStyle.of(colourOf("lumos_solem")).radius(14).strength(15)
            .fade(100, 500);

    private SpellLights() {
    }

    public static LightStyle bolt(String spellId) {
        return LightStyle.of(colourOf(spellId)).radius(8).strength(13).fade(0, 200);
    }

    public static LightStyle flash(String spellId) {
        return LightStyle.of(colourOf(spellId)).radius(6).strength(10).fade(0, 150);
    }

    public static int colourOf(String spellId) {
        return switch (spellId) {
            case "stupefy" -> 0xFF1E2E;
            case "expelliarmus" -> 0xFF3A14;
            case "avada_kedavra" -> 0x3CFF50;
            case "lumos_maxima" -> 0xFFEFB0;
            case "lumos_solem" -> 0xFFD878;
            case "aguamenti" -> 0x1E90FF;
            case "incendio" -> 0xFF8A2A;
            case "protego" -> 0x87CEEB;
            case "episkey" -> 0xFF69B4;
            case "reparo" -> 0xB4FF50;
            case "accio" -> 0x3CD8FF;
            case "alohomora" -> 0xFFC800;
            case "aparecium" -> 0xFFFAD0;
            case "petrificus_totalus" -> 0xA8B4D0;
            case "obliviate" -> 0xDA70D6;
            case "wingardium_leviosa" -> 0xC8B0FF;
            case "reducto" -> 0x3C64FF;
            case "sectumsempra" -> 0xE8F0FF;
            default -> WAND_WHITE;
        };
    }
}
