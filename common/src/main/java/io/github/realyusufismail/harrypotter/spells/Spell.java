package io.github.realyusufismail.harrypotter.spells;

import io.github.realyusufismail.harrypotter.capabilities.WizardStatsHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * Base class for all spells in the mod.
 * Each spell defines its own behavior, mana cost, cooldown, and type.
 */
public abstract class Spell {
    private final String name;
    private final int manaCost;
    private final int cooldownTicks;
    private final SpellType type;

    public Spell(String name, int manaCost, int cooldownTicks, SpellType type) {
        this.name = name;
        this.manaCost = manaCost;
        this.cooldownTicks = cooldownTicks;
        this.type = type;
    }

    /**
     * Called when the spell is cast.
     * @param player The player casting the spell
     * @param level The world
     * @param hitResult The raycast result (what the player is looking at)
     * @param power The wand power, where 1 is 100%
     * @return true if spell was successfully cast
     */
    public abstract boolean cast(Player player, Level level, HitResult hitResult, float power);

    /**
     * Client-side visual and sound effects.
     */
    public abstract void playEffects(Player player, Level level);

    public boolean usesWandPower() {
        return false;
    }

    protected static void hurt(Player caster, LivingEntity target, DamageSource source, float amount) {
        boolean wasAlive = target.isAlive();
        target.hurt(source, amount);
        if (wasAlive && target.isDeadOrDying()) {
            WizardStatsHelper.recordMagicKill(caster);
        }
    }

    protected static int scaleTicks(int ticks, float power) {
        return Math.max(1, Math.round(ticks * power));
    }

    public String getName() {
        return name;
    }

    public int getManaCost() {
        return manaCost;
    }

    public int getCooldownTicks() {
        return cooldownTicks;
    }

    public SpellType getType() {
        return type;
    }

    public Component getDisplayName() {
        return Component.translatable("spell.harrypottermod." + name);
    }

    public Component getDescription() {
        return Component.translatable("spell.harrypottermod." + name + ".desc");
    }
}


