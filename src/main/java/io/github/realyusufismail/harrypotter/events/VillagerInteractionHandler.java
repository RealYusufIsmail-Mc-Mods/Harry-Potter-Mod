package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterVillagers;
import io.github.realyusufismail.harrypotter.dialogue.DialogueManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.List;

/**
 * Handles interactions with custom villagers like Mr. Ollivander.
 * Triggers dialogue before opening the trading interface.
 */
@EventBusSubscriber(modid = HarryPotterMod.MODID)
public class VillagerInteractionHandler {

    // Track if dialogue was just shown to prevent immediate trading
    private static long lastDialogueTime = 0;

    @SubscribeEvent
    public static void onVillagerInteract(PlayerInteractEvent.EntityInteract event) {
        // Only handle server-side and villager interactions
        if (event.getLevel().isClientSide()) {
            return;
        }

        if (!(event.getTarget() instanceof Villager villager)) {
            return;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        // Check if this is a Wandmaker (Mr. Ollivander)
        if (villager.getVillagerData().getProfession() == HarryPotterVillagers.WANDMAKER.get()) {

            // Check if dialogue was recently shown (prevent spam)
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastDialogueTime < 3000) {
                // Allow trading if dialogue was shown in last 3 seconds
                return;
            }

            // Get and send dialogue
            List<Component> dialogue = DialogueManager.getOllivanderDialogue(player, villager);

            // Send dialogue messages
            for (Component message : dialogue) {
                player.sendSystemMessage(message);
            }

            lastDialogueTime = currentTime;

            // Don't cancel event - let trading proceed after dialogue
        }
    }
}

