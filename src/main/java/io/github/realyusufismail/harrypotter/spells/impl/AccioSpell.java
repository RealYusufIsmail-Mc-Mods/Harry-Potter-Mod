package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class AccioSpell extends Spell {
    private static final double PULL_RANGE = 10.0;
    private static final double PULL_STRENGTH = 0.3;

    public AccioSpell() {
        super("accio", 10, 60, SpellType.CHARM);
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult) {
        Vec3 playerPos = player.position();
        AABB searchBox = new AABB(playerPos.x - PULL_RANGE, playerPos.y - PULL_RANGE, playerPos.z - PULL_RANGE,
                playerPos.x + PULL_RANGE, playerPos.y + PULL_RANGE, playerPos.z + PULL_RANGE);

        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, searchBox);

        if (!items.isEmpty()) {
            for (ItemEntity item : items) {
                Vec3 itemPos = item.position();
                Vec3 direction = playerPos.subtract(itemPos).normalize();

                item.setDeltaMovement(direction.scale(PULL_STRENGTH));

                if (level.isClientSide) {
                    Vec3 particlePos = itemPos.add(direction.scale(0.5));
                    level.addParticle(ParticleTypes.ENCHANT,
                            particlePos.x, particlePos.y + 0.5, particlePos.z,
                            direction.x * 0.1, direction.y * 0.1, direction.z * 0.1);
                }
            }

            playEffects(player, level);
            return true;
        }

        return false;
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            Vec3 lookVec = player.getLookAngle();
            for (int i = 0; i < 20; i++) {
                double distance = i * 0.5;
                level.addParticle(ParticleTypes.ENCHANT,
                        player.getX() + lookVec.x * distance,
                        player.getEyeY() + lookVec.y * distance,
                        player.getZ() + lookVec.z * distance,
                        0, 0, 0);
            }
        }

        level.playSound(null, player.blockPosition(),
                SoundEvents.ENDER_PEARL_THROW,
                SoundSource.PLAYERS, 0.5f, 1.2f);
    }
}

