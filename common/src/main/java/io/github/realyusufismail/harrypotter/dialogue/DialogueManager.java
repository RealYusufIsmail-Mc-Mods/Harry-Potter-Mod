package io.github.realyusufismail.harrypotter.dialogue;

import io.github.realyusufismail.harrypotter.capabilities.WizardData;
import io.github.realyusufismail.harrypotter.events.PlayerJoinHandler;
import io.github.realyusufismail.harrypotter.items.WandItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;

import java.util.*;

/**
 * Manages NPC dialogue for the Harry Potter mod.
 * Provides context-aware conversations for villagers like Mr. Ollivander.
 */
public class DialogueManager {

    private static final Map<UUID, Integer> INTERACTION_COUNT = new HashMap<>();
    private static final Map<UUID, Long> TOM_LAST_SPOKE = new HashMap<>();
    private static final int TOM_PAUSE = 60;
    private static final String TOM = "dialogue.harrypottermod.tom.";

    public static boolean talkToTom(ServerPlayer player, boolean wallWorks) {
        long now = player.serverLevel().getGameTime();
        Long last = TOM_LAST_SPOKE.put(player.getUUID(), now);
        if (last != null && now - last < TOM_PAUSE) {
            TOM_LAST_SPOKE.put(player.getUUID(), last);
            return false;
        }
        String wall = !wallWorks ? "broken" : hasWand(player) ? "wall" : "open";
        for (String line : List.of(last == null ? "welcome" : "welcome_back", wall, tomHint(player))) {
            player.sendSystemMessage(Component.translatable(TOM + "says",
                    Component.translatable("entity.harrypottermod.tom").withStyle(ChatFormatting.DARK_PURPLE),
                    Component.translatable(TOM + line)).withStyle(ChatFormatting.GRAY));
        }
        return true;
    }

    public static boolean hasWand(ServerPlayer player) {
        return player.getInventory().hasAnyMatching(stack -> stack.getItem() instanceof WandItem);
    }

    private static String tomHint(ServerPlayer player) {
        if (!hasWand(player)) {
            return "no_wand";
        }
        Set<String> known = WizardData.get(player).getSpellKnowledge().getKnownSpells();
        return PlayerJoinHandler.STARTER_SPELLS.containsAll(known) ? "no_spells" : "spells";
    }

    public static void onPlayerLogout(UUID player) {
        TOM_LAST_SPOKE.remove(player);
        resetInteractionCount(player);
    }

    /**
     * Get dialogue for Mr. Ollivander based on context
     */
    public static List<Component> getOllivanderDialogue(ServerPlayer player, Villager villager) {
        List<Component> dialogue = new ArrayList<>();

        UUID playerUUID = player.getUUID();
        int interactionCount = INTERACTION_COUNT.getOrDefault(playerUUID, 0);

        // First-time greeting
        if (interactionCount == 0) {
            dialogue.add(Component.literal("§5Mr. Ollivander: §7\"Ah, welcome, welcome...\""));
            dialogue.add(Component.literal("§5Mr. Ollivander: §7\"I am Garrick Ollivander, maker of fine wands since 382 B.C.\""));
            dialogue.add(Component.literal("§5Mr. Ollivander: §7\"Every Ollivander wand has a core of a powerful magical substance.\""));
            dialogue.add(Component.literal("§5Mr. Ollivander: §7\"We use unicorn hairs, phoenix feathers, and dragon heartstrings.\""));
            dialogue.add(Component.literal("§5Mr. Ollivander: §7\"Now, which wand will choose you today...?\""));
        }
        // Random dialogues for subsequent visits
        else {
            String[] greetings = {
                "§5Mr. Ollivander: §7\"Ah, back again? The wand chooses the wizard, remember...\"",
                "§5Mr. Ollivander: §7\"Curious, very curious... What brings you to my shop today?\"",
                "§5Mr. Ollivander: §7\"Another wand, perhaps? Or maybe a spell book?\"",
                "§5Mr. Ollivander: §7\"I remember every wand I've ever sold... What can I do for you?\"",
                "§5Mr. Ollivander: §7\"The wandmaker understands wandlore. What do you seek?\"",
                "§5Mr. Ollivander: §7\"Ah yes, I was expecting you... Well, not you specifically, but someone.\"",
                "§5Mr. Ollivander: §7\"Each wand is unique, just as every wizard is unique...\""
            };

            Random random = new Random();
            dialogue.add(Component.literal(greetings[random.nextInt(greetings.length)]));
        }

        // Increment interaction count
        INTERACTION_COUNT.put(playerUUID, interactionCount + 1);

        return dialogue;
    }

    /**
     * Get dialogue when player has no emeralds
     */
    public static List<Component> getNoEmeraldsDialogue() {
        List<Component> dialogue = new ArrayList<>();
        dialogue.add(Component.literal("§5Mr. Ollivander: §7\"I'm afraid wands don't come cheap, my dear.\""));
        dialogue.add(Component.literal("§5Mr. Ollivander: §7\"Return when you have emeralds to trade.\""));
        return dialogue;
    }

    /**
     * Get dialogue after successful purchase
     */
    public static List<Component> getPurchaseDialogue(String itemName) {
        List<Component> dialogue = new ArrayList<>();

        if (itemName.contains("Wand")) {
            String[] responses = {
                "§5Mr. Ollivander: §7\"Excellent choice! I'm sure it will serve you well.\"",
                "§5Mr. Ollivander: §7\"Curious... I sense great things from this wand.\"",
                "§5Mr. Ollivander: §7\"The wand has chosen you. Use it wisely.\"",
                "§5Mr. Ollivander: §7\"A fine wand indeed. May it bring you success.\"",
                "§5Mr. Ollivander: §7\"Remarkable! This wand and you... a perfect match.\""
            };
            Random random = new Random();
            dialogue.add(Component.literal(responses[random.nextInt(responses.length)]));
        } else if (itemName.contains("Spell Book")) {
            dialogue.add(Component.literal("§5Mr. Ollivander: §7\"Knowledge is power. Study that spell well.\""));
        }

        return dialogue;
    }

    /**
     * Get dialogue when looking at powerful/dangerous items
     */
    public static List<Component> getDangerousItemDialogue(String itemName) {
        List<Component> dialogue = new ArrayList<>();

        if (itemName.contains("Avada Kedavra")) {
            dialogue.add(Component.literal("§5Mr. Ollivander: §c\"The Killing Curse...\""));
            dialogue.add(Component.literal("§5Mr. Ollivander: §c\"I don't normally stock such... dark magic.\""));
            dialogue.add(Component.literal("§5Mr. Ollivander: §c\"But knowledge of it exists. Use it wisely... or not at all.\""));
        } else if (itemName.contains("Elder Wand")) {
            dialogue.add(Component.literal("§5Mr. Ollivander: §7\"The Elder Wand is not for sale.\""));
            dialogue.add(Component.literal("§5Mr. Ollivander: §7\"Such power... it must be earned, not bought.\""));
        }

        return dialogue;
    }

    /**
     * Reset interaction count (for testing or on death)
     */
    public static void resetInteractionCount(UUID playerUUID) {
        INTERACTION_COUNT.remove(playerUUID);
    }

    /**
     * Send dialogue messages to player with delay
     */
    public static void sendDialogue(ServerPlayer player, List<Component> dialogue) {
        for (int i = 0; i < dialogue.size(); i++) {
            final int index = i;
            player.server.execute(() -> {
                try {
                    Thread.sleep(index * 1500L); // 1.5 second delay between messages
                    player.sendSystemMessage(dialogue.get(index));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
    }
}

