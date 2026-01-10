package io.github.realyusufismail.harrypotter.compat;

import dev.lambdaurora.lambdynlights.api.DynamicLightsContext;
import dev.lambdaurora.lambdynlights.api.DynamicLightsInitializer;
import dev.lambdaurora.lambdynlights.api.item.ItemLightSourceManager;

/**
 * Integration with LambDynamicLights for wand glowing.
 *
 * Uses DynamicLightBehavior system to create conditional lighting:
 * - Wands emit light at level 15 ONLY when Lumos is active
 * - Light follows the player holding the wand
 * - Light turns off when Lumos is deactivated
 */
public class HarryPotterDynamicLightsInit implements DynamicLightsInitializer {

    @Override
    public void onInitializeDynamicLights(DynamicLightsContext context) {
        // Initialize the dynamic light behavior handler
        WandLightingHandler.initialize(context);
    }

    @Override
    @Deprecated
    @SuppressWarnings("removal")
    public void onInitializeDynamicLights(ItemLightSourceManager itemLightSourceManager) {
        // Deprecated method - using new API above
    }
}

