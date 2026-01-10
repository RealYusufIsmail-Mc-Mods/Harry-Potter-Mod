package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.IManaCapability;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.util.PlayerDataHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Handles player-related events such as joining, ticking, and spawning.
 */
@EventBusSubscriber(modid = HarryPotterMod.MODID)
public class PlayerEventHandler {

    /**
     * Give new players a basic wand and initialize their capabilities.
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

            // Initialize player data
            PlayerDataHelper.initializeNewPlayer(player);
        }
    }

    /**
     * Tick mana regeneration for all players.
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();

        if (!player.level().isClientSide) {
            IManaCapability mana = PlayerDataHelper.getMana(player);
            mana.tick();
        }
    }

    /**
     * Initialize capabilities when player respawns.
     */
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        Player player = event.getEntity();

        // Restore mana to full
        IManaCapability mana = PlayerDataHelper.getMana(player);
        mana.setMana(mana.getMaxMana());
    }
}

