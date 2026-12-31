package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.advancements.WizardProgress;
import io.github.realyusufismail.harrypotter.alley.DiagonAlley;
import io.github.realyusufismail.harrypotter.capabilities.WizardData;
import io.github.realyusufismail.harrypotter.network.PacketHandler;
import io.github.realyusufismail.harrypotter.spells.SpellAfterEffects;
import io.github.realyusufismail.harrypotter.worldgen.VillagePubs;
import net.minecraft.server.level.ServerPlayer;

public class PlayerTickHandler {
    public static void onPlayerTick(ServerPlayer player) {
        DiagonAlley.settleIn(player);
        DiagonAlley.catchFall(player);
        DiagonAlley.rememberStreet(player);
        ManaRegenHandler.regenerate(player);
        if (player.tickCount % 20 == 0 && VillagePubs.isInside(player.serverLevel(), player.blockPosition())) {
            WizardProgress.moment(player, WizardProgress.IN_LEAKY_CAULDRON);
        }
        SpellAfterEffects.countKills(player);
        WizardData.get(player).getSync().sendChanges(player, payload -> PacketHandler.sendToPlayer(payload, player));
    }
}
