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
        // DISABLED: Wand shop generation requires NBT structure file
        // Run /generatewandshopnbt in-game to create the NBT file
        // Then copy it to: src/main/resources/data/harrypottermod/structure/village/plains/wand_shop.nbt
        // After that, uncomment this code and rebuild

        HarryPotterMod.LOGGER.info("Wand shop village generation is disabled - NBT file required");
        HarryPotterMod.LOGGER.info("Use /generatewandshopnbt command to create the structure file");

        /* UNCOMMENT AFTER ADDING NBT FILE:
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
        */
    }

    /* UNCOMMENT AFTER ADDING NBT FILE:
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
        List<Pair<StructurePoolElement, Integer>> oldTemplates = poolAccessor.getTemplates();

        // Create a new mutable list with our addition
        List<Pair<StructurePoolElement, Integer>> newTemplates = new java.util.ArrayList<>(oldTemplates);
        newTemplates.add(Pair.of(piece, weight));

        // Use reflection to modify the final field
        try {
            java.lang.reflect.Field field = StructureTemplatePool.class.getDeclaredField("rawTemplates");
            field.setAccessible(true);

            // Remove final modifier using unsafe field offset
            java.lang.reflect.Field modifiersField = java.lang.reflect.Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(field, field.getModifiers() & ~java.lang.reflect.Modifier.FINAL);

            // Now set the field
            field.set(pool, newTemplates);

            HarryPotterMod.LOGGER.info("Successfully added {} to pool {} with weight {}", nbtPieceRL, poolRL, weight);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            HarryPotterMod.LOGGER.error("Failed to add wand shop to village pool: {}", e.getMessage());
            e.printStackTrace();
        }
    }
    */
}

