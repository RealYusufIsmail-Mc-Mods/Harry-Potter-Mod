package io.github.realyusufismail.harrypotter.entities;

import io.github.realyusufismail.harrypotter.capabilities.KarmaHelper;
import io.github.realyusufismail.harrypotter.capabilities.WizardStatsHelper;
import io.github.realyusufismail.harrypotter.spells.Spell;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Avada Kedavra projectile - green killing curse bolt.
 * Must be aimed at target. Kills on impact.
 */
public class AvadaKedavraEntity extends ThrowableProjectile {

    private static final float DAMAGE = Float.MAX_VALUE;
    private static final int LIFETIME_TICKS = 200;

    public AvadaKedavraEntity(EntityType<? extends AvadaKedavraEntity> type, Level level) {
        super(type, level);
    }

    public AvadaKedavraEntity(Level level, LivingEntity shooter) {
        super(io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities.AVADA_KEDAVRA.get(), shooter, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {

    }

    @Override
    public void tick() {
        super.tick();

        // Spawn green particles trail
        if (this.level().isClientSide) {
            for (int i = 0; i < 3; i++) {
                double offsetX = (this.random.nextDouble() - 0.5) * 0.3;
                double offsetY = (this.random.nextDouble() - 0.5) * 0.3;
                double offsetZ = (this.random.nextDouble() - 0.5) * 0.3;

                this.level().addParticle(ParticleTypes.SOUL,
                        this.getX() + offsetX,
                        this.getY() + offsetY,
                        this.getZ() + offsetZ,
                        0, 0, 0);

                // Add some green glow
                this.level().addParticle(ParticleTypes.GLOW,
                        this.getX() + offsetX,
                        this.getY() + offsetY,
                        this.getZ() + offsetZ,
                        0, 0, 0);
            }
        }

        // Despawn after 10 seconds
        if (this.tickCount > LIFETIME_TICKS) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);

        if (!this.level().isClientSide) {
            // Check if hit entity is living
            if (result.getEntity() instanceof LivingEntity target) {
                // Can't kill the caster
                if (target != this.getOwner() && !(target instanceof ArmorStand)) {
                    // Death effects first (before entity might be removed)
                    playDeathEffects(target);

                    // Deal massive damage to kill instantly (Float.MAX_VALUE ensures death)
                    // Using hurt() with magic damage bypasses armor and resistances
                    boolean wasDefeated = Spell.isDefeated(target);
                    DamageSource source = target.damageSources().magic();
                    target.hurt(source, DAMAGE);

                    // If still alive (somehow), force kill
                    if (target.isAlive()) {
                        target.setHealth(0);
                        target.die(source);
                    }
                    if (!wasDefeated && Spell.isDefeated(target) && this.getOwner() instanceof Player caster) {
                        WizardStatsHelper.recordMagicKill(caster);
                    }
                }
            }

            this.discard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);

        if (!this.level().isClientSide) {
            // Impact particles
            for (int i = 0; i < 20; i++) {
                double offsetX = (this.random.nextDouble() - 0.5) * 1.5;
                double offsetY = (this.random.nextDouble() - 0.5) * 1.5;
                double offsetZ = (this.random.nextDouble() - 0.5) * 1.5;

                this.level().addParticle(ParticleTypes.SOUL,
                        this.getX() + offsetX,
                        this.getY() + offsetY,
                        this.getZ() + offsetZ,
                        0, 0.1, 0);
            }

            this.discard();
        }
    }

    private void playDeathEffects(LivingEntity target) {
        Level level = target.level();

        // Dark soul particles
        for (int i = 0; i < 30; i++) {
            double offsetX = (target.getRandom().nextDouble() - 0.5) * 2;
            double offsetY = (target.getRandom().nextDouble() - 0.5) * 2;
            double offsetZ = (target.getRandom().nextDouble() - 0.5) * 2;

            level.addParticle(ParticleTypes.SOUL,
                    target.getX() + offsetX,
                    target.getEyeY() + offsetY,
                    target.getZ() + offsetZ,
                    0, 0.1, 0);
        }

        // Ominous sound
        level.playSound(null,
                target.getX(), target.getY(), target.getZ(),
                SoundEvents.WITHER_DEATH,
                SoundSource.PLAYERS,
                1.0f, 0.8f);
    }
}

