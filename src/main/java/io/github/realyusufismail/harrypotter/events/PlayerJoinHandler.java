package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Gives players the Wizard's Handbook when they first join.
 */
@EventBusSubscriber
public class PlayerJoinHandler {

    private static final String HANDBOOK_RECEIVED_TAG = "harrypottermod:received_handbook";

    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        // Check if player has already received the handbook
        if (player.getPersistentData().getBoolean(HANDBOOK_RECEIVED_TAG)) {
            return;
        }

        // Give handbook item
        ItemStack handbook = new ItemStack(HarryPotterItemsInit.WIZARDS_HANDBOOK.get());
        player.addItem(handbook);

        // Mark as received
        player.getPersistentData().putBoolean(HANDBOOK_RECEIVED_TAG, true);

        // Welcome message
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        player.sendSystemMessage(Component.literal("§5§l    Welcome to the Harry Potter Mod!"));
        player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7You've received a §eWizard's Handbook§7!"));
        player.sendSystemMessage(Component.literal("§7Right-click it to learn about magic."));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7Or use §e/handbook§7 to view pages anytime!"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§aGood luck on your magical journey! ✦"));
        player.sendSystemMessage(Component.literal(""));
    }
}

