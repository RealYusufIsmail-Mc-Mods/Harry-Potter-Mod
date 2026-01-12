package io.github.realyusufismail.harrypotter.compat;

import dev.lambdaurora.lambdynlights.api.DynamicLightsContext;
import dev.lambdaurora.lambdynlights.api.behavior.DynamicLightBehaviorManager;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles wand dynamic lighting based on Lumos status.
 * Optimized to reduce performance impact with multiple safeguards.
 */
@EventBusSubscriber
public class WandLightingHandler {
    private static DynamicLightBehaviorManager lightManager;

    // Use ConcurrentHashMap for thread safety
    private static final Map<UUID, WandLumosDynamicLight> playerLights = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> tickCounters = new ConcurrentHashMap<>();

    // Lazy-initialized cache for wand items (O(1) lookup)
    private static Set<Item> wandItemsCache = null;

    private static final int UPDATE_FREQUENCY = 10; // Only update every 10 ticks (0.5 seconds)
    private static final int MAX_LIGHT_SOURCES = 100; // Safety limit to prevent memory leaks

    public static void initialize(DynamicLightsContext context) {
        lightManager = context.dynamicLightBehaviorManager();
        // Don't initialize wand cache here - it will be lazily initialized when first needed
    }

    /**
     * Lazy initialization of wand items cache.
     * Called only when first needed, ensuring items are already registered.
     */
    private static void initializeWandCache() {
        if (wandItemsCache == null) {
            wandItemsCache = new HashSet<>();
            try {
                wandItemsCache.add(HarryPotterItemsInit.BASIC_WAND.get());
                wandItemsCache.add(HarryPotterItemsInit.PHOENIX_WAND.get());
                wandItemsCache.add(HarryPotterItemsInit.DRAGON_WAND.get());
                wandItemsCache.add(HarryPotterItemsInit.UNICORN_WAND.get());
                wandItemsCache.add(HarryPotterItemsInit.ELDER_WAND.get());
                wandItemsCache.add(HarryPotterItemsInit.APPRENTICE_WAND.get());
                wandItemsCache.add(HarryPotterItemsInit.MASTER_WAND.get());
            } catch (Exception e) {
                HarryPotterMod.LOGGER.error("Failed to initialize wand cache: {}", e.getMessage());
                // Create empty set as fallback
                wandItemsCache = new HashSet<>();
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (lightManager == null) return;

        Player player = event.getEntity();

        // Only process on client side for the local player
        if (!player.level().isClientSide()) return;
        if (player != Minecraft.getInstance().player) return;

        UUID playerId = player.getUUID();

        // CIRCUIT BREAKER: Detect runaway light creation
        if (playerLights.size() > 1) {
            HarryPotterMod.LOGGER.error("CIRCUIT BREAKER: Multiple light sources detected for single player ({}). Clearing all lights to prevent memory leak!", playerLights.size());
            cleanupAllLights();
            return; // Skip this tick to let things stabilize
        }

        // Safety check: Prevent memory leak if too many light sources somehow get created
        if (playerLights.size() > MAX_LIGHT_SOURCES) {
            HarryPotterMod.LOGGER.warn("Too many light sources detected ({}), cleaning up old ones", playerLights.size());
            cleanupStaleLightSources();
        }

        // Always update existing light position every tick to follow the player
        WandLumosDynamicLight existingLight = playerLights.get(playerId);
        if (existingLight != null) {
            existingLight.tick();
        }

        // Throttle light source addition/removal checks
        int tickCount = tickCounters.getOrDefault(playerId, 0);
        tickCount++;
        tickCounters.put(playerId, tickCount);

        if (tickCount % UPDATE_FREQUENCY != 0) {
            return;
        }

        boolean hasWand = isHoldingWand(player);
        boolean hasLumos = LumosSpell.hasActiveLumos(player);
        boolean shouldHaveLight = hasWand && hasLumos;

        if (shouldHaveLight) {
            if (existingLight == null) {
                // Add new light source only if it doesn't exist
                WandLumosDynamicLight light = new WandLumosDynamicLight(player);
                playerLights.put(playerId, light);
                lightManager.add(light);
                HarryPotterMod.LOGGER.debug("Added Lumos light source for player");
            }
        } else if (existingLight != null) {
            // Remove light source when wand is not held or Lumos is off
            lightManager.remove(existingLight);
            playerLights.remove(playerId);
            HarryPotterMod.LOGGER.debug("Removed Lumos light source for player");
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

    /**
     * Remove all light sources and clear caches
     * Called by PlayerCleanupHandler on world unload
     */
    public static void cleanupAllLights() {
        if (lightManager == null) return;

        for (WandLumosDynamicLight light : playerLights.values()) {
            lightManager.remove(light);
        }
        playerLights.clear();
        tickCounters.clear();

        HarryPotterMod.LOGGER.debug("Cleaned up all Lumos light sources");
    }

    /**
     * Remove stale light sources that shouldn't exist
     */
    private static void cleanupStaleLightSources() {
        if (lightManager == null) return;

        Iterator<Map.Entry<UUID, WandLumosDynamicLight>> iterator = playerLights.entrySet().iterator();
        int removed = 0;

        while (iterator.hasNext()) {
            Map.Entry<UUID, WandLumosDynamicLight> entry = iterator.next();
            WandLumosDynamicLight light = entry.getValue();

            // Remove if the light is marked as removed or player is invalid
            if (light.isRemoved()) {
                lightManager.remove(light);
                iterator.remove();
                tickCounters.remove(entry.getKey());
                removed++;
            }
        }

        if (removed > 0) {
            HarryPotterMod.LOGGER.info("Cleaned up {} stale light sources", removed);
        }
    }

    /**
     * Fast wand check using cached Set (O(1) lookup)
     */
    private static boolean isHoldingWand(Player player) {
        // Lazy initialize if not done yet (safety check)
        if (wandItemsCache == null) {
            initializeWandCache();
        }

        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();

        return wandItemsCache.contains(mainHand.getItem()) || wandItemsCache.contains(offHand.getItem());
    }

    /**
     * Get current active light count (for debugging/monitoring)
     */
    public static int getActiveLightCount() {
        return playerLights.size();
    }
}

