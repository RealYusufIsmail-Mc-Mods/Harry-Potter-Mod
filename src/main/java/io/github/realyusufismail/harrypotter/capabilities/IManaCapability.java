package io.github.realyusufismail.harrypotter.capabilities;

public interface IManaCapability {
    int getMana();
    void setMana(int mana);
    int getMaxMana();
    void setMaxMana(int maxMana);

    boolean consumeMana(int amount);

    void tick();
}


