package io.github.realyusufismail.harrypotter;

import io.github.realyusufismail.harrypotter.core.init.HarryPotterAttachments;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterBlocksInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterCreativeTabsInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterVillagers;
import io.github.realyusufismail.harrypotter.datagen.DataGenerators;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * Main mod class for Harry Potter Mod.
 * Phase 1: Core magic system with wands, spells, and mana.
 */
@Mod(HarryPotterMod.MODID)
public class HarryPotterMod {
    public static final String MODID = "harrypottermod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public HarryPotterMod(IEventBus modBus) {
        LOGGER.info("Initializing Harry Potter Mod - Phase 1: Core Magic System");

        // Register blocks, items, and capabilities
        HarryPotterBlocksInit.BLOCKS.register(modBus);
        HarryPotterItemsInit.ITEMS.register(modBus);
        HarryPotterAttachments.ATTACHMENT_TYPES.register(modBus);
        HarryPotterCreativeTabsInit.CREATIVE_MODE_TABS.register(modBus);

        // Register villager professions
        HarryPotterVillagers.POI_TYPES.register(modBus);
        HarryPotterVillagers.VILLAGER_PROFESSIONS.register(modBus);

        // Register data generation
        modBus.addListener(DataGenerators::gatherData);

        LOGGER.info("Harry Potter Mod initialized successfully!");
    }
}
