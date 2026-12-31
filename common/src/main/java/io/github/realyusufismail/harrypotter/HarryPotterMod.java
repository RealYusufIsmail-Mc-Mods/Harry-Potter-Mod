package io.github.realyusufismail.harrypotter;

import io.github.realyusufismail.harrypotter.network.ModPackets;
import io.github.realyusufismail.harrypotter.capabilities.WizardDataTypes;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterBlocksInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterCreativeTabsInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterParticles;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterSounds;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterStructurePieces;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterStructures;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterTriggers;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterVillagers;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

public class HarryPotterMod {
    public static final String MODID = "harrypottermod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static void init() {
        LOGGER.info("Initializing Harry Potter Mod - Phase 1: Core Magic System");
        HarryPotterBlocksInit.init();
        HarryPotterItemsInit.init();
        HarryPotterCreativeTabsInit.init();
        HarryPotterEntities.init();
        HarryPotterSounds.init();
        HarryPotterParticles.init();
        HarryPotterVillagers.init();
        HarryPotterStructures.init();
        HarryPotterStructurePieces.init();
        HarryPotterTriggers.init();
        WizardDataTypes.init();
        ModPackets.register();
        LOGGER.info("Harry Potter Mod initialized successfully!");
    }
}
