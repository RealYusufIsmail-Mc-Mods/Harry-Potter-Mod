package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.capabilities.ManaHelper;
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

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Lumos Spell - Creates magical light using Night Vision instead of light blocks.
 * This prevents severe performance issues with LambDynamicLights tracking thousands of blocks.
 *
 * How it works:
 * - Player gets Night Vision effect (provides lighting)
 * - Wand glows via LambDynamicLights integration (visual effect)
 * - No light blocks placed (prevents lag)
 */
public class LumosSpell extends Spell {
    // Track which players have Lumos active (for wand glowing)
    private static final Set<UUID> ACTIVE_LUMOS = new HashSet<>();
    private static final int NIGHT_VISION_DURATION = 999999; // Essentially infinite

    public LumosSpell() {
        super("lumos", 5, 40, SpellType.CHARM);
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult) {
        if (level.isClientSide) {
            return true;
        }

        // Check if already active
        if (hasActiveLumos(player)) {
            player.displayClientMessage(
                Component.literal("§eLumos is already active! Use Nox to deactivate."),
                true
            );
            return false;
        }

        // Check mana
        if (!ManaHelper.hasMana(player, getManaCost())) {
            player.displayClientMessage(
                Component.literal("§cNot enough mana! (" + ManaHelper.getMana(player) + "/" + getManaCost() + ")"),
                true
            );
            return false;
        }

        // Consume mana
        ManaHelper.consumeMana(player, getManaCost());

        // Activate Lumos
        ACTIVE_LUMOS.add(player.getUUID());

        // Apply night vision for lighting effect
        player.addEffect(new MobEffectInstance(
            MobEffects.NIGHT_VISION,
            NIGHT_VISION_DURATION,
            0,
            false, // No ambient particles
            false, // No visible particles
            false  // No icon in inventory
        ));

        // Success message
        player.displayClientMessage(
            Component.literal("§e✦ Lumos! ✦ §7(Light created)"),
            true
        );

        playEffects(player, level);
        return true;
    }

    /**
     * Remove Lumos effect (called by Nox spell)
     */
    public static void removeLumos(Player player, Level level) {
        if (level.isClientSide) {
            return;
        }

        UUID playerUUID = player.getUUID();
        boolean wasActive = ACTIVE_LUMOS.remove(playerUUID);

        if (wasActive) {
            // Remove night vision effect
            player.removeEffect(MobEffects.NIGHT_VISION);

            player.displayClientMessage(
                Component.literal("§7✦ Nox! ✦ §8(Light extinguished)"),
                true
            );
        }
    }

    /**
     * Remove Lumos when player disconnects
     */
    public static void removeAllPlayerLights(UUID playerUUID, Level level) {
        ACTIVE_LUMOS.remove(playerUUID);
        // Night vision will be cleared automatically on disconnect
    }

    /**
     * Check if player has active Lumos
     */
    public static boolean hasActiveLumos(Player player) {
        return ACTIVE_LUMOS.contains(player.getUUID());
    }

    /**
     * Get total active Lumos count (for debugging)
     */
    public static int getActiveLightCount() {
        return ACTIVE_LUMOS.size();
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            // Bright golden particles
            for (int i = 0; i < 20; i++) {
                double offsetX = (player.getRandom().nextDouble() - 0.5) * 2;
                double offsetY = (player.getRandom().nextDouble() - 0.5) * 2;
                double offsetZ = (player.getRandom().nextDouble() - 0.5) * 2;

                level.addParticle(ParticleTypes.END_ROD,
                        player.getX() + offsetX,
                        player.getEyeY() + offsetY,
                        player.getZ() + offsetZ,
                        0, 0.05, 0);
            }

            // Add some yellow sparkles
            for (int i = 0; i < 10; i++) {
                double offsetX = (player.getRandom().nextDouble() - 0.5) * 1.5;
                double offsetY = (player.getRandom().nextDouble() - 0.5) * 1.5;
                double offsetZ = (player.getRandom().nextDouble() - 0.5) * 1.5;

                level.addParticle(ParticleTypes.WAX_ON,
                        player.getX() + offsetX,
                        player.getEyeY() + offsetY,
                        player.getZ() + offsetZ,
                        0, 0, 0);
            }
        }

        // Sound effect (server-side)
        if (!level.isClientSide) {
            level.playSound(null,
                    player.getX(), player.getY(), player.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.PLAYERS,
                    0.7f, 1.5f);
        }
    }
}

