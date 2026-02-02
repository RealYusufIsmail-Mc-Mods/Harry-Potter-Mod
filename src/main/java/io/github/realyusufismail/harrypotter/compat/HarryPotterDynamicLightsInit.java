package io.github.realyusufismail.harrypotter.compat;

import dev.lambdaurora.lambdynlights.api.DynamicLightsContext;
import dev.lambdaurora.lambdynlights.api.DynamicLightsInitializer;
import dev.lambdaurora.lambdynlights.api.item.ItemLightSourceManager;
import io.github.realyusufismail.harrypotter.HarryPotterMod;

/**
 * Entry point for LambDynamicLights integration.
 * <p>
 * Registers wand items as dynamic light sources using the Item Light Source API,
 * which is designed for items held by moving entities.
 * </p>
 *
 * @author RealYusufIsmail
 * @see WandItemLightSource
 * @since 0.0.5
 */
public class HarryPotterDynamicLightsInit implements DynamicLightsInitializer {

    @Override
    public void onInitializeDynamicLights(DynamicLightsContext context) {
        HarryPotterMod.LOGGER.info("Initializing LambDynamicLights integration");
        WandItemLightSource.register(context.itemLightSourceManager());
    }

    @Override
    @Deprecated
    @SuppressWarnings("removal")
    public void onInitializeDynamicLights(ItemLightSourceManager itemLightSourceManager) {
        // Deprecated method - using new DynamicLightsContext API
    }
}

