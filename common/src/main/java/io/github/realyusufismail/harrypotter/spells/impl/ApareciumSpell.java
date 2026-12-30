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
 * Aparecium - The Revealing Charm
 *
 * Used to reveal hidden things.
 *
 * Effects:
 * - Grants Night Vision to see in the dark
 * - Grants Glowing effect to see entities through walls
 * - Useful for exploration and finding hidden mobs
 */
public class ApareciumSpell extends Spell {
    private static final int EFFECT_DURATION_TICKS = 600; // 30 seconds

    public ApareciumSpell() {
        super("aparecium", 15, 200, SpellType.CHARM);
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

        // Apply revealing effects
        // Night Vision - see in the dark
        player.addEffect(new MobEffectInstance(
            MobEffects.NIGHT_VISION,
            scaleTicks(EFFECT_DURATION_TICKS, power),
            0,
            false, false, true // No particles, show icon
        ));

        // Glowing - makes all nearby entities glow (visible through walls)
        // This is applied to the player, which causes them to see glowing entities
        player.addEffect(new MobEffectInstance(
            MobEffects.GLOWING,
            scaleTicks(EFFECT_DURATION_TICKS, power),
            0,
            false, false, true
        ));

        // Play revealing sound
        level.playSound(null, player.blockPosition(),
            SoundEvents.ENCHANTMENT_TABLE_USE,
            SoundSource.PLAYERS, 1.0f, 1.2f);

        player.displayClientMessage(
            Component.literal("§e✦ Aparecium! ✦ §7Hidden things are revealed for " + scaleTicks(EFFECT_DURATION_TICKS, power) / 20 + " seconds"),
            true
        );

        return true;
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            // Magical revealing particles spiral outward
            for (int i = 0; i < 40; i++) {
                double angle = i * 0.5;
                double radius = 0.5 + (i * 0.05);
                double x = Math.cos(angle) * radius;
                double z = Math.sin(angle) * radius;
                double y = i * 0.05;

                level.addParticle(ParticleTypes.ENCHANT,
                    player.getX() + x,
                    player.getY() + y,
                    player.getZ() + z,
                    x * 0.1, 0.2, z * 0.1);
            }

            // Additional sparkle effect
            for (int i = 0; i < 15; i++) {
                double offsetX = (player.getRandom().nextDouble() - 0.5) * 2;
                double offsetY = player.getRandom().nextDouble() * 2;
                double offsetZ = (player.getRandom().nextDouble() - 0.5) * 2;

                level.addParticle(ParticleTypes.END_ROD,
                    player.getX() + offsetX,
                    player.getY() + offsetY,
                    player.getZ() + offsetZ,
                    0, 0.1, 0);
            }
        }
    }
}
