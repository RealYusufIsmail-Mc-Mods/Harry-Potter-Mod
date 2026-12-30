package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Protego - The Shield Charm
 *
 * Effects:
 * - Creates a magical shield around the caster
 * - Grants Resistance II effect for 5 seconds
 * - Grants Fire Resistance for 5 seconds
 * - Visual shield effect with particles
 *
 * This is a defensive spell commonly used in dueling.
 */
public class ProtegoSpell extends Spell {

    // Track active shields for visual effects
    private static final Map<UUID, Long> ACTIVE_SHIELDS = new ConcurrentHashMap<>();
    private static final int SHIELD_DURATION_TICKS = 100; // 5 seconds
    private static final int RESISTANCE_AMPLIFIER = 1;
    private static final int FIRE_RESISTANCE_AMPLIFIER = 0;
    private static final int ABSORPTION_AMPLIFIER = 1;

    public ProtegoSpell() {
        super("protego", 20, 120, SpellType.DEFENSIVE); // 20 mana, 6 second cooldown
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

        // Apply protective effects
        // Resistance II - reduces damage by 40%
        player.addEffect(new MobEffectInstance(
            MobEffects.DAMAGE_RESISTANCE,
            scaleTicks(SHIELD_DURATION_TICKS, power),
            RESISTANCE_AMPLIFIER,
            false, // ambient
            true,  // visible particles
            true   // show icon
        ));

        // Fire Resistance - immune to fire damage
        player.addEffect(new MobEffectInstance(
            MobEffects.FIRE_RESISTANCE,
            scaleTicks(SHIELD_DURATION_TICKS, power),
            FIRE_RESISTANCE_AMPLIFIER,
            false,
            true,
            true
        ));

        // Absorption - extra hearts that act as a buffer
        player.addEffect(new MobEffectInstance(
            MobEffects.ABSORPTION,
            scaleTicks(SHIELD_DURATION_TICKS, power),
            ABSORPTION_AMPLIFIER,
            false,
            true,
            true
        ));

        // Track active shield
        ACTIVE_SHIELDS.put(player.getUUID(), level.getGameTime());

        // Play custom activation sound
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            io.github.realyusufismail.harrypotter.core.init.HarryPotterSounds.PROTEGO_CAST.get(),
            SoundSource.PLAYERS, 1.0f, 1.0f);

        // Feedback
        player.displayClientMessage(
            Component.literal("§b✦ §3PROTEGO! §b✦ §7Shield active for " + scaleTicks(SHIELD_DURATION_TICKS, power) / 20.0f + " seconds"),
            true
        );

        return true;
    }

    /**
     * Check if a player has an active Protego shield
     */
    public static boolean hasActiveShield(Player player) {
        Long activationTime = ACTIVE_SHIELDS.get(player.getUUID());
        if (activationTime == null) return false;

        long currentTime = player.level().getGameTime();
        if (currentTime - activationTime > SHIELD_DURATION_TICKS) {
            ACTIVE_SHIELDS.remove(player.getUUID());
            return false;
        }
        return true;
    }

    /**
     * Remove shield (for cleanup)
     */
    public static void removeShield(Player player) {
        ACTIVE_SHIELDS.remove(player.getUUID());
    }

    /**
     * Clean up all shields (for world unload)
     */
    public static void clearAllShields() {
        ACTIVE_SHIELDS.clear();
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            // Create a dome/sphere of particles around the player
            double radius = 1.5;

            // Horizontal ring
            for (int i = 0; i < 30; i++) {
                double angle = (2 * Math.PI * i) / 30;
                double x = Math.cos(angle) * radius;
                double z = Math.sin(angle) * radius;

                // Bottom ring
                level.addParticle(ParticleTypes.END_ROD,
                    player.getX() + x,
                    player.getY() + 0.1,
                    player.getZ() + z,
                    0, 0.05, 0);

                // Middle ring
                level.addParticle(ParticleTypes.END_ROD,
                    player.getX() + x,
                    player.getY() + 1.0,
                    player.getZ() + z,
                    0, 0.05, 0);

                // Top ring
                level.addParticle(ParticleTypes.END_ROD,
                    player.getX() + x * 0.7,
                    player.getY() + 1.8,
                    player.getZ() + z * 0.7,
                    0, 0.05, 0);
            }

            // Vertical lines
            for (int i = 0; i < 8; i++) {
                double angle = (2 * Math.PI * i) / 8;
                double x = Math.cos(angle) * radius;
                double z = Math.sin(angle) * radius;

                for (int h = 0; h < 5; h++) {
                    double heightProgress = h / 4.0;
                    double currentRadius = radius * (1 - heightProgress * 0.3);

                    level.addParticle(ParticleTypes.ENCHANT,
                        player.getX() + x * (1 - heightProgress * 0.3),
                        player.getY() + 0.1 + (heightProgress * 1.7),
                        player.getZ() + z * (1 - heightProgress * 0.3),
                        0, 0.02, 0);
                }
            }

            // Central sparkle burst
            for (int i = 0; i < 15; i++) {
                double offsetX = (player.getRandom().nextDouble() - 0.5) * 2;
                double offsetY = player.getRandom().nextDouble() * 2;
                double offsetZ = (player.getRandom().nextDouble() - 0.5) * 2;

                level.addParticle(ParticleTypes.ENCHANTED_HIT,
                    player.getX() + offsetX,
                    player.getY() + offsetY,
                    player.getZ() + offsetZ,
                    0, 0.1, 0);
            }
        }
    }
}
