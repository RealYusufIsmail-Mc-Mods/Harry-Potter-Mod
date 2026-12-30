package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.capabilities.WizardData;
import io.github.realyusufismail.harrypotter.items.WandItem;
import io.github.realyusufismail.harrypotter.light.WandTip;
import io.github.realyusufismail.harrypotter.network.LumosPacket;
import io.github.realyusufismail.harrypotter.network.PacketHandler;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;

import io.github.realyusufismail.harrypotter.util.ClientAccess;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

/**
 * Lumos Spell - The Wand-Lighting Charm.
 * <p>
 * The server keeps who has Lumos on, saves it on the player and tells every client, which draws the light from the
 * wand tip while the player holds a wand. Cast it again or use {@link NoxSpell} to turn it off.
 * </p>
 *
 * @author RealYusufIsmail
 * @see NoxSpell
 * @since 0.0.1
 */
public class LumosSpell extends Spell {
    // Track which players have Lumos active (for wand glowing)
    // Using ConcurrentHashMap.newKeySet() for thread-safe Set
    private static final Set<UUID> ACTIVE_LUMOS = ConcurrentHashMap.newKeySet();

    public static BiConsumer<ServerPlayer, LumosPacket> sender =
            (player, packet) -> PacketHandler.sendToPlayer(packet, player);

    public LumosSpell() {
        super("lumos", 5, 40, SpellType.CHARM);
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult, float power) {
        if (level.isClientSide) {
            return true;
        }

        // Check if already active
        if (hasActiveLumos(player)) {
            player.displayClientMessage(
                Component.literal("§eLumos is already active! Use Nox to deactivate."),
                true
            );
            return false;
        }

        set((ServerPlayer) player, true);

        // Success message
        player.displayClientMessage(
            Component.literal("§e✦ Lumos! ✦ §7(Wand tip glows with light)"),
            true
        );

        playEffects(player, level);
        return true;
    }

    /**
     * Remove Lumos effect (called by Nox spell)
     */
    public static void removeLumos(Player player, Level level) {
        if (level.isClientSide) {
            return;
        }

        if (hasActiveLumos(player)) {
            set((ServerPlayer) player, false);

            player.displayClientMessage(
                Component.literal("§7✦ Nox! ✦ §8(Light extinguished)"),
                true
            );
        }
    }

    /**
     * Turn the light off for everyone else when a player leaves. The saved flag stays, so it comes back.
     */
    public static void removeAllPlayerLights(ServerPlayer player) {
        if (ACTIVE_LUMOS.remove(player.getUUID())) {
            tellEveryoneBut(player);
        }
    }

    /**
     * Clear all Lumos states (called when the server stops)
     */
    public static void clearAllLumos() {
        ACTIVE_LUMOS.clear();
    }

    /**
     * Sync Lumos state from persistent data (called on player login)
     */
    public static void syncLumosStateFromData(ServerPlayer player) {
        boolean lit = WizardData.get(player).getMana().hasLumosActive();
        if (lit ? ACTIVE_LUMOS.add(player.getUUID()) : ACTIVE_LUMOS.remove(player.getUUID())) {
            tellEveryoneBut(player);
        }
        sender.accept(player, LumosPacket.of(ACTIVE_LUMOS));

        if (lit) {
            player.displayClientMessage(
                Component.literal("§e✦ Lumos Restored ✦ §7(from previous session)"),
                true
            );
        }
    }

    /**
     * A respawned player keeps the UUID, so follow what death did to the saved flag
     */
    public static void syncLumosStateAfterRespawn(ServerPlayer player) {
        set(player, WizardData.get(player).getMana().hasLumosActive());
    }

    private static void set(ServerPlayer player, boolean lit) {
        WizardData.get(player).getMana().setLumosActive(lit);
        if (lit ? ACTIVE_LUMOS.add(player.getUUID()) : ACTIVE_LUMOS.remove(player.getUUID())) {
            LumosPacket packet = LumosPacket.of(ACTIVE_LUMOS);
            player.server.getPlayerList().getPlayers().forEach(other -> sender.accept(other, packet));
        }
    }

    private static void tellEveryoneBut(ServerPlayer player) {
        LumosPacket packet = LumosPacket.of(ACTIVE_LUMOS);
        for (ServerPlayer other : player.server.getPlayerList().getPlayers()) {
            if (!other.getUUID().equals(player.getUUID())) {
                sender.accept(other, packet);
            }
        }
    }

    /**
     * Check if player has active Lumos
     */
    public static boolean hasActiveLumos(Player player) {
        return ACTIVE_LUMOS.contains(player.getUUID());
    }

    /**
     * Get total active Lumos count (for debugging)
     */
    public static int getActiveLightCount() {
        return ACTIVE_LUMOS.size();
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            boolean leftArm = (player.getMainHandItem().getItem() instanceof WandItem)
                    == (player.getMainArm() == HumanoidArm.LEFT);
            Vec3 tip = ClientAccess.firstPerson.getAsBoolean()
                    ? WandTip.firstPerson(player.getEyePosition(), player.getYRot(), player.getXRot(), leftArm)
                    : WandTip.thirdPerson(player.position(), player.yBodyRot, leftArm, player.isCrouching());
            for (int i = 0; i < 5; i++) {
                level.addParticle(ParticleTypes.END_ROD,
                        tip.x + (player.getRandom().nextDouble() - 0.5) * 0.1,
                        tip.y + (player.getRandom().nextDouble() - 0.5) * 0.1,
                        tip.z + (player.getRandom().nextDouble() - 0.5) * 0.1,
                        0, 0.02, 0);
            }
        }

        // Custom sound support
        if (!level.isClientSide) {
            level.playSound(null,
                    player.getX(), player.getY(), player.getZ(),
                    io.github.realyusufismail.harrypotter.core.init.HarryPotterSounds.LUMOS_CAST.get(),
                    SoundSource.PLAYERS,
                    1.5f, 1.0f);
        }
    }
}

