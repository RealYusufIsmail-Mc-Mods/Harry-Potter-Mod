package io.github.realyusufismail.harrypotter.light;

public record LightStyle(int radius, int strength, int colour, int fadeInMillis, int fadeOutMillis) {
    private static final int TORCH = 0xFFC888;
    private static final int STUPEFY_RED = 0xFF2A2A;
    private static final int EXPELLIARMUS_SCARLET = 0xFF2400;
    private static final int KILLING_GREEN = 0x3CFF50;
    private static final int WHITE_GOLD = 0xFFEFB0;

    public static final LightStyle LUMOS = new LightStyle(14, 14, TORCH, 300, 400);
    public static final LightStyle KILLING_CURSE = bolt("avada_kedavra");
    public static final LightStyle MAXIMA = new LightStyle(LightEngine.MAX_RADIUS, 15, WHITE_GOLD, 200, 600);
    public static final LightStyle SOLEM = new LightStyle(LightEngine.MAX_RADIUS, 15, WHITE_GOLD, 100, 500);

    public static LightStyle bolt(String spellId) {
        return new LightStyle(8, 13, colourOf(spellId), 0, 200);
    }

    public static LightStyle flash(String spellId) {
        return new LightStyle(6, 10, colourOf(spellId), 0, 150);
    }

    private static int colourOf(String spellId) {
        return switch (spellId) {
            case "stupefy" -> STUPEFY_RED;
            case "expelliarmus" -> EXPELLIARMUS_SCARLET;
            case "avada_kedavra" -> KILLING_GREEN;
            case "lumos_maxima", "lumos_solem" -> WHITE_GOLD;
            default -> TORCH;
        };
    }

    public LightSource source() {
        return new LightSource(radius, strength, colour, fadeInMillis, fadeOutMillis);
    }
}
