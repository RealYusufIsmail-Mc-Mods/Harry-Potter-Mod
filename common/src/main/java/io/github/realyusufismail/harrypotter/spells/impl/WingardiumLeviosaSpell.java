package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellTargets;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Wingardium Leviosa - The Levitation Charm
 *
 * Effects:
 * - Levitates the targeted entity or item into the air
 * - Living entities get the Levitation effect
 * - Items get an upward velocity boost
 *
 * "It's LeviOsa, not LevioSA!" - Hermione Granger
 */
public class WingardiumLeviosaSpell extends Spell {

    private static final int LEVITATION_DURATION_TICKS = 80; // 4 seconds
    private static final double RANGE = 8;
    private static final int LEVITATION_AMPLIFIER = 1;
    private static final int SLOW_FALLING_EXTRA_TICKS = 60;
    private static final int SLOW_FALLING_AMPLIFIER = 0;

    public WingardiumLeviosaSpell() {
        super("wingardium_leviosa", 12, 80, SpellType.CHARM); // 12 mana, 4 second cooldown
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

        Entity target = findTarget(player);

        if (target == null) {
            player.displayClientMessage(
                Component.literal("§7No target found for Wingardium Leviosa"),
                true
            );
            return false;
        }

        // Don't levitate yourself
        if (target == player) {
            player.displayClientMessage(
                Component.literal("§7You cannot levitate yourself!"),
                true
            );
            return false;
        }

        // Apply levitation effect to living entities
        if (target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(
                MobEffects.LEVITATION,
                scaleTicks(LEVITATION_DURATION_TICKS, power),
                LEVITATION_AMPLIFIER,
                false,
                true,
                true
            ));

            // Also apply slow falling at the end to prevent fall damage
            living.addEffect(new MobEffectInstance(
                MobEffects.SLOW_FALLING,
                scaleTicks(LEVITATION_DURATION_TICKS, power) + SLOW_FALLING_EXTRA_TICKS,
                SLOW_FALLING_AMPLIFIER,
                false,
                true,
                true
            ));
        } else if (target instanceof ItemEntity item) {
            // For items, just give them upward velocity
            item.setDeltaMovement(item.getDeltaMovement().add(0, 0.8, 0));
            item.setNoGravity(true);
            // Schedule gravity to return after duration
            // (In practice, this would need a tick handler, but for simplicity we just boost it)
        } else {
            // Generic entity - apply velocity
            target.setDeltaMovement(target.getDeltaMovement().add(0, 0.5, 0));
        }

        target.hurtMarked = true; // Force position sync

        // Play custom sound
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
            io.github.realyusufismail.harrypotter.core.init.HarryPotterSounds.WINGARDIUM_LEVIOSA_CAST.get(),
            SoundSource.PLAYERS, 1.0f, 1.0f);

        // Feedback
        String targetName = target instanceof LivingEntity living
            ? living.getName().getString()
            : "item";
        player.displayClientMessage(
            Component.literal("§e✦ §6WINGARDIUM LEVIOSA! §e✦ §7Levitating " + targetName),
            true
        );

        return true;
    }

    private Entity findTarget(Player player) {
        LivingEntity living = SpellTargets.findLiving(player, RANGE, 0.85);
        ItemEntity item = SpellTargets.find(player, ItemEntity.class, RANGE, 0.85);
        if (living == null || item == null) {
            return living == null ? item : living;
        }
        return player.distanceToSqr(living) <= player.distanceToSqr(item) ? living : item;
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            Vec3 lookVec = player.getLookAngle();

            // Swirling upward particles
            for (int i = 0; i < 25; i++) {
                double progress = i * 0.3;
                double angle = i * 0.5;
                double spiralRadius = 0.3 + progress * 0.1;

                double offsetX = Math.cos(angle) * spiralRadius;
                double offsetZ = Math.sin(angle) * spiralRadius;

                level.addParticle(ParticleTypes.ENCHANT,
                    player.getX() + lookVec.x * 2 + offsetX,
                    player.getEyeY() + lookVec.y * 2 + progress * 0.2,
                    player.getZ() + lookVec.z * 2 + offsetZ,
                    0, 0.15, 0);
            }

            // Sparkle burst
            for (int i = 0; i < 15; i++) {
                double offsetX = (player.getRandom().nextDouble() - 0.5) * 1.5;
                double offsetY = player.getRandom().nextDouble() * 0.5;
                double offsetZ = (player.getRandom().nextDouble() - 0.5) * 1.5;

                level.addParticle(ParticleTypes.END_ROD,
                    player.getX() + lookVec.x * 3 + offsetX,
                    player.getEyeY() + lookVec.y * 3 + offsetY,
                    player.getZ() + lookVec.z * 3 + offsetZ,
                    0, 0.08, 0);
            }

            // "Swish" trail from wand
            for (int i = 0; i < 8; i++) {
                double progress = i / 8.0;
                level.addParticle(ParticleTypes.WITCH,
                    player.getX() + lookVec.x * progress,
                    player.getEyeY() - 0.2 + lookVec.y * progress,
                    player.getZ() + lookVec.z * progress,
                    lookVec.x * 0.1, 0.05, lookVec.z * 0.1);
            }
        }
    }
}
