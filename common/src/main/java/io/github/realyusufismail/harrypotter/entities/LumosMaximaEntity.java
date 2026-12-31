package io.github.realyusufismail.harrypotter.entities;

import net.minecraft.world.level.gameevent.GameEvent;
import io.github.realyusufismail.harrypotter.util.ClientAccess;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class LumosMaximaEntity extends Entity {
    public static final int LIFETIME_TICKS = 300;
    private static final double DRAG = 0.9;
    private static final double VISIBLE_DISTANCE = 128;

    public LumosMaximaEntity(EntityType<? extends LumosMaximaEntity> type, Level level) {
        super(type, level);
    }

    public LumosMaximaEntity(Level level, LivingEntity caster) {
        this(HarryPotterEntities.LUMOS_MAXIMA.get(), level);
        setPos(caster.getX(), caster.getEyeY() - getBbHeight() / 2, caster.getZ());
    }

    public void send(Vec3 direction, double speed) {
        setDeltaMovement(direction.normalize().scale(speed));
        hasImpulse = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 motion = getDeltaMovement();
        if (motion.lengthSqr() > 0) {
            move(MoverType.SELF, motion);
            boolean stops = horizontalCollision || verticalCollision || motion.lengthSqr() < 1.0E-4;
            setDeltaMovement(stops ? Vec3.ZERO : motion.scale(DRAG));
        }
        if (level().isClientSide) {
            ClientAccess.showSpellTrail.accept(this);
        } else if (tickCount >= LIFETIME_TICKS) {
            discard();
        }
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

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < VISIBLE_DISTANCE * VISIBLE_DISTANCE;
    }

    @Override
    public boolean canChangeDimensions(Level from, Level to) {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }
}
