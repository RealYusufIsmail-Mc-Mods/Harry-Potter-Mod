package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.capabilities.ManaHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class PlayerRespawnHandler {
    public static void onPlayerRespawn(ServerPlayer player) {
        ManaHelper.setMana(player, ManaHelper.getMaxMana(player));
        player.sendSystemMessage(Component.literal("§bYour mana has been restored!"));
    }
}
