package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.SpellBroadcast;
import io.github.realyusufismail.harrypotter.capabilities.KarmaHelper;
import io.github.realyusufismail.harrypotter.entities.AvadaKedavraEntity;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Avada Kedavra - The Killing Curse (Unforgivable)
 * Shoots a green projectile that kills on impact.
 *
 * WARNING: Using this spell has severe consequences:
 * - Permanently reduces max health by 1 HP (half a heart)
 * - Severely damages karma (-25)
 * - Marks you as a dark wizard
 * - The health penalty can NEVER be recovered
 * - Damages wand by HALF its durability due to immense power
 */
public class AvadaKedavraSpell extends Spell {

    private static final int WAND_DURABILITY_DIVISOR = 2;
    private static final int WAND_DURABILITY_LEFT = 1;
    private static final float PROJECTILE_SPEED = 1.5f;
    private static final float PROJECTILE_INACCURACY = 0.5f;

    public AvadaKedavraSpell() {
        super("avada_kedavra", 50, 200, SpellType.UNFORGIVABLE); // High cost, long cooldown
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult, float power) {
        if (level.isClientSide) {
            return true;
        }

        // PERMANENT CONSEQUENCE: Remove half a heart from caster
        KarmaHelper.useUnforgivableCurse(player);

        // Get new max health after penalty
        float newMaxHealth = player.getMaxHealth();
        int penaltyCount = KarmaHelper.getUnforgivableCount(player);

        // Warning message about permanent consequence
        player.displayClientMessage(
            Component.literal("§4⚠ AVADA KEDAVRA! ⚠"),
            false
        );
        player.displayClientMessage(
            Component.literal("§c§lYour soul is torn! Max health permanently reduced to "
                + (newMaxHealth / 2.0f) + " hearts."),
            false
        );
        player.displayClientMessage(
            Component.literal("§8Unforgivable curses used: " + penaltyCount),
            false
        );

        // DAMAGE WAND: The immense power damages wand by HALF its durability
        ItemStack wand = player.getMainHandItem();
        if (wand.isDamageableItem()) {
            int currentDamage = wand.getDamageValue();
            int maxDurability = wand.getMaxDamage();
            int halfDurability = maxDurability / WAND_DURABILITY_DIVISOR;

            // Damage wand by half its total durability
            wand.setDamageValue(Math.min(maxDurability - WAND_DURABILITY_LEFT, currentDamage + halfDurability));

            player.displayClientMessage(
                Component.literal("§c§lThe immense dark power damages your wand severely!"),
                false
            );
        }

        // Shoot green killing curse projectile
        AvadaKedavraEntity projectile = new AvadaKedavraEntity(level, player);

        // Set projectile velocity based on player's look direction
        Vec3 lookVec = player.getLookAngle();
        projectile.setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
        projectile.shoot(lookVec.x, lookVec.y, lookVec.z, PROJECTILE_SPEED, PROJECTILE_INACCURACY);

        level.addFreshEntity(projectile);

        level.playSound(null,
                player.getX(), player.getY(), player.getZ(),
                io.github.realyusufismail.harrypotter.core.init.HarryPotterSounds.AVADA_KEDAVRA_CAST.get(),
                SoundSource.PLAYERS,
                1.5f, 1.0f);
        SpellBroadcast.cast(player, this);

        return true;
    }
}

