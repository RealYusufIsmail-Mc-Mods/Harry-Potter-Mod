package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

import java.util.List;

/**
 * Registers trades for the Wandmaker villager profession (Ollivander).
 */
@EventBusSubscriber(modid = HarryPotterMod.MODID)
public class HarryPotterTrades {

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == HarryPotterVillagers.WANDMAKER.get()) {
            Int2ObjectMap<List<VillagerTrades.ItemListing>> trades = event.getTrades();

            // Novice Level (1) - Basic Wand + Basic Spell Book (MORE EXPENSIVE)
            trades.get(1).add(new BasicTrade(
                    new ItemStack(Items.EMERALD, 16),  // Was 5, now 16 - wands are rare!
                    new ItemStack(HarryPotterItemsInit.BASIC_WAND.get()),
                    3, 5, 0.05f  // Only 3 max trades instead of 8
            ));

            trades.get(1).add(new BasicTrade(
                    new ItemStack(Items.EMERALD, 8),  // Was 3, now 8
                    new ItemStack(HarryPotterItemsInit.SPELL_BOOK_ACCIO.get()),
                    5, 2, 0.05f
            ));

            // Apprentice Level (2) - Phoenix Feather Wand (MUCH MORE EXPENSIVE)
            trades.get(2).add(new BasicTrade(
                    new ItemStack(Items.EMERALD, 32),  // Was 12, now 32 - phoenix feather is rare!
                    new ItemStack(HarryPotterItemsInit.PHOENIX_WAND.get()),
                    2, 10, 0.05f  // Only 2 max trades
            ));

            // Journeyman Level (3) - Unicorn Hair & Dragon Heartstring options (EXPENSIVE)
            trades.get(3).add(new BasicTrade(
                    new ItemStack(Items.EMERALD, 28),  // Was 10, now 28
                    new ItemStack(HarryPotterItemsInit.UNICORN_WAND.get()),
                    2, 15, 0.05f
            ));

            trades.get(3).add(new BasicTrade(
                    new ItemStack(Items.EMERALD, 40),  // Was 15, now 40 - dragon heartstring is VERY rare!
                    new ItemStack(HarryPotterItemsInit.DRAGON_WAND.get()),
                    2, 20, 0.05f
            ));

            trades.get(3).add(new BasicTrade(
                    new ItemStack(Items.EMERALD, 12),  // Was 5, now 12
                    new ItemStack(HarryPotterItemsInit.SPELL_BOOK_STUPEFY.get()),
                    4, 10, 0.05f
            ));

            // Expert Level (4) - Master Wand (VERY EXPENSIVE)
            trades.get(4).add(new BasicTrade(
                    new ItemStack(Items.EMERALD, 50),  // Was 25, now 50 - master wand is legendary!
                    new ItemStack(HarryPotterItemsInit.MASTER_WAND.get()),
                    1, 30, 0.05f  // Only 1 per restock
            ));

            // Master Level (5) - Rare trades (Elder Wand NOT sold - quest only)
            trades.get(5).add(new BasicTrade(
                    new ItemStack(Items.EMERALD, 64),  // Was 20, now 64 - max stack!
                    new ItemStack(Items.ENCHANTED_BOOK), // Placeholder for rare spell books
                    1, 50, 0.05f
            ));

            HarryPotterMod.LOGGER.info("Registered Wandmaker (Ollivander) trades - {} levels", trades.size());
        }
    }

    /**
     * Simple trade implementation for single-item purchases
     */
    public static class BasicTrade implements VillagerTrades.ItemListing {
        private final ItemStack price;
        private final ItemStack forSale;
        private final int maxTrades;
        private final int xp;
        private final float priceMultiplier;

        public BasicTrade(ItemStack price, ItemStack forSale, int maxTrades, int xp, float priceMultiplier) {
            this.price = price;
            this.forSale = forSale;
            this.maxTrades = maxTrades;
            this.xp = xp;
            this.priceMultiplier = priceMultiplier;
        }

        @Override
        public MerchantOffer getOffer(net.minecraft.world.entity.Entity trader, net.minecraft.util.RandomSource random) {
            return new MerchantOffer(
                    new ItemCost(price.getItem(), price.getCount()),
                    forSale.copy(),
                    maxTrades,
                    xp,
                    priceMultiplier
            );
        }
    }
}

