package io.github.realyusufismail.harrypotter.spells.impl;

import java.util.List;
import io.github.realyusufismail.harrypotter.spells.SpellBroadcast;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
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
            false, // visible particles
            true   // show icon
        ));

        // Fire Resistance - immune to fire damage
        player.addEffect(new MobEffectInstance(
            MobEffects.FIRE_RESISTANCE,
            scaleTicks(SHIELD_DURATION_TICKS, power),
            FIRE_RESISTANCE_AMPLIFIER,
            false,
            false,
            true
        ));

        // Absorption - extra hearts that act as a buffer
        player.addEffect(new MobEffectInstance(
            MobEffects.ABSORPTION,
            scaleTicks(SHIELD_DURATION_TICKS, power),
            ABSORPTION_AMPLIFIER,
            false,
            false,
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

        SpellBroadcast.cast(player, this, List.of(), null, scaleTicks(SHIELD_DURATION_TICKS, power));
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
}
