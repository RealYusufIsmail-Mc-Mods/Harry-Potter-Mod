package io.github.realyusufismail.harrypotter.spells;

public enum CastLight {
    NONE, FLASH, BOLT, BURST;

    public boolean flashes(boolean casterIsLit) {
        return (this == FLASH || this == BOLT) && !casterIsLit;
    }
}
