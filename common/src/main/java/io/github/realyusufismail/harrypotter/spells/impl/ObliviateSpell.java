package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.SpellBroadcast;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellTargets;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * Obliviate - The Memory Charm
 *
 * Effects:
 * - Causes confusion and disorientation to target
 * - Target loses aggression (for mobs)
 * - Applies Nausea and Blindness
 * - Makes mobs forget about attacking the player
 */
public class ObliviateSpell extends Spell {
    private static final int EFFECT_DURATION_TICKS = 200; // 10 seconds
    private static final double RANGE = 10;
    private static final int BLINDNESS_DURATION_TICKS = EFFECT_DURATION_TICKS / 2;
    private static final int NAUSEA_AMPLIFIER = 0;
    private static final int BLINDNESS_AMPLIFIER = 0;
    private static final int SLOWNESS_AMPLIFIER = 2;
    private static final int WEAKNESS_AMPLIFIER = 2;
    private static final int MOB_INVULNERABLE_TICKS = 40;

    public ObliviateSpell() {
        super("obliviate", 20, 120, SpellType.CHARM);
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

        LivingEntity target = SpellTargets.findLiving(player, RANGE, 0.7);

        if (target == null) {
            player.displayClientMessage(
                Component.literal("§7No target found for Obliviate"),
                true
            );
            return false;
        }

        // Apply confusion effects
        // Nausea - disorientation
        target.addEffect(new MobEffectInstance(
            MobEffects.CONFUSION,
            scaleTicks(EFFECT_DURATION_TICKS, power),
            NAUSEA_AMPLIFIER,
            false, false, true
        ));

        // Blindness - can't see
        target.addEffect(new MobEffectInstance(
            MobEffects.BLINDNESS,
            scaleTicks(BLINDNESS_DURATION_TICKS, power),
            BLINDNESS_AMPLIFIER,
            false, false, true
        ));

        // Slowness - stumbling
        target.addEffect(new MobEffectInstance(
            MobEffects.MOVEMENT_SLOWDOWN,
            scaleTicks(EFFECT_DURATION_TICKS, power),
            SLOWNESS_AMPLIFIER,
            false, false, true
        ));

        // Weakness - forget how to fight
        target.addEffect(new MobEffectInstance(
            MobEffects.WEAKNESS,
            scaleTicks(EFFECT_DURATION_TICKS, power),
            WEAKNESS_AMPLIFIER,
            false, false, true
        ));

        // For mobs, try to make them forget their target
        if (!(target instanceof Player)) {
            // Reset the target's last hurt by player time
            target.setLastHurtByPlayer(null);
            // Set a long invulnerability from player attacks to make them "forget"
            target.invulnerableTime = MOB_INVULNERABLE_TICKS;
        }

        level.playSound(null, target.getX(), target.getY(), target.getZ(),
            SoundEvents.ENCHANTMENT_TABLE_USE,
            SoundSource.PLAYERS, 1.0f, 0.8f);

        player.displayClientMessage(
            Component.literal("§d✦ §5OBLIVIATE! §d✦ §7" + target.getName().getString() + "'s memories fade..."),
            true
        );

        SpellBroadcast.cast(player, this, SpellTargets.aimPoint(player, target), target);
        return true;
    }
}
