package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.capabilities.ManaHelper;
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

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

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
    // Using ConcurrentHashMap.newKeySet() for thread-safe Set
    private static final Set<UUID> ACTIVE_LUMOS = ConcurrentHashMap.newKeySet();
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

        // Save to persistent data
        io.github.realyusufismail.harrypotter.capabilities.ManaCapability manaData =
            player.getData(io.github.realyusufismail.harrypotter.core.init.HarryPotterAttachments.MANA);
        manaData.setLumosActive(true);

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
            // Save to persistent data
            io.github.realyusufismail.harrypotter.capabilities.ManaCapability manaData =
                player.getData(io.github.realyusufismail.harrypotter.core.init.HarryPotterAttachments.MANA);
            manaData.setLumosActive(false);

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
     * Clear all Lumos states (called on world unload)
     */
    public static void clearAllLumos() {
        ACTIVE_LUMOS.clear();
    }

    /**
     * Sync Lumos state from persistent data (called on player login)
     */
    public static void syncLumosStateFromData(Player player) {
        if (player.level().isClientSide) {
            return;
        }

        io.github.realyusufismail.harrypotter.capabilities.ManaCapability manaData =
            player.getData(io.github.realyusufismail.harrypotter.core.init.HarryPotterAttachments.MANA);

        if (manaData.hasLumosActive()) {
            // Restore Lumos state
            ACTIVE_LUMOS.add(player.getUUID());

            // Reapply night vision effect
            player.addEffect(new MobEffectInstance(
                MobEffects.NIGHT_VISION,
                NIGHT_VISION_DURATION,
                0,
                false,
                false,
                false
            ));

            player.displayClientMessage(
                Component.literal("§e✦ Lumos Restored ✦ §7(from previous session)"),
                true
            );
        }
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
            // Simple light indicator - just a few gentle sparkles around the wand tip
            for (int i = 0; i < 5; i++) {
                double offsetX = (player.getRandom().nextDouble() - 0.5) * 0.3;
                double offsetY = (player.getRandom().nextDouble() - 0.5) * 0.3;
                double offsetZ = (player.getRandom().nextDouble() - 0.5) * 0.3;

                // Subtle golden sparkles
                level.addParticle(ParticleTypes.END_ROD,
                        player.getX() + offsetX,
                        player.getEyeY() + offsetY,
                        player.getZ() + offsetZ,
                        0, 0.02, 0);
            }
        }

        // Custom sound support
        if (!level.isClientSide) {
            level.playSound(null,
                    player.getX(), player.getY(), player.getZ(),
                    io.github.realyusufismail.harrypotter.core.init.HarryPotterSounds.LUMOS_CAST.get(),
                    SoundSource.PLAYERS,
                    1.5f, 1.0f);
        }
    }
}

