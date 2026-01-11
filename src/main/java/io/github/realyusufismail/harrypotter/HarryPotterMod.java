package io.github.realyusufismail.harrypotter;

import io.github.realyusufismail.harrypotter.core.init.HarryPotterAttachments;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterBlocksInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterCreativeTabsInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterSounds;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterStructurePieces;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterStructures;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterVillagers;
import io.github.realyusufismail.harrypotter.datagen.DataGenerators;
import io.github.realyusufismail.harrypotter.network.PacketHandler;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * Main mod class for Harry Potter Mod.
 * Phase 1: Core magic system with wands, spells, and mana.
 * Phase 2: Spell learning and progression system.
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

        // Register entities
        HarryPotterEntities.ENTITY_TYPES.register(modBus);

        // Register sounds
        HarryPotterSounds.SOUND_EVENTS.register(modBus);

        // Register villager professions
        HarryPotterVillagers.POI_TYPES.register(modBus);
        HarryPotterVillagers.VILLAGER_PROFESSIONS.register(modBus);

        // Register structures
        HarryPotterStructures.STRUCTURE_TYPES.register(modBus);
        HarryPotterStructurePieces.STRUCTURE_PIECE_TYPES.register(modBus);

        // Register network packets
        modBus.addListener(PacketHandler::register);

        // Register data generation
        modBus.addListener(DataGenerators::gatherData);

        LOGGER.info("Harry Potter Mod initialized successfully!");
    }
}
