package io.github.realyusufismail.harrypotter.spells.impl;

import java.util.Comparator;
import io.github.realyusufismail.harrypotter.network.SpellEffectPacket;
import io.github.realyusufismail.harrypotter.spells.SpellBroadcast;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellTargets;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Accio - The Summoning Charm
 *
 * Effects:
 * - Pulls all nearby items towards the caster
 * - 10 block range
 * - Classic utility spell
 */
public class AccioSpell extends Spell {
    private static final double PULL_RANGE = 10.0;
    private static final double PULL_STRENGTH = 0.5; // Increased for better effect

    public AccioSpell() {
        super("accio", 10, 60, SpellType.CHARM);
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult, float power) {
        if (level.isClientSide) {
            return true;
        }

        Vec3 playerPos = player.position().add(0, 0.5, 0); // Pull to player's body center
        AABB searchBox = new AABB(
            playerPos.x - PULL_RANGE, playerPos.y - PULL_RANGE, playerPos.z - PULL_RANGE,
            playerPos.x + PULL_RANGE, playerPos.y + PULL_RANGE, playerPos.z + PULL_RANGE
        );

        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, searchBox,
            item -> SpellTargets.canReach(player, item));

        if (items.isEmpty()) {
            player.displayClientMessage(
                Component.literal("§7No items nearby to summon"),
                true
            );
            return false;
        }

        SpellBroadcast.cast(player, this, items.stream()
                .sorted(Comparator.comparingDouble(player::distanceToSqr))
                .limit(SpellEffectPacket.MAX_POINTS)
                .map(item -> item.getBoundingBox().getCenter())
                .toList(), null, 0);

        int itemCount = 0;
        for (ItemEntity item : items) {
            Vec3 itemPos = item.position();
            Vec3 direction = playerPos.subtract(itemPos).normalize();
            double distance = playerPos.distanceTo(itemPos);

            // Stronger pull for closer items
            double pullForce = PULL_STRENGTH * (1 + (PULL_RANGE - distance) / PULL_RANGE);

            item.setDeltaMovement(direction.scale(pullForce));
            item.setNoGravity(false); // Ensure gravity works
            item.hurtMarked = true; // Force sync
            itemCount++;
        }

        // Play custom sound
        level.playSound(null, player.blockPosition(),
            io.github.realyusufismail.harrypotter.core.init.HarryPotterSounds.ACCIO_CAST.get(),
            SoundSource.PLAYERS, 0.8f, 1.2f);

        // Feedback
        player.displayClientMessage(
            Component.literal("§e✦ §6ACCIO! §e✦ §7Summoning " + itemCount + " item(s)"),
            true
        );

        return true;
    }
}

