package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.ManaHelper;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Handles player-related events such as joining, spawning, and disconnecting.
 */
@EventBusSubscriber(modid = HarryPotterMod.MODID)
public class PlayerEventHandler {

    /**
     * Give new players a basic wand.
     */
    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();

        // Check if player already has a wand
        boolean hasWand = false;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == HarryPotterItemsInit.BASIC_WAND.get()) {
                hasWand = true;
                break;
            }
        }

        // Give starter items to new players
        if (!hasWand) {
            player.getInventory().add(new ItemStack(HarryPotterItemsInit.BASIC_WAND.get()));
            player.sendSystemMessage(Component.literal("§6You have received a Basic Wand!"));
            player.sendSystemMessage(Component.literal("§7Right-click to cast Lumos (your starter spell)"));

            // Mana is automatically initialized by the attachment system
        }
    }

    /**
     * Restore mana when player respawns.
     */
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        Player player = event.getEntity();

        // Restore mana to full on respawn
        int maxMana = ManaHelper.getMaxMana(player);
        ManaHelper.setMana(player, maxMana);

        player.sendSystemMessage(Component.literal("§bYour mana has been restored!"));
    }

    /**
     * Clean up lights when player disconnects to prevent memory leaks and lag.
     */
    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();

        // Remove all Lumos lights for this player
        if (!player.level().isClientSide()) {
            LumosSpell.removeAllPlayerLights(player.getUUID(), player.level());
        }
    }
}

