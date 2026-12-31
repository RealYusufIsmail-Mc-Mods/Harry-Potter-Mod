package io.github.realyusufismail.harrypotter.handbook;

import io.github.realyusufismail.harrypotter.advancements.WizardProgress;
import io.github.realyusufismail.harrypotter.blocks.ShopName;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.handbook.HandbookEntry.Block;
import io.github.realyusufismail.harrypotter.villager.ShopTrades;
import io.github.realyusufismail.harrypotter.worldgen.structures.DiagonAlleyStructure;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

import static io.github.realyusufismail.harrypotter.handbook.HandbookText.fact;
import static io.github.realyusufismail.harrypotter.handbook.HandbookText.of;
import static io.github.realyusufismail.harrypotter.handbook.HandbookText.text;

final class HandbookPlaces {
    private static final String PUB = "place/pub";
    private static final String WALL = "place/wall";
    private static final String DIAGON = "place/diagon";

    private HandbookPlaces() {
    }

    static void add(List<HandbookEntry> entries, HandbookStock stock) {
        entries.add(place(PUB, "pub", new ItemStack(Items.CAULDRON), List.of(
                text("pub.where"),
                fact("look", of("pub.look")),
                text("pub.street"),
                text("pub.new"),
                text("pub.tom"),
                text("pub.tom_dies"),
                new Block.Link(of("wall.title"), WALL),
                new Block.Link(of("diagon.title"), DIAGON))));
        entries.add(place(WALL, "wall", new ItemStack(Items.BRICKS), List.of(
                text("wall.hides"),
                fact("open", of("wall.open")),
                fact("brick", of("wall.brick")),
                fact("no_wand", of("wall.no_wand")),
                new Block.Link(of("pub.title"), PUB),
                new Block.Link(of("diagon.title"), DIAGON))));
        List<Block> diagon = new ArrayList<>(List.of(
                text("diagon.where"),
                fact("way_in", of("diagon.way_in"), WALL),
                fact("way_back", of("diagon.way_back")),
                fact("command", Component.literal("/diagonalley")),
                text("diagon.keepers"),
                text("diagon.protected")));
        WizardProgress.shops().forEach(shop -> diagon.add(new Block.Link(name(shop), id(shop))));
        entries.add(place(DIAGON, "diagon", new ItemStack(Items.EMERALD), diagon));
        WizardProgress.shops().forEach(shop -> entries.add(shop(shop, stock)));
    }

    private static HandbookEntry shop(ShopName shop, HandbookStock stock) {
        List<Block> blocks = new ArrayList<>();
        if (shop == ShopName.OLLIVANDERS) {
            blocks.add(text("ollivander.sells"));
            blocks.add(text("ollivander.level", DiagonAlleyStructure.OLLIVANDER_LEVEL));
            blocks.add(new Block.Link(of("wandmakers.title"), HandbookStock.WANDMAKERS));
            stock.offers().stream()
                    .filter(offer -> offer.level() >= DiagonAlleyStructure.OLLIVANDER_LEVEL)
                    .map(offer -> goods(offer.offer().getResult(), HandbookStock.price(offer.offer())))
                    .distinct()
                    .forEach(blocks::add);
        } else {
            blocks.add(text("shop.pays"));
            blocks.add(text("shop.restock"));
            ShopTrades.of(shop).forEach(goods -> {
                ItemStack stack = goods.stack();
                Component name = goods.colour() == null ? stack.getHoverName() : of("goods.colour",
                        stack.getHoverName(), Component.translatable("color.minecraft." + goods.colour().getName()));
                blocks.add(new Block.Goods(stack, counted(goods.count(), name),
                        HandbookStock.emeralds(goods.price()), null));
            });
        }
        ItemStack icon = shop == ShopName.OLLIVANDERS
                ? new ItemStack(HarryPotterItemsInit.PHOENIX_WAND.get())
                : ShopTrades.of(shop).getFirst().stack().copyWithCount(1);
        return new HandbookEntry(HandbookTab.PLACES, id(shop), name(shop), icon, null, blocks);
    }

    private static Block goods(ItemStack stack, Component price) {
        return new Block.Goods(stack.copy(), counted(stack.getCount(), stack.getHoverName()), price,
                HandbookStock.target(stack.getItem()));
    }

    private static Component counted(int count, Component name) {
        return count == 1 ? name : of("goods.count", count, name);
    }

    private static String id(ShopName shop) {
        return "shop/" + shop.getSerializedName();
    }

    private static MutableComponent name(ShopName shop) {
        return of("shop." + shop.getSerializedName());
    }

    private static HandbookEntry place(String id, String key, ItemStack icon, List<Block> blocks) {
        return new HandbookEntry(HandbookTab.PLACES, id, of(key + ".title"), icon, null, blocks);
    }
}
