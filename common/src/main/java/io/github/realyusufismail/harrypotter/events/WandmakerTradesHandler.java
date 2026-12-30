package io.github.realyusufismail.harrypotter.events;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.entity.npc.VillagerTrades;
import java.util.List;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

/**
 * Handles custom trades for the Wandmaker villager profession.
 */
public class WandmakerTradesHandler {

    public static void addTrades(Int2ObjectMap<List<VillagerTrades.ItemListing>> trades) {
        // Novice Level (Level 1) - Can assess your wand
        trades.get(1).add((trader, random) ->
            new MerchantOffer(
                new ItemCost(Items.EMERALD, 5),
                new ItemStack(HarryPotterItemsInit.SPELL_BOOK_ACCIO.get()),
                12, 2, 0.05f
            )
        );

        // Apprentice Level (Level 2) - Can upgrade to Apprentice Wand
        trades.get(2).add((trader, random) ->
            new MerchantOffer(
                new ItemCost(Items.EMERALD, 32),
                new ItemStack(HarryPotterItemsInit.APPRENTICE_WAND.get()),
                3, 10, 0.1f
            )
        );

        trades.get(2).add((trader, random) ->
            new MerchantOffer(
                new ItemCost(Items.EMERALD, 8),
                new ItemStack(HarryPotterItemsInit.SPELL_BOOK_STUPEFY.get()),
                8, 5, 0.05f
            )
        );

        // Journeyman Level (Level 3) - More spell books
        trades.get(3).add((trader, random) ->
            new MerchantOffer(
                new ItemCost(Items.EMERALD, 16),
                new ItemStack(Items.BOOK), // Placeholder for more spell books
                6, 10, 0.1f
            )
        );

        // Expert Level (Level 4) - Rare materials
        trades.get(4).add((trader, random) ->
            new MerchantOffer(
                new ItemCost(Items.EMERALD, 48),
                new ItemStack(Items.ENCHANTED_BOOK), // Placeholder for special items
                2, 20, 0.15f
            )
        );

        // Master Level (Level 5) - Can craft Master Wand (The wand chooses the wizard!)
        trades.get(5).add((trader, random) ->
            new MerchantOffer(
                new ItemCost(Items.EMERALD, 64),
                new ItemStack(HarryPotterItemsInit.MASTER_WAND.get()),
                1, 30, 0.2f
            )
        );
    }
}

