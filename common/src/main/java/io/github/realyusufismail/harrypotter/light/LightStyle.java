package io.github.realyusufismail.harrypotter.light;

public record LightStyle(int radius, int strength, int colour, int fadeInMillis, int fadeOutMillis,
                         boolean flickers) {
    private static final int WAND_WHITE = 0xFFF2E0;

    public static final LightStyle LUMOS = new LightStyle(14, 14, WAND_WHITE, 300, 400, true);
    public static final LightStyle KILLING_CURSE = bolt("avada_kedavra");
    public static final LightStyle MAXIMA = new LightStyle(LightEngine.MAX_RADIUS, 15,
            colourOf("lumos_maxima"), 200, 600, false);
    public static final LightStyle SOLEM = new LightStyle(LightEngine.MAX_RADIUS, 15,
            colourOf("lumos_solem"), 100, 500, false);

    public static LightStyle bolt(String spellId) {
        return new LightStyle(8, 13, colourOf(spellId), 0, 200, false);
    }

    public static LightStyle flash(String spellId) {
        return new LightStyle(6, 10, colourOf(spellId), 0, 150, false);
    }

    private static int colourOf(String spellId) {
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

    public LightSource source() {
        LightSource source = new LightSource(radius, strength, colour, fadeInMillis, fadeOutMillis);
        source.flickers = flickers;
        return source;
    }
}
