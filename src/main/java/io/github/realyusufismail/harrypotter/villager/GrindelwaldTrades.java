package io.github.realyusufismail.harrypotter.villager;

import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterVillagers;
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
import java.util.Optional;

/**
 * Grindelwald the Wandmaker - Sells wands and spell books
 * Evil spells are very expensive!
 */
@EventBusSubscriber
public class GrindelwaldTrades {

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == HarryPotterVillagers.WANDMAKER.get()) {
            Int2ObjectMap<List<VillagerTrades.ItemListing>> trades = event.getTrades();

            // Novice Level (1) - Basic wands and starter spells
            trades.get(1).add(
                    // Basic Wand - 10 emeralds
                    new SimpleItemListing(new ItemCost(Items.EMERALD, 10),
                            new ItemStack(HarryPotterItemsInit.BASIC_WAND.get()), 3, 5, 0.05f)
            );

            // Apprentice Level (2) - Better wands and utility spells
            trades.get(2).add(
                    // Apprentice Wand - 20 emeralds
                    new SimpleItemListing(new ItemCost(Items.EMERALD, 20),
                            new ItemStack(HarryPotterItemsInit.APPRENTICE_WAND.get()), 3, 10, 0.05f)
            );
            trades.get(2).add(
                    // Spell Book: Accio - 15 emeralds
                    new SimpleItemListing(new ItemCost(Items.EMERALD, 15),
                            new ItemStack(HarryPotterItemsInit.SPELL_BOOK_ACCIO.get()), 2, 10, 0.05f)
            );

            // Journeyman Level (3) - Advanced wands and combat spells
            trades.get(3).add(
                    // Master Wand - 30 emeralds
                    new SimpleItemListing(new ItemCost(Items.EMERALD, 30),
                            new ItemStack(HarryPotterItemsInit.MASTER_WAND.get()), 2, 15, 0.05f)
            );
            trades.get(3).add(
                    // Spell Book: Stupefy - 25 emeralds
                    new SimpleItemListing(new ItemCost(Items.EMERALD, 25),
                            new ItemStack(HarryPotterItemsInit.SPELL_BOOK_STUPEFY.get()), 2, 15, 0.05f)
            );

            // Expert Level (4) - Rare wands
            trades.get(4).add(
                    // Phoenix Wand - 40 emeralds
                    new SimpleItemListing(new ItemCost(Items.EMERALD, 40),
                            new ItemStack(HarryPotterItemsInit.PHOENIX_WAND.get()), 1, 20, 0.05f)
            );
            trades.get(4).add(
                    // Dragon Wand - 40 emeralds
                    new SimpleItemListing(new ItemCost(Items.EMERALD, 40),
                            new ItemStack(HarryPotterItemsInit.DRAGON_WAND.get()), 1, 20, 0.05f)
            );
            trades.get(4).add(
                    // Unicorn Wand - 40 emeralds
                    new SimpleItemListing(new ItemCost(Items.EMERALD, 40),
                            new ItemStack(HarryPotterItemsInit.UNICORN_WAND.get()), 1, 20, 0.05f)
            );

            // Master Level (5) - Legendary items and EVIL SPELLS (VERY EXPENSIVE!)
            trades.get(5).add(
                    // Elder Wand - 64 emeralds + 32 diamonds (legendary!)
                    new DualCostItemListing(
                            new ItemCost(Items.EMERALD, 64),
                            new ItemCost(Items.DIAMOND, 32),
                            new ItemStack(HarryPotterItemsInit.ELDER_WAND.get()), 1, 30, 0.05f)
            );
            trades.get(5).add(
                    // Spell Book: Avada Kedavra - 64 emeralds + 64 netherite ingots (EXTREMELY EXPENSIVE!)
                    new DualCostItemListing(
                            new ItemCost(Items.EMERALD, 64),
                            new ItemCost(Items.NETHERITE_INGOT, 64),
                            new ItemStack(HarryPotterItemsInit.SPELL_BOOK_AVADA_KEDAVRA.get()), 1, 50, 0.2f)
            );
        }
    }

    /**
     * Simple trade: Emeralds -> Item
     */
    static class SimpleItemListing implements VillagerTrades.ItemListing {
        private final ItemCost cost;
        private final ItemStack result;
        private final int maxUses;
        private final int xp;
        private final float priceMultiplier;

        public SimpleItemListing(ItemCost cost, ItemStack result, int maxUses, int xp, float priceMultiplier) {
            this.cost = cost;
            this.result = result;
            this.maxUses = maxUses;
            this.xp = xp;
            this.priceMultiplier = priceMultiplier;
        }

        @Override
        public MerchantOffer getOffer(net.minecraft.world.entity.Entity trader, net.minecraft.util.RandomSource random) {
            return new MerchantOffer(cost, Optional.empty(), result.copy(), maxUses, xp, priceMultiplier);
        }
    }

    /**
     * Complex trade: Emeralds + Second Item -> Result
     * For very expensive items like Elder Wand and evil spells
     */
    static class DualCostItemListing implements VillagerTrades.ItemListing {
        private final ItemCost cost1;
        private final ItemCost cost2;
        private final ItemStack result;
        private final int maxUses;
        private final int xp;
        private final float priceMultiplier;

        public DualCostItemListing(ItemCost cost1, ItemCost cost2, ItemStack result, int maxUses, int xp, float priceMultiplier) {
            this.cost1 = cost1;
            this.cost2 = cost2;
            this.result = result;
            this.maxUses = maxUses;
            this.xp = xp;
            this.priceMultiplier = priceMultiplier;
        }

        @Override
        public MerchantOffer getOffer(net.minecraft.world.entity.Entity trader, net.minecraft.util.RandomSource random) {
            return new MerchantOffer(cost1, Optional.of(cost2), result.copy(), maxUses, xp, priceMultiplier);
        }
    }
}

