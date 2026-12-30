package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * Episkey - The Minor Healing Spell
 *
 * A healing spell used to treat minor injuries.
 *
 * Effects:
 * - Heals the caster for 4 hearts (8 HP)
 * - Grants brief Regeneration effect
 * - Basic healing spell for combat recovery
 */
public class EpiskeySpell extends Spell {
    private static final float HEAL_AMOUNT = 8.0f; // 4 hearts
    private static final int REGEN_DURATION_TICKS = 60; // 3 seconds
    private static final int REGEN_AMPLIFIER = 0;

    public EpiskeySpell() {
        super("episkey", 20, 120, SpellType.HEALING);
    }

    @Override
    public boolean usesWandPower() {
        return true;
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult, float power) {
        if (level.isClientSide) {
            return true;
        }

        float currentHealth = player.getHealth();
        float maxHealth = player.getMaxHealth();

        // Check if healing is needed
        if (currentHealth >= maxHealth) {
            player.displayClientMessage(
                Component.literal("§7You are already at full health"),
                true
            );
            return false;
        }

        // Heal the player
        float newHealth = Math.min(currentHealth + HEAL_AMOUNT * power, maxHealth);
        player.setHealth(newHealth);

        // Also apply a brief regeneration effect
        player.addEffect(new MobEffectInstance(
            MobEffects.REGENERATION,
            scaleTicks(REGEN_DURATION_TICKS, power),
            REGEN_AMPLIFIER,
            false, true, true
        ));

        // Calculate how much was actually healed
        float healed = newHealth - currentHealth;
        int heartsHealed = (int) Math.ceil(healed / 2);

        // Play healing sound
        level.playSound(null, player.blockPosition(),
            SoundEvents.PLAYER_LEVELUP,
            SoundSource.PLAYERS, 0.5f, 1.5f);

        player.displayClientMessage(
            Component.literal("§a✦ Episkey! ✦ §7Healed " + heartsHealed + " hearts"),
            true
        );

        return true;
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            // Green/pink healing particles around the player
            for (int i = 0; i < 25; i++) {
                double angle = i * (Math.PI * 2 / 25);
                double radius = 0.7 + player.getRandom().nextDouble() * 0.3;
                double x = Math.cos(angle) * radius;
                double z = Math.sin(angle) * radius;
                double y = player.getRandom().nextDouble() * 2;

                level.addParticle(ParticleTypes.HEART,
                    player.getX() + x,
                    player.getY() + y,
                    player.getZ() + z,
                    0, 0.1, 0);

                level.addParticle(ParticleTypes.HAPPY_VILLAGER,
                    player.getX() + x * 0.5,
                    player.getY() + y,
                    player.getZ() + z * 0.5,
                    0, 0.05, 0);
            }
        }
    }
}
