package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.spells.SpellAfterEffects;
import io.github.realyusufismail.harrypotter.spells.SpellCooldowns;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;
import net.minecraft.server.level.ServerPlayer;

public class PlayerLogoutHandler {
    public static void onPlayerLogout(ServerPlayer player) {
        LumosSpell.removeAllPlayerLights(player.getUUID(), player.level());
        ManaRegenHandler.cleanupPlayer(player.getUUID());
        SpellCooldowns.clear(player.getUUID());
        SpellAfterEffects.clear(player.getUUID());
        VillagerInteractionHandler.onPlayerLogout(player.getUUID());
        HarryPotterMod.LOGGER.debug("Cleaned up data for player: {}", player.getName().getString());
    }
}
