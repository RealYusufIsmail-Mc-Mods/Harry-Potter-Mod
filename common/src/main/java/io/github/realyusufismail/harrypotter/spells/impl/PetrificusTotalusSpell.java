package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellTargets;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Petrificus Totalus - The Full Body-Bind Curse
 *
 * Effects:
 * - Completely immobilizes the target
 * - Target cannot move or attack for 8 seconds
 * - Applies maximum slowness and mining fatigue
 * - Does not deal damage
 */
public class PetrificusTotalusSpell extends Spell {
    private static final int BIND_DURATION_TICKS = 160; // 8 seconds
    private static final double RANGE = 12;
    private static final int BLINDNESS_DURATION_TICKS = BIND_DURATION_TICKS / 2;
    private static final int SLOWNESS_AMPLIFIER = 255;
    private static final int JUMP_BOOST_AMPLIFIER = 128;
    private static final int MINING_FATIGUE_AMPLIFIER = 4;
    private static final int WEAKNESS_AMPLIFIER = 4;
    private static final int BLINDNESS_AMPLIFIER = 0;

    public PetrificusTotalusSpell() {
        super("petrificus_totalus", 18, 100, SpellType.JINX);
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
                Component.literal("§7No target found for Petrificus Totalus"),
                true
            );
            return false;
        }

        // Apply complete immobilization effects
        // Maximum slowness - essentially frozen
        target.addEffect(new MobEffectInstance(
            MobEffects.MOVEMENT_SLOWDOWN,
            scaleTicks(BIND_DURATION_TICKS, power),
            SLOWNESS_AMPLIFIER,
            false, true, true
        ));

        // Prevent jumping
        target.addEffect(new MobEffectInstance(
            MobEffects.JUMP,
            scaleTicks(BIND_DURATION_TICKS, power),
            JUMP_BOOST_AMPLIFIER,
            false, true, true
        ));

        // Mining fatigue - can't break blocks
        target.addEffect(new MobEffectInstance(
            MobEffects.DIG_SLOWDOWN,
            scaleTicks(BIND_DURATION_TICKS, power),
            MINING_FATIGUE_AMPLIFIER,
            false, true, true
        ));

        // Weakness - can't deal damage
        target.addEffect(new MobEffectInstance(
            MobEffects.WEAKNESS,
            scaleTicks(BIND_DURATION_TICKS, power),
            WEAKNESS_AMPLIFIER,
            false, true, true
        ));

        // Blindness for extra effect
        target.addEffect(new MobEffectInstance(
            MobEffects.BLINDNESS,
            scaleTicks(BLINDNESS_DURATION_TICKS, power),
            BLINDNESS_AMPLIFIER,
            false, true, true
        ));

        // Play sound
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
            SoundEvents.GLASS_PLACE,
            SoundSource.PLAYERS, 1.0f, 0.5f);

        player.displayClientMessage(
            Component.literal("§d✦ §5PETRIFICUS TOTALUS! §d✦ §7" + target.getName().getString() + " is petrified!"),
            true
        );

        return true;
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            Vec3 lookVec = player.getLookAngle();

            // Stone/gray particles
            for (int i = 0; i < 25; i++) {
                double t = i / 25.0 * 8;
                double spread = (player.getRandom().nextDouble() - 0.5) * 0.3;

                level.addParticle(ParticleTypes.ASH,
                    player.getX() + lookVec.x * t + spread,
                    player.getEyeY() + lookVec.y * t + spread,
                    player.getZ() + lookVec.z * t + spread,
                    0, 0, 0);
            }
        }
    }
}
