package io.github.realyusufismail.harrypotter.entities;

import io.github.realyusufismail.harrypotter.alley.AlleyProtection;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.gameevent.GameEvent;
import io.github.realyusufismail.harrypotter.spells.SpellBroadcast;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import io.github.realyusufismail.harrypotter.util.ClientAccess;
import io.github.realyusufismail.harrypotter.capabilities.KarmaHelper;
import io.github.realyusufismail.harrypotter.capabilities.WizardStatsHelper;
import io.github.realyusufismail.harrypotter.spells.Spell;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Optional;

/**
 * Avada Kedavra projectile - green killing curse bolt.
 * Must be aimed at target. Kills on impact.
 */
public class AvadaKedavraEntity extends ThrowableProjectile {

    private static final float DAMAGE = Float.MAX_VALUE;
    private static final int LIFETIME_TICKS = 200;
    private Vec3 struckAt;
    private boolean trailEnded;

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

        if (this.level().isClientSide && !trailEnded) {
            ClientAccess.showSpellTrail.accept(this);
            trailEnded = struckAt != null;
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
                if (target != this.getOwner() && !(target instanceof ArmorStand)
                        && !AlleyProtection.isOllivander(target)) {
                    // Death effects first (before entity might be removed)
                    playDeathSound(target);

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
        Entity struck = result instanceof EntityHitResult hit ? hit.getEntity() : null;
        struckAt = struck == null ? result.getLocation() : struck.getBoundingBox().getCenter();
        if (!this.level().isClientSide) {
            SpellBroadcast.impact(this, SpellRegistry.AVADA_KEDAVRA, struckAt, struck);
        }
        super.onHit(result);

        if (!this.level().isClientSide) {
            this.discard();
        }
    }

    public Optional<Vec3> struckAt() {
        return Optional.ofNullable(struckAt);
    }

    @Override
    protected void doWaterSplashEffect() {
        Vec3 motion = getDeltaMovement();
        float volume = Math.min(1, (float) Math.sqrt(motion.x * motion.x * 0.2 + motion.y * motion.y
                + motion.z * motion.z * 0.2) * 0.2f);
        playSound(volume < 0.25f ? getSwimSplashSound() : getSwimHighSpeedSplashSound(), volume,
                1 + (random.nextFloat() - random.nextFloat()) * 0.4f);
        gameEvent(GameEvent.SPLASH);
    }

    private void playDeathSound(LivingEntity target) {
        Level level = target.level();

        // Ominous sound
        level.playSound(null,
                target.getX(), target.getY(), target.getZ(),
                SoundEvents.WITHER_DEATH,
                SoundSource.PLAYERS,
                1.0f, 0.8f);
    }
}

