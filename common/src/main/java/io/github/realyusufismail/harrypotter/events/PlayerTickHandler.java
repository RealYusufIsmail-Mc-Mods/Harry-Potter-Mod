package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.capabilities.WizardData;
import io.github.realyusufismail.harrypotter.network.PacketHandler;
import net.minecraft.server.level.ServerPlayer;

public class PlayerTickHandler {
    public static void onPlayerTick(ServerPlayer player) {
        ManaRegenHandler.onPlayerTick(player);
        WizardData.get(player).getSync().sendChanges(player, payload -> PacketHandler.sendToPlayer(payload, player));
    }
}
