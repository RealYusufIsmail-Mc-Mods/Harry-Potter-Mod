package io.github.realyusufismail.harrypotter.compat;

import dev.lambdaurora.lambdynlights.api.DynamicLightsContext;
import dev.lambdaurora.lambdynlights.api.behavior.DynamicLightBehaviorManager;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Handles wand dynamic lighting based on Lumos status.
 * Optimized to reduce performance impact.
 */
@EventBusSubscriber
public class WandLightingHandler {
    private static DynamicLightBehaviorManager lightManager;
    private static final Map<UUID, WandLumosDynamicLight> playerLights = new HashMap<>();
    private static final Map<UUID, Integer> tickCounters = new HashMap<>();
    private static final int UPDATE_FREQUENCY = 10; // Only update every 10 ticks (0.5 seconds)

    public static void initialize(DynamicLightsContext context) {
        lightManager = context.dynamicLightBehaviorManager();
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (lightManager == null) return;

        Player player = event.getEntity();

        // Only process on client side for the local player
        if (!player.level().isClientSide()) return;
        if (player != Minecraft.getInstance().player) return;

        UUID playerId = player.getUUID();

        // Throttle updates to reduce performance impact
        int tickCount = tickCounters.getOrDefault(playerId, 0);
        tickCount++;
        tickCounters.put(playerId, tickCount);

        if (tickCount % UPDATE_FREQUENCY != 0) {
            // Still update position of existing light every tick
            WandLumosDynamicLight existingLight = playerLights.get(playerId);
            if (existingLight != null) {
                existingLight.tick();
            }
            return;
        }

        boolean hasWand = isHoldingWand(player);
        boolean hasLumos = LumosSpell.hasActiveLumos(player);
        boolean shouldHaveLight = hasWand && hasLumos;

        WandLumosDynamicLight existingLight = playerLights.get(playerId);

        if (shouldHaveLight) {
            if (existingLight == null) {
                // Add new light source
                WandLumosDynamicLight light = new WandLumosDynamicLight(player);
                playerLights.put(playerId, light);
                lightManager.add(light);
            }
        } else if (existingLight != null) {
            // Remove light source when wand is not held or Lumos is off
            lightManager.remove(existingLight);
            playerLights.remove(playerId);
        }
    }

    /**
     * Clean up lights for disconnecting player
     */
    public static void cleanupPlayer(UUID playerId) {
        if (lightManager == null) return;

        WandLumosDynamicLight light = playerLights.remove(playerId);
        if (light != null) {
            lightManager.remove(light);
        }
        tickCounters.remove(playerId);
    }

    private static boolean isHoldingWand(Player player) {
        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();

        return isWand(mainHand.getItem()) || isWand(offHand.getItem());
    }

    private static boolean isWand(Item item) {
        return item == HarryPotterItemsInit.BASIC_WAND.get() ||
               item == HarryPotterItemsInit.PHOENIX_WAND.get() ||
               item == HarryPotterItemsInit.DRAGON_WAND.get() ||
               item == HarryPotterItemsInit.UNICORN_WAND.get() ||
               item == HarryPotterItemsInit.ELDER_WAND.get() ||
               item == HarryPotterItemsInit.APPRENTICE_WAND.get() ||
               item == HarryPotterItemsInit.MASTER_WAND.get();
    }
}

