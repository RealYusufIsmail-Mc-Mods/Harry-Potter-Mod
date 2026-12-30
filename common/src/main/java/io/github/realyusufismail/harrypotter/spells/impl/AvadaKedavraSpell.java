package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.capabilities.KarmaHelper;
import io.github.realyusufismail.harrypotter.capabilities.ManaHelper;
import io.github.realyusufismail.harrypotter.entities.AvadaKedavraEntity;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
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

    public AvadaKedavraSpell() {
        super("avada_kedavra", 50, 200, SpellType.UNFORGIVABLE); // High cost, long cooldown
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult) {
        if (level.isClientSide) {
            return true;
        }

        // Check mana
        if (!ManaHelper.hasMana(player, getManaCost())) {
            player.displayClientMessage(
                Component.literal("§cNot enough mana! (" + ManaHelper.getMana(player) + "/" + getManaCost() + ")"),
                true
            );
            return false;
        }

        // Consume mana
        ManaHelper.consumeMana(player, getManaCost());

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
            int halfDurability = maxDurability / 2;

            // Damage wand by half its total durability
            wand.setDamageValue(Math.min(maxDurability - 1, currentDamage + halfDurability));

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
        projectile.shoot(lookVec.x, lookVec.y, lookVec.z, 1.5f, 0.5f);

        level.addFreshEntity(projectile);

        // Dramatic effects
        playEffects(player, level);

        return true;
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            // BLAST WAVE EFFECT - Green expanding ring
            for (int ring = 0; ring < 3; ring++) {
                double radius = 0.5 + (ring * 0.5);
                int particlesInRing = 20 + (ring * 10);

                for (int i = 0; i < particlesInRing; i++) {
                    double angle = (2 * Math.PI * i) / particlesInRing;
                    double offsetX = Math.cos(angle) * radius;
                    double offsetZ = Math.sin(angle) * radius;

                    // Expanding outward motion
                    double velocityX = Math.cos(angle) * 0.3;
                    double velocityZ = Math.sin(angle) * 0.3;

                    level.addParticle(ParticleTypes.SOUL,
                            player.getX() + offsetX,
                            player.getEyeY(),
                            player.getZ() + offsetZ,
                            velocityX, 0, velocityZ);

                    // Add glow for extra effect
                    level.addParticle(ParticleTypes.GLOW,
                            player.getX() + offsetX,
                            player.getEyeY(),
                            player.getZ() + offsetZ,
                            velocityX * 0.5, 0, velocityZ * 0.5);
                }
            }

            // Dark green soul particles burst from caster (upward)
            for (int i = 0; i < 40; i++) {
                double offsetX = (player.getRandom().nextDouble() - 0.5) * 2.0;
                double offsetY = player.getRandom().nextDouble() * 0.5;
                double offsetZ = (player.getRandom().nextDouble() - 0.5) * 2.0;

                level.addParticle(ParticleTypes.SOUL,
                        player.getX() + offsetX,
                        player.getEyeY() + offsetY,
                        player.getZ() + offsetZ,
                        0, 0.1, 0);
            }

            // Explosion particles at feet
            for (int i = 0; i < 15; i++) {
                double offsetX = (player.getRandom().nextDouble() - 0.5) * 1.5;
                double offsetZ = (player.getRandom().nextDouble() - 0.5) * 1.5;

                level.addParticle(ParticleTypes.EXPLOSION,
                        player.getX() + offsetX,
                        player.getY() + 0.1,
                        player.getZ() + offsetZ,
                        0, 0, 0);
            }
        }

        // Custom sound - uses registered sound event
        if (!level.isClientSide) {
            level.playSound(null,
                    player.getX(), player.getY(), player.getZ(),
                    io.github.realyusufismail.harrypotter.core.init.HarryPotterSounds.AVADA_KEDAVRA_CAST.get(),
                    SoundSource.PLAYERS,
                    1.5f, 1.0f);
        }
    }
}

