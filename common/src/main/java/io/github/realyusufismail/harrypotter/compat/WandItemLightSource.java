package io.github.realyusufismail.harrypotter.compat;

import dev.lambdaurora.lambdynlights.api.item.ItemLightSourceManager;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;

/**
 * Registers wand items as dynamic light sources using LambDynamicLights' Item Light Source API.
 *
 * <h2>Why Item Light Sources instead of DynamicLightBehavior?</h2>
 * <p>
 * The previous implementation used {@code DynamicLightBehavior} which caused a severe memory leak.
 * Every time the player moved, the spatial lookup would resize exponentially (1024 → 2048 → 4096...
 * up to 8+ million entries), causing the game to lag and eventually crash.
 * </p>
 * <p>
 * The Item Light Source API is designed for items held by moving entities:
 * <ul>
 *   <li>LambDynamicLights handles position tracking automatically</li>
 *   <li>No manual bounding box updates needed</li>
 *   <li>No spatial lookup issues</li>
 *   <li>Efficient per-tick luminance calculations</li>
 * </ul>
 * </p>
 *
 * <h2>Current Limitation</h2>
 * <p>
 * Wands currently emit light constantly when held (torch-level, 14).
 * Conditional Lumos-based lighting would require a custom {@code ItemLuminance} implementation,
 * but the interface is sealed in the current API version, making it complex to implement.
 * </p>
 *
 * @author RealYusufIsmail
 * @since 0.0.5
 */
public class WandItemLightSource {

    /** Light level emitted by wands (same as torch). */
    private static final int WAND_LIGHT_LEVEL = 14;

    /**
     * Registers all wand items as light sources with LambDynamicLights.
     *
     * @param manager the item light source manager from LambDynamicLights
     */
    public static void register(ItemLightSourceManager manager) {
        manager.onRegisterEvent().register(context -> {
            try {
                context.register(HarryPotterItemsInit.BASIC_WAND.get(), WAND_LIGHT_LEVEL);
                context.register(HarryPotterItemsInit.PHOENIX_WAND.get(), WAND_LIGHT_LEVEL);
                context.register(HarryPotterItemsInit.DRAGON_WAND.get(), WAND_LIGHT_LEVEL);
                context.register(HarryPotterItemsInit.UNICORN_WAND.get(), WAND_LIGHT_LEVEL);
                context.register(HarryPotterItemsInit.ELDER_WAND.get(), WAND_LIGHT_LEVEL);
                context.register(HarryPotterItemsInit.APPRENTICE_WAND.get(), WAND_LIGHT_LEVEL);
                context.register(HarryPotterItemsInit.MASTER_WAND.get(), WAND_LIGHT_LEVEL);

                HarryPotterMod.LOGGER.info("Registered 7 wand light sources with LambDynamicLights");
            } catch (Exception e) {
                HarryPotterMod.LOGGER.error("Failed to register wand light sources: {}", e.getMessage(), e);
            }
        });
    }
}
