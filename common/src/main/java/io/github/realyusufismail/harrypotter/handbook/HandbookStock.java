package io.github.realyusufismail.harrypotter.handbook;

import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterVillagers;
import io.github.realyusufismail.harrypotter.events.PlayerJoinHandler;
import io.github.realyusufismail.harrypotter.events.VillagerTradeHandler;
import io.github.realyusufismail.harrypotter.handbook.HandbookEntry.Block;
import io.github.realyusufismail.harrypotter.items.ManaPotionItem;
import io.github.realyusufismail.harrypotter.items.SpellBookItem;
import io.github.realyusufismail.harrypotter.items.WandItem;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public final class HandbookStock {
    public static final int HIGHEST_LEVEL = 5;
    static final String WANDMAKERS = "wands/wandmakers";
    private static final Set<String> CRAFTABLE = Set.of("basic_wand", "spell_book_accio", "spell_book_stupefy",
            "spell_book_lumos_maxima", "spell_book_lumos_solem");

    private final List<Offer> offers = new ArrayList<>();

    record Offer(int level, MerchantOffer offer) {
    }

    HandbookStock() {
        Int2ObjectMap<List<VillagerTrades.ItemListing>> trades = new Int2ObjectOpenHashMap<>();
        for (int level = 1; level <= HIGHEST_LEVEL; level++) {
            trades.put(level, new ArrayList<>());
        }
        VillagerTradeHandler.addTrades(HarryPotterVillagers.WANDMAKER.get(), trades);
        RandomSource random = RandomSource.create(0);
        for (int level = 1; level <= HIGHEST_LEVEL; level++) {
            for (VillagerTrades.ItemListing listing : trades.get(level)) {
                offers.add(new Offer(level, listing.getOffer(null, random)));
            }
        }
    }

    List<Offer> offers() {
        return offers;
    }

    public static boolean craftable(Item item) {
        return CRAFTABLE.contains(BuiltInRegistries.ITEM.getKey(item).getPath());
    }

    public static List<Integer> sellLevels(Item item) {
        return new HandbookStock().levels(item);
    }

    private List<Integer> levels(Item item) {
        return offers.stream().filter(offer -> offer.offer().getResult().is(item))
                .map(Offer::level).distinct().sorted().toList();
    }

    static Stream<Item> items() {
        return HarryPotterItemsInit.ITEMS.getEntries().stream().map(RegistryObject::get);
    }

    static @Nullable String target(Item item) {
        String path = BuiltInRegistries.ITEM.getKey(item).getPath();
        if (item instanceof SpellBookItem book) {
            return "spell/" + book.getSpellId();
        }
        if (item instanceof WandItem) {
            return "wand/" + path;
        }
        return item instanceof ManaPotionItem ? "potion/" + path : null;
    }

    List<Block> sources(Item item) {
        List<Block> blocks = new ArrayList<>();
        if (item == PlayerJoinHandler.STARTER_WAND.get()) {
            blocks.add(HandbookText.fact("get", HandbookText.of("source.start")));
        }
        if (craftable(item)) {
            blocks.add(HandbookText.fact("craft",
                    HandbookText.of("recipe." + BuiltInRegistries.ITEM.getKey(item).getPath())));
        }
        List<Integer> levels = levels(item);
        if (!levels.isEmpty()) {
            blocks.add(HandbookText.fact("sold", HandbookText.of("source.sold",
                    HandbookText.of("levels." + levels.size(), levels.toArray())), WANDMAKERS));
            blocks.add(HandbookText.fact("price", price(item)));
        }
        if (blocks.isEmpty()) {
            blocks.add(HandbookText.fact("get", HandbookText.of("source.creative")));
        }
        return blocks;
    }

    private Component price(Item item) {
        List<MerchantOffer> sold = offers.stream().map(Offer::offer)
                .filter(offer -> offer.getResult().is(item))
                .toList();
        MerchantOffer dear = sold.stream().filter(offer -> !offer.getCostB().isEmpty()).findFirst().orElse(null);
        if (dear != null) {
            return price(dear);
        }
        int low = sold.stream().mapToInt(offer -> offer.getBaseCostA().getCount()).min().orElse(0);
        int high = sold.stream().mapToInt(offer -> offer.getBaseCostA().getCount()).max().orElse(0);
        return low == high ? emeralds(low) : HandbookText.of("price.range", low, high);
    }

    static Component price(MerchantOffer offer) {
        ItemStack second = offer.getCostB();
        if (second.isEmpty()) {
            return emeralds(offer.getBaseCostA().getCount());
        }
        return HandbookText.of("price.both", offer.getBaseCostA().getCount(), Items.EMERALD.getDescription(),
                second.getCount(), second.getItem().getDescription());
    }

    static Component emeralds(int count) {
        return count == 1 ? HandbookText.of("price.emerald") : HandbookText.of("price.emeralds", count);
    }
}
