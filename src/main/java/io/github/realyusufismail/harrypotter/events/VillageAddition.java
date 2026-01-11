package io.github.realyusufismail.harrypotter.events;

import com.mojang.datafixers.util.Pair;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.mixin.StructureTemplatePoolAccessor;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

import java.util.List;

/**
 * Adds wand shops to village generation pools.
 */
@EventBusSubscriber(modid = HarryPotterMod.MODID)
public class VillageAddition {

    @SubscribeEvent
    public static void addNewVillageBuilding(ServerAboutToStartEvent event) {
        Registry<StructureTemplatePool> templatePoolRegistry =
                event.getServer().registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
        Registry<StructureProcessorList> processorListRegistry =
                event.getServer().registryAccess().registryOrThrow(Registries.PROCESSOR_LIST);

        // Add to plains village houses
        addBuildingToPool(
                templatePoolRegistry,
                processorListRegistry,
                ResourceLocation.withDefaultNamespace("village/plains/houses"),
                "harrypottermod:village/plains/wand_shop",
                2 // Weight: 2 means roughly 1 in 50 village houses will be a wand shop
        );

        HarryPotterMod.LOGGER.info("Added wand shop to village generation pools");
    }

    private static void addBuildingToPool(
            Registry<StructureTemplatePool> templatePoolRegistry,
            Registry<StructureProcessorList> processorListRegistry,
            ResourceLocation poolRL,
            String nbtPieceRL,
            int weight) {

        // Get the empty processor list
        Holder<StructureProcessorList> emptyProcessorList = processorListRegistry.getHolderOrThrow(
                ResourceKey.create(Registries.PROCESSOR_LIST, ResourceLocation.withDefaultNamespace("empty"))
        );

        // Get the pool to add to
        StructureTemplatePool pool = templatePoolRegistry.get(poolRL);
        if (pool == null) {
            HarryPotterMod.LOGGER.warn("Could not find village pool: {}", poolRL);
            return;
        }

        // Create the structure pool element
        SinglePoolElement piece = SinglePoolElement.single(nbtPieceRL, emptyProcessorList)
                .apply(StructureTemplatePool.Projection.RIGID);

        // Get current templates using mixin accessor
        StructureTemplatePoolAccessor poolAccessor = (StructureTemplatePoolAccessor) pool;
        List<Pair<StructurePoolElement, Integer>> templates = poolAccessor.getTemplates();

        // Check if already added
        boolean alreadyAdded = templates.stream()
                .anyMatch(pair -> pair.getFirst().toString().contains("wand_shop"));

        if (alreadyAdded) {
            HarryPotterMod.LOGGER.info("Wand shop already in village pool");
            return;
        }

        // Add directly to the list (if it's mutable)
        try {
            templates.add(Pair.of(piece, weight));
            HarryPotterMod.LOGGER.info("Successfully added {} to pool {} with weight {}", nbtPieceRL, poolRL, weight);
        } catch (UnsupportedOperationException e) {
            // List is immutable, need to use reflection
            HarryPotterMod.LOGGER.warn("Pool list is immutable, using reflection fallback");

            try {
                java.lang.reflect.Field field = StructureTemplatePool.class.getDeclaredField("rawTemplates");
                field.setAccessible(true);

                // Create new mutable list
                List<Pair<StructurePoolElement, Integer>> newTemplates = new java.util.ArrayList<>(templates);
                newTemplates.add(Pair.of(piece, weight));

                // Set via reflection
                field.set(pool, newTemplates);

                HarryPotterMod.LOGGER.info("Successfully added {} via reflection to pool {} with weight {}", nbtPieceRL, poolRL, weight);
            } catch (Exception ex) {
                HarryPotterMod.LOGGER.error("Failed to add wand shop to village pool: {}", ex.getMessage(), ex);
            }
        }
    }
}

