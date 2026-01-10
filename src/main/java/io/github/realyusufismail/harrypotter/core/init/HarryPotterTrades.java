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

            // Novice Level (1) - Basic Wand + Basic Spell Book
            trades.get(1).add(new BasicTrade(
                    new ItemStack(Items.EMERALD, 5),
                    new ItemStack(HarryPotterItemsInit.BASIC_WAND.get()),
                    8, 2, 0.05f
            ));

            trades.get(1).add(new BasicTrade(
                    new ItemStack(Items.EMERALD, 3),
                    new ItemStack(HarryPotterItemsInit.SPELL_BOOK_ACCIO.get()),
                    8, 1, 0.05f
            ));

            // Apprentice Level (2) - Phoenix Feather Wand (balanced)
            trades.get(2).add(new BasicTrade(
                    new ItemStack(Items.EMERALD, 12),
                    new ItemStack(HarryPotterItemsInit.PHOENIX_WAND.get()),
                    5, 5, 0.05f
            ));

            // Journeyman Level (3) - Unicorn Hair & Dragon Heartstring options
            trades.get(3).add(new BasicTrade(
                    new ItemStack(Items.EMERALD, 10),
                    new ItemStack(HarryPotterItemsInit.UNICORN_WAND.get()),
                    4, 10, 0.05f
            ));

            trades.get(3).add(new BasicTrade(
                    new ItemStack(Items.EMERALD, 15),
                    new ItemStack(HarryPotterItemsInit.DRAGON_WAND.get()),
                    4, 10, 0.05f
            ));

            trades.get(3).add(new BasicTrade(
                    new ItemStack(Items.EMERALD, 5),
                    new ItemStack(HarryPotterItemsInit.SPELL_BOOK_STUPEFY.get()),
                    6, 10, 0.05f
            ));

            // Expert Level (4) - Master Wand (legacy)
            trades.get(4).add(new BasicTrade(
                    new ItemStack(Items.EMERALD, 25),
                    new ItemStack(HarryPotterItemsInit.MASTER_WAND.get()),
                    2, 15, 0.05f
            ));

            // Master Level (5) - Rare trades (Elder Wand NOT sold - quest only)
            trades.get(5).add(new BasicTrade(
                    new ItemStack(Items.EMERALD, 20),
                    new ItemStack(Items.ENCHANTED_BOOK), // Placeholder for rare spell books
                    1, 30, 0.05f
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

