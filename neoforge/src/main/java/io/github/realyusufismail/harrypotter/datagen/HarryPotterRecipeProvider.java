package io.github.realyusufismail.harrypotter.datagen;

import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;

import java.util.concurrent.CompletableFuture;

public class HarryPotterRecipeProvider extends RecipeProvider implements IConditionBuilder {
    public HarryPotterRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, HarryPotterItemsInit.BASIC_WAND.get())
                .pattern(" E ")
                .pattern(" S ")
                .pattern(" S ")
                .define('E', Items.ENDER_PEARL)
                .define('S', Items.STICK)
                .unlockedBy("has_ender_pearl", has(Items.ENDER_PEARL))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, HarryPotterItemsInit.SPELL_BOOK_ACCIO.get())
                .requires(Items.BOOK)
                .requires(Items.LAPIS_LAZULI, 4)
                .requires(Items.FEATHER)
                .unlockedBy("has_book", has(Items.BOOK))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, HarryPotterItemsInit.SPELL_BOOK_STUPEFY.get())
                .requires(Items.BOOK)
                .requires(Items.REDSTONE, 4)
                .requires(Items.BLAZE_POWDER)
                .unlockedBy("has_book", has(Items.BOOK))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, HarryPotterItemsInit.SPELL_BOOK_LUMOS_MAXIMA.get())
                .requires(Items.BOOK)
                .requires(Items.GLOWSTONE_DUST, 4)
                .unlockedBy("has_book", has(Items.BOOK))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, HarryPotterItemsInit.SPELL_BOOK_LUMOS_SOLEM.get())
                .requires(Items.BOOK)
                .requires(Items.GLOWSTONE_DUST, 4)
                .requires(Items.SUNFLOWER)
                .unlockedBy("has_book", has(Items.BOOK))
                .save(recipeOutput);
    }
}

