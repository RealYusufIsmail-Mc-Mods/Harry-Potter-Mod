package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.SpellBroadcast;
import io.github.realyusufismail.harrypotter.spells.CastLight;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellTargets;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Expelliarmus - The Disarming Charm
 *
 * Effects:
 * - Disarms the target, causing them to drop their held item
 * - Applies knockback to the target
 * - Classic Harry Potter defensive spell
 */
public class ExpelliarmusSpell extends Spell {

    private static final double RANGE = 10;
    private static final int PICK_UP_DELAY_TICKS = 40;

    public ExpelliarmusSpell() {
        super("expelliarmus", 15, 60, SpellType.CHARM); // 15 mana, 3 second cooldown
    }

    @Override
    public CastLight castLight() {
        return CastLight.BOLT;
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult, float power) {
        if (level.isClientSide) {
            return true;
        }

        // Try to find target entity
        LivingEntity target = SpellTargets.findLiving(player, RANGE, 0.7);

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

            droppedItem.setPickUpDelay(PICK_UP_DELAY_TICKS);
            level.addFreshEntity(droppedItem);
            target.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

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

        SpellBroadcast.cast(player, this, SpellTargets.aimPoint(player, target), target);

        return true;
    }
}
