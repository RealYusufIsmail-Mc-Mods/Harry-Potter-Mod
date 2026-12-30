package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterVillagers;
import io.github.realyusufismail.harrypotter.dialogue.DialogueManager;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Handles interactions with custom villagers like Mr. Ollivander.
 * Triggers dialogue before opening the trading interface.
 */
public class VillagerInteractionHandler {

    private static final Map<UUID, Long> LAST_DIALOGUE = new HashMap<>();

    public static void onPlayerLogout(UUID player) {
        LAST_DIALOGUE.remove(player);
    }

    public static boolean onEntityInteract(Player interactor, Level level, Entity target) {
        if (level.isClientSide()) {
            return false;
        }

        if (!(target instanceof Villager villager)) {
            return false;
        }

        if (!(interactor instanceof ServerPlayer player)) {
            return false;
        }

        // Check if the villager is a Wandmaker
        if (villager.getVillagerData().getProfession() == HarryPotterVillagers.WANDMAKER.get()) {
            // Wandmakers from 0.0.5.1 and older keep the offer they were saved with
            if (!villager.isTrading()) {
                villager.getOffers().removeIf(offer -> offer.getResult().is(HarryPotterItemsInit.ELDER_WAND.get()));
            }

            // Check if dialogue was recently shown (prevent spam)
            long currentTime = System.currentTimeMillis();
            Long lastDialogueTime = LAST_DIALOGUE.get(player.getUUID());
            if (lastDialogueTime != null && currentTime - lastDialogueTime < 3000) {
                // Allow trading if dialogue was shown in last 3 seconds
                return false;
            }

            // Get and send dialogue
            List<Component> dialogue = DialogueManager.getOllivanderDialogue(player, villager);

            // Send dialogue messages
            for (Component message : dialogue) {
                player.sendSystemMessage(message);
            }

            LAST_DIALOGUE.put(player.getUUID(), currentTime);

            // Don't cancel event - let trading proceed after dialogue
            return true;
        }
        return false;
    }
}

