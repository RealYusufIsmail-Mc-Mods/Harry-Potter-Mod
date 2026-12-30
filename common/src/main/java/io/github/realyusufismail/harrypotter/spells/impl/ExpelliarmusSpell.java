package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Expelliarmus - The Disarming Charm
 *
 * Effects:
 * - Disarms the target, causing them to drop their held item
 * - Applies knockback to the target
 * - Classic Harry Potter defensive spell
 */
public class ExpelliarmusSpell extends Spell {

    public ExpelliarmusSpell() {
        super("expelliarmus", 15, 60, SpellType.CHARM); // 15 mana, 3 second cooldown
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult) {
        if (level.isClientSide) {
            return true;
        }

        // Try to find target entity
        LivingEntity target = findTarget(player, level, hitResult);

        if (target == null) {
            player.displayClientMessage(
                Component.literal("§7No target found for Expelliarmus"),
                true
            );
            return false;
        }

        // Disarm the target - make them drop their held item
        ItemStack heldItem = target.getMainHandItem();
        if (!heldItem.isEmpty()) {
            // Drop the item
            ItemEntity droppedItem = new ItemEntity(
                level,
                target.getX(),
                target.getY() + 1,
                target.getZ(),
                heldItem.copy()
            );

            // Give it some velocity away from the target
            Vec3 knockbackDir = target.position().subtract(player.position()).normalize();
            droppedItem.setDeltaMovement(
                knockbackDir.x * 0.5,
                0.4,
                knockbackDir.z * 0.5
            );

            level.addFreshEntity(droppedItem);
            target.setItemInHand(target.getUsedItemHand(), ItemStack.EMPTY);

            player.displayClientMessage(
                Component.literal("§e✦ §6Disarmed " + target.getName().getString() + "! §e✦"),
                true
            );
        } else {
            player.displayClientMessage(
                Component.literal("§7Target has nothing to disarm!"),
                true
            );
        }

        // Apply knockback regardless
        Vec3 knockbackDir = target.position().subtract(player.position()).normalize();
        target.knockback(0.8, -knockbackDir.x, -knockbackDir.z);

        // Play custom sound
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
            io.github.realyusufismail.harrypotter.core.init.HarryPotterSounds.EXPELLIARMUS_CAST.get(),
            SoundSource.PLAYERS, 1.0f, 1.0f);

        return true;
    }

    private LivingEntity findTarget(Player player, Level level, HitResult hitResult) {
        // First check if we hit an entity directly
        if (hitResult instanceof EntityHitResult entityHit) {
            Entity entity = entityHit.getEntity();
            if (entity instanceof LivingEntity living && living != player) {
                return living;
            }
        }

        // Otherwise, look for entities in a cone in front of the player
        Vec3 lookVec = player.getLookAngle();
        Vec3 eyePos = player.getEyePosition();

        // Check in a 10-block range
        AABB searchArea = player.getBoundingBox().inflate(10);
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, searchArea,
            e -> e != player && e.isAlive());

        LivingEntity closest = null;
        double closestDist = Double.MAX_VALUE;

        for (LivingEntity entity : entities) {
            Vec3 toEntity = entity.position().add(0, entity.getBbHeight() / 2, 0).subtract(eyePos);
            double dist = toEntity.length();

            if (dist > 10) continue; // Too far

            // Check if entity is roughly in the direction player is looking
            double dot = toEntity.normalize().dot(lookVec);
            if (dot > 0.7) { // Within ~45 degree cone
                if (dist < closestDist) {
                    closest = entity;
                    closestDist = dist;
                }
            }
        }

        return closest;
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            Vec3 lookVec = player.getLookAngle();

            // Red sparks shooting forward
            for (int i = 0; i < 20; i++) {
                double progress = i * 0.5;
                double offsetX = (player.getRandom().nextDouble() - 0.5) * 0.3;
                double offsetY = (player.getRandom().nextDouble() - 0.5) * 0.3;
                double offsetZ = (player.getRandom().nextDouble() - 0.5) * 0.3;

                level.addParticle(ParticleTypes.CRIT,
                    player.getX() + lookVec.x * progress + offsetX,
                    player.getEyeY() + lookVec.y * progress + offsetY,
                    player.getZ() + lookVec.z * progress + offsetZ,
                    lookVec.x * 0.5, lookVec.y * 0.5, lookVec.z * 0.5);
            }

            // Spark burst at cast point
            for (int i = 0; i < 10; i++) {
                double offsetX = (player.getRandom().nextDouble() - 0.5) * 0.5;
                double offsetY = (player.getRandom().nextDouble() - 0.5) * 0.5;
                double offsetZ = (player.getRandom().nextDouble() - 0.5) * 0.5;

                level.addParticle(ParticleTypes.ENCHANT,
                    player.getX() + lookVec.x + offsetX,
                    player.getEyeY() + lookVec.y + offsetY,
                    player.getZ() + lookVec.z + offsetZ,
                    0, 0.1, 0);
            }
        }
    }
}
