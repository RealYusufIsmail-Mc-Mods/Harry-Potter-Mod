package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class StupefySpell extends Spell {
    private static final float DAMAGE = 6.0f;

    public StupefySpell() {
        super("stupefy", 15, 40, SpellType.JINX);
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult) {
        if (hitResult.getType() == HitResult.Type.ENTITY) {
            EntityHitResult entityHit = (EntityHitResult) hitResult;

            if (entityHit.getEntity() instanceof LivingEntity target && target != player) {
                DamageSource damageSource = level.damageSources().magic();
                target.hurt(damageSource, DAMAGE);

                target.knockback(0.5, player.getX() - target.getX(), player.getZ() - target.getZ());

                playEffects(player, level);

                if (level.isClientSide) {
                    for (int i = 0; i < 15; i++) {
                        level.addParticle(ParticleTypes.CRIT,
                                target.getX() + (level.random.nextDouble() - 0.5),
                                target.getY() + target.getBbHeight() * 0.5 + (level.random.nextDouble() - 0.5),
                                target.getZ() + (level.random.nextDouble() - 0.5),
                                0, 0.1, 0);
                    }
                }

                return true;
            }
        }
        return false;
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            for (int i = 0; i < 30; i++) {
                double t = i / 30.0;
                level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                        player.getX() + player.getLookAngle().x * t * 5,
                        player.getEyeY() + player.getLookAngle().y * t * 5,
                        player.getZ() + player.getLookAngle().z * t * 5,
                        0, 0, 0);
            }
        }

        level.playSound(null, player.blockPosition(),
                SoundEvents.EVOKER_CAST_SPELL,
                SoundSource.PLAYERS, 0.8f, 1.0f);
    }
}

