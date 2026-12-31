package io.github.realyusufismail.harrypotter.capabilities;

public record ManaBar(int filled, int spent, boolean tooLittleMana) {
    public static final int WIDTH = 50;
    private static final int ROW = 10;
    private static final int HEARTS_IN_A_ROW = 10;

    public static ManaBar of(int mana, int maxMana, int cost) {
        if (mana <= 0 || maxMana <= 0) {
            return new ManaBar(0, 0, cost > 0);
        }
        int filled = pixels(mana, maxMana);
        if (cost > mana) {
            return new ManaBar(filled, 0, true);
        }
        return new ManaBar(filled, cost <= 0 ? 0 : Math.min(filled, pixels(cost, maxMana)), false);
    }

    public static int heightAboveFood(int mountHearts, boolean airShown) {
        int mountRows = Math.max(1, (mountHearts + HEARTS_IN_A_ROW - 1) / HEARTS_IN_A_ROW);
        return ROW * (mountRows + (airShown ? 1 : 0));
    }

    private static int pixels(int amount, int maxMana) {
        return (int) Math.clamp((long) WIDTH * amount / maxMana, 1, WIDTH);
    }
}
