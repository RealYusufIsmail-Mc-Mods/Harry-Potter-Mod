package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.ManaCapability;
import io.github.realyusufismail.harrypotter.capabilities.KarmaCapability;
import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeCapability;
import io.github.realyusufismail.harrypotter.capabilities.WizardStatsCapability;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterAttachments;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/**
 * Handles cleanup when players disconnect or worlds unload.
 * Also handles data persistence across death/respawn.
 * Critical for preventing memory leaks with Lumos light sources.
 *
 * @author RealYusufIsmail
 * @since 0.0.1
 */
@EventBusSubscriber(modid = HarryPotterMod.MODID)
public class PlayerCleanupHandler {

    /**
     * Copy player data when they respawn after death.
     * This ensures mana, karma, spell knowledge, and stats persist.
     */
    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        Player newPlayer = event.getEntity();

        // Always copy data, regardless of death or dimension change
        // Mana - copy current value (optionally restore to full on death)
        ManaCapability oldMana = original.getData(HarryPotterAttachments.MANA);
        ManaCapability newMana = newPlayer.getData(HarryPotterAttachments.MANA);

        if (event.isWasDeath()) {
            // On death, restore mana to full but keep max mana and other settings
            newMana.setMaxMana(oldMana.getMaxMana());
            newMana.setMana(oldMana.getMaxMana()); // Full mana on respawn
            newMana.setRegenRate(oldMana.getRegenRate());
            newMana.setLumosActive(false); // Lumos turns off on death
        } else {
            // Dimension change - keep everything
            newMana.setMaxMana(oldMana.getMaxMana());
            newMana.setMana(oldMana.getMana());
            newMana.setRegenRate(oldMana.getRegenRate());
            newMana.setLumosActive(oldMana.hasLumosActive());
        }

        // Karma - always persists (even through death)
        KarmaCapability oldKarma = original.getData(HarryPotterAttachments.KARMA);
        KarmaCapability newKarma = newPlayer.getData(HarryPotterAttachments.KARMA);
        newKarma.setKarma(oldKarma.getKarma());
        // Copy unforgivable count by incrementing
        for (int i = 0; i < oldKarma.getUnforgivableCount(); i++) {
            newKarma.incrementUnforgivableCount();
        }

        // Spell Knowledge - always persists
        SpellKnowledgeCapability oldSpells = original.getData(HarryPotterAttachments.SPELL_KNOWLEDGE);
        SpellKnowledgeCapability newSpells = newPlayer.getData(HarryPotterAttachments.SPELL_KNOWLEDGE);
        for (String spell : oldSpells.getKnownSpells()) {
            newSpells.learnSpell(spell);
        }

        // Wizard Stats - always persists
        WizardStatsCapability oldStats = original.getData(HarryPotterAttachments.WIZARD_STATS);
        WizardStatsCapability newStats = newPlayer.getData(HarryPotterAttachments.WIZARD_STATS);
        newStats.copyFrom(oldStats);

        HarryPotterMod.LOGGER.debug("Copied player data for {} (wasDeath: {})",
                newPlayer.getName().getString(), event.isWasDeath());
    }

    /**
     * Sync player state when they log in (restore Lumos from saved data)
     */
    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            // Sync Lumos state from persistent data
            LumosSpell.syncLumosStateFromData(player);

            HarryPotterMod.LOGGER.debug("Synced Lumos state for joining player: {}", player.getName().getString());
        }
    }

    /**
     * Clean up player data when they log out
     */
    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            // Remove Lumos state
            LumosSpell.removeAllPlayerLights(player.getUUID(), player.level());

            // Clean up mana regeneration counter
            ManaRegenHandler.cleanupPlayer(player.getUUID());

            HarryPotterMod.LOGGER.debug("Cleaned up data for player: {}", player.getName().getString());
        }
    }

    /**
     * Clean up all player data when world unloads (critical for preventing memory leaks)
     */
    @SubscribeEvent
    public static void onWorldUnload(LevelEvent.Unload event) {
        if (!event.getLevel().isClientSide()) {
            // Clear all Lumos states on server
            LumosSpell.clearAllLumos();
            HarryPotterMod.LOGGER.debug("Cleared all Lumos states on world unload (server)");
        } else {
            // Client-side cleanup - LambDynamicLights handles its own cleanup via item system
            LumosSpell.clearAllLumos();
            HarryPotterMod.LOGGER.debug("Cleared Lumos states on world unload (client)");
        }
    }
}

