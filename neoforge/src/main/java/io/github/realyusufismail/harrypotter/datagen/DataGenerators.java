package io.github.realyusufismail.harrypotter.datagen;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class DataGenerators {

    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        generator.addProvider(event.includeClient(), new HarryPotterLanguageProvider(output));
        generator.addProvider(event.includeClient(), new HarryPotterItemModelProvider(output, existingFileHelper));
        generator.addProvider(event.includeServer(), new HarryPotterRecipeProvider(output, lookupProvider));

        generator.addProvider(event.includeServer(), new AdvancementProvider(output, lookupProvider,
                existingFileHelper, List.of(new HarryPotterAdvancementProvider())));
        generator.addProvider(event.includeServer(), new WikiDataProvider(output));

        HarryPotterMod.LOGGER.info("Data generation setup complete!");
    }
}

