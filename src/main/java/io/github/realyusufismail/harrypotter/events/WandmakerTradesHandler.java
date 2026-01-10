package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterVillagers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

/**
 * Handles custom trades for the Wandmaker villager profession.
 */
@EventBusSubscriber(modid = HarryPotterMod.MODID)
public class WandmakerTradesHandler {

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == HarryPotterVillagers.WANDMAKER.get()) {

            // Novice Level (Level 1) - Can assess your wand
            event.getTrades().get(1).add((trader, random) ->
                new MerchantOffer(
                    new ItemCost(Items.EMERALD, 5),
                    new ItemStack(HarryPotterItemsInit.SPELL_BOOK_ACCIO.get()),
                    12, 2, 0.05f
                )
            );

            // Apprentice Level (Level 2) - Can upgrade to Apprentice Wand
            event.getTrades().get(2).add((trader, random) ->
                new MerchantOffer(
                    new ItemCost(Items.EMERALD, 32),
                    new ItemStack(HarryPotterItemsInit.APPRENTICE_WAND.get()),
                    3, 10, 0.1f
                )
            );

            event.getTrades().get(2).add((trader, random) ->
                new MerchantOffer(
                    new ItemCost(Items.EMERALD, 8),
                    new ItemStack(HarryPotterItemsInit.SPELL_BOOK_STUPEFY.get()),
                    8, 5, 0.05f
                )
            );

            // Journeyman Level (Level 3) - More spell books
            event.getTrades().get(3).add((trader, random) ->
                new MerchantOffer(
                    new ItemCost(Items.EMERALD, 16),
                    new ItemStack(Items.BOOK), // Placeholder for more spell books
                    6, 10, 0.1f
                )
            );

            // Expert Level (Level 4) - Rare materials
            event.getTrades().get(4).add((trader, random) ->
                new MerchantOffer(
                    new ItemCost(Items.EMERALD, 48),
                    new ItemStack(Items.ENCHANTED_BOOK), // Placeholder for special items
                    2, 20, 0.15f
                )
            );

            // Master Level (Level 5) - Can craft Master Wand (The wand chooses the wizard!)
            event.getTrades().get(5).add((trader, random) ->
                new MerchantOffer(
                    new ItemCost(Items.EMERALD, 64),
                    new ItemStack(HarryPotterItemsInit.MASTER_WAND.get()),
                    1, 30, 0.2f
                )
            );
        }
    }
}

