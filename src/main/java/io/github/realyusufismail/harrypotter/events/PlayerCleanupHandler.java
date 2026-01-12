package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.compat.WandLightingHandler;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/**
 * Handles cleanup when players disconnect or worlds unload.
 * Also clears state on login to ensure clean slate.
 * Critical for preventing memory leaks with Lumos light sources.
 */
@EventBusSubscriber(modid = HarryPotterMod.MODID)
public class PlayerCleanupHandler {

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
            // Clean up client-side light sources
            WandLightingHandler.cleanupAllLights();
            HarryPotterMod.LOGGER.debug("Cleaned up all light sources on world unload (client)");
        }
    }
}

