package io.github.realyusufismail.harrypotter.entities.projectile;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Killing Curse Projectile - Green beam that travels until it hits an entity.
 *
 * Behavior:
 * - Travels in straight line like an arrow
 * - Passes through non-solid blocks (like air, grass, etc)
 * - Stops on solid block collision
 * - Instant kill on entity hit (no dodging once hit)
 * - Green particle trail
 * - Creepy sound effects
 *
 * TODO: Implement full projectile behavior
 */
public class KillingCurseProjectile extends ThrowableProjectile {

    private static final double PROJECTILE_SPEED = 2.0;
    private static final int MAX_LIFETIME = 200; // 10 seconds max travel time

    private int ticksAlive = 0;

    public KillingCurseProjectile(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public KillingCurseProjectile(Level level, LivingEntity shooter) {
        // TODO: Use custom entity type
        super(null, shooter, level);

        // Set initial velocity based on shooter's look direction
        Vec3 lookVec = shooter.getLookAngle();
        this.setDeltaMovement(lookVec.scale(PROJECTILE_SPEED));
    }

    @Override
    public void tick() {
        super.tick();

        ticksAlive++;

        // Remove projectile after max lifetime
        if (ticksAlive > MAX_LIFETIME) {
            this.discard();
            return;
        }

        // TODO: Spawn green particle trail
        if (level().isClientSide()) {
            spawnParticleTrail();
        }

        // TODO: Play eerie sound periodically
        if (ticksAlive % 5 == 0) {
            playTravelSound();
        }
    }

    /**
     * Spawn green particles behind the projectile as it travels.
     */
    private void spawnParticleTrail() {
        // TODO: Spawn SOUL_FIRE_FLAME particles (green color)
        // level().addParticle(
        //     ParticleTypes.SOUL_FIRE_FLAME,
        //     this.getX(), this.getY(), this.getZ(),
        //     0, 0, 0
        // );

        // Add some smoke for dramatic effect
        // level().addParticle(
        //     ParticleTypes.SMOKE,
        //     this.getX(), this.getY(), this.getZ(),
        //     0, 0, 0
        // );
    }

    /**
     * Play creepy sound as projectile travels.
     */
    private void playTravelSound() {
        // TODO: Add custom whooshing/screaming sound
        // level().playLocalSound(
        //     this.getX(), this.getY(), this.getZ(),
        //     SoundEvents.SOUL_ESCAPE,
        //     SoundSource.PLAYERS,
        //     0.2F, 1.5F, false
        // );
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);

        Entity hitEntity = result.getEntity();

        // TODO: Apply instant kill effect
        if (hitEntity instanceof LivingEntity living) {
            // Instant death - unavoidable
            // living.hurt(
            //     level().damageSources().magic(),
            //     Float.MAX_VALUE // Instant kill
            // );

            // Play death sound
            // level().playSound(
            //     null,
            //     hitEntity.getX(), hitEntity.getY(), hitEntity.getZ(),
            //     SoundEvents.WITHER_HURT,
            //     SoundSource.HOSTILE,
            //     1.0F, 0.5F
            // );

            // Spawn death particles
            spawnDeathParticles(hitEntity.position());
        }

        // Remove projectile after hit
        this.discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);

        // TODO: Spawn impact particles
        // Vec3 hitPos = result.getLocation();
        // ((ServerLevel) level()).sendParticles(
        //     ParticleTypes.SOUL_FIRE_FLAME,
        //     hitPos.x, hitPos.y, hitPos.z,
        //     20, 0.2, 0.2, 0.2, 0.1
        // );

        // Play impact sound
        // level().playSound(
        //     null,
        //     hitPos.x, hitPos.y, hitPos.z,
        //     SoundEvents.GLASS_BREAK,
        //     SoundSource.BLOCKS,
        //     0.5F, 1.2F
        // );

        // Remove projectile after hitting block
        this.discard();
    }

    /**
     * Spawn dramatic particles when entity is killed.
     */
    private void spawnDeathParticles(Vec3 position) {
        // TODO: Green explosion particles
        // ((ServerLevel) level()).sendParticles(
        //     ParticleTypes.SOUL_FIRE_FLAME,
        //     position.x, position.y + 1.0, position.z,
        //     50, 0.5, 0.5, 0.5, 0.2
        // );

        // Black smoke
        // ((ServerLevel) level()).sendParticles(
        //     ParticleTypes.LARGE_SMOKE,
        //     position.x, position.y + 1.0, position.z,
        //     30, 0.3, 0.5, 0.3, 0.1
        // );
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        // TODO: Add any synced data needed (like color, size, etc)
    }

    // TODO: Add methods for:
    // - Preventing explosion damage: override hurt() method
    // - Making unpickable: already handled by base class
    // - Making unattackable: override isInvulnerable() if needed
}

