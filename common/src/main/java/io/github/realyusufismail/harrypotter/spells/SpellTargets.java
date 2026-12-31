package io.github.realyusufismail.harrypotter.spells;

import io.github.realyusufismail.harrypotter.alley.AlleyProtection;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class SpellTargets {
    private SpellTargets() {
    }

    public static LivingEntity findLiving(Player caster, double range, double minDot) {
        return find(caster, LivingEntity.class, range, minDot);
    }

    public static <T extends Entity> T find(Player caster, Class<T> type, double range, double minDot) {
        Vec3 eyes = caster.getEyePosition();
        Vec3 look = caster.getLookAngle();
        T closest = null;
        double closestDistance = Double.MAX_VALUE;

        for (T entity : caster.level().getEntitiesOfClass(type, caster.getBoundingBox().inflate(range),
                entity -> entity != caster && entity.isAlive() && !entity.isSpectator()
                        && !AlleyProtection.isOllivander(entity)
                        && !(AlleyProtection.isFixture(entity) && AlleyProtection.stops(caster)))) {
            Vec3 toEntity = entity.getBoundingBox().getCenter().subtract(eyes);
            double distance = toEntity.length();
            if (distance <= range && distance < closestDistance
                    && toEntity.normalize().dot(look) > minDot
                    && canReach(caster, entity)) {
                closest = entity;
                closestDistance = distance;
            }
        }
        return closest;
    }

    public static boolean canReach(Player caster, Entity target) {
        return isClear(caster, target.getBoundingBox().getCenter()) || isClear(caster, target.getEyePosition());
    }

    public static Vec3 aimPoint(Player caster, Entity target) {
        Vec3 centre = target.getBoundingBox().getCenter();
        return isClear(caster, centre) ? centre : target.getEyePosition();
    }

    private static boolean isClear(Player caster, Vec3 point) {
        return caster.level().clip(new ClipContext(caster.getEyePosition(), point,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster)).getType() == HitResult.Type.MISS;
    }
}
