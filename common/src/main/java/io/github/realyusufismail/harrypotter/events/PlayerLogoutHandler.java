package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;
import net.minecraft.server.level.ServerPlayer;

public class PlayerLogoutHandler {
    public static void onPlayerLogout(ServerPlayer player) {
        LumosSpell.removeAllPlayerLights(player.getUUID(), player.level());
        ManaRegenHandler.cleanupPlayer(player.getUUID());
        HarryPotterMod.LOGGER.debug("Cleaned up data for player: {}", player.getName().getString());
    }
}
