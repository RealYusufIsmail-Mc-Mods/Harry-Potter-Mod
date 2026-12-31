package io.github.realyusufismail.harrypotter.villager;

import net.minecraft.core.registries.BuiltInRegistries;
import io.github.realyusufismail.harrypotter.blocks.ShopName;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class ShopTrades {
    private static final int PLENTY = 16;
    private static final int SOME = 8;
    private static final int FEW = 3;

    private ShopTrades() {
    }

    public static List<Goods> of(ShopName shop) {
        return switch (shop) {
            case POTAGES_CAULDRONS -> List.of(
                    sell(Items.CAULDRON, 1, 6, SOME),
                    sell(Items.BUCKET, 1, 3, SOME),
                    sell(Items.BREWING_STAND, 1, 8, FEW),
                    sell(Items.FLOWER_POT, 2, 1, SOME));
            case EEYLOPS_OWLS -> List.of(
                    sell(Items.FEATHER, 4, 1, PLENTY),
                    sell(Items.WHEAT_SEEDS, 8, 1, PLENTY),
                    sell(Items.EGG, 6, 1, SOME),
                    sell(Items.LANTERN, 1, 2, SOME),
                    sell(Items.IRON_BARS, 6, 2, SOME));
            case FLOURISH_AND_BLOTTS -> List.of(
                    sell(Items.BOOK, 2, 3, PLENTY),
                    sell(Items.WRITABLE_BOOK, 1, 4, SOME),
                    sell(Items.BOOKSHELF, 1, 6, SOME),
                    sell(Items.LECTERN, 1, 4, FEW),
                    sell(HarryPotterItemsInit.WIZARDS_HANDBOOK.get(), 1, 2, FEW),
                    sell(Items.CANDLE, 3, 2, SOME));
            case MADAM_MALKINS -> List.of(
                    dyed(Items.LEATHER_CHESTPLATE, DyeColor.BLACK, 1, 5),
                    dyed(Items.LEATHER_LEGGINGS, DyeColor.BLACK, 1, 4),
                    dyed(Items.LEATHER_BOOTS, DyeColor.BLACK, 1, 3),
                    dyed(Items.LEATHER_HELMET, DyeColor.BLACK, 1, 3),
                    sell(Items.WHITE_WOOL, 4, 2, PLENTY));
            case QUALITY_QUIDDITCH -> List.of(
                    dyed(Items.LEATHER_HELMET, DyeColor.RED, 1, 3),
                    dyed(Items.LEATHER_BOOTS, DyeColor.RED, 1, 3),
                    sell(Items.LEATHER, 2, 2, SOME),
                    sell(Items.STICK, 8, 1, PLENTY),
                    sell(Items.SLIME_BALL, 2, 3, SOME),
                    sell(Items.GOLD_NUGGET, 4, 2, SOME));
            case SLUG_AND_JIGGERS -> List.of(
                    sell(Items.NETHER_WART, 4, 3, SOME),
                    sell(Items.SPIDER_EYE, 2, 2, SOME),
                    sell(Items.MAGMA_CREAM, 2, 4, SOME),
                    sell(Items.BLAZE_POWDER, 1, 3, SOME),
                    sell(Items.GLOWSTONE_DUST, 4, 3, SOME));
            case SCRIBBULUS -> List.of(
                    sell(Items.FEATHER, 4, 1, PLENTY),
                    sell(Items.INK_SAC, 2, 2, PLENTY),
                    sell(Items.PAPER, 6, 2, PLENTY),
                    sell(Items.WRITABLE_BOOK, 1, 4, SOME),
                    sell(Items.GLOW_INK_SAC, 1, 3, SOME));
            case OWL_POST -> List.of(
                    sell(Items.PAPER, 6, 2, PLENTY),
                    sell(Items.ITEM_FRAME, 2, 2, SOME),
                    sell(Items.MAP, 1, 3, SOME),
                    sell(Items.NAME_TAG, 1, 16, FEW));
            case APOTHECARY -> List.of(
                    sell(Items.SUGAR, 8, 1, PLENTY),
                    sell(Items.HONEY_BOTTLE, 2, 3, SOME),
                    sell(Items.GLISTERING_MELON_SLICE, 2, 4, SOME),
                    sell(Items.GOLDEN_CARROT, 2, 4, SOME),
                    sell(Items.GHAST_TEAR, 1, 8, FEW));
            case GAMBOL_AND_JAPES -> List.of(
                    rocket(DyeColor.RED),
                    rocket(DyeColor.LIME),
                    rocket(DyeColor.PURPLE),
                    sell(Items.SNOWBALL, 8, 1, PLENTY),
                    sell(Items.FIRE_CHARGE, 2, 2, SOME),
                    sell(Items.SLIME_BALL, 2, 3, SOME));
            case TWILFITTS -> List.of(
                    dyed(Items.LEATHER_CHESTPLATE, DyeColor.GREEN, 1, 7),
                    dyed(Items.LEATHER_LEGGINGS, DyeColor.GREEN, 1, 6),
                    dyed(Items.LEATHER_CHESTPLATE, DyeColor.BLUE, 1, 7),
                    dyed(Items.LEATHER_BOOTS, DyeColor.PURPLE, 1, 4));
            case FORTESCUES_ICES -> List.of(
                    sell(Items.CAKE, 1, 3, FEW),
                    sell(Items.COOKIE, 6, 2, PLENTY),
                    sell(Items.PUMPKIN_PIE, 2, 2, SOME),
                    sell(Items.MILK_BUCKET, 1, 5, FEW));
            case WISEACRES -> List.of(
                    sell(Items.COMPASS, 1, 5, SOME),
                    sell(Items.CLOCK, 1, 6, SOME),
                    sell(Items.SPYGLASS, 1, 6, FEW),
                    sell(Items.AMETHYST_SHARD, 2, 3, SOME));
            case MAGICAL_MENAGERIE -> List.of(
                    sell(Items.LEAD, 1, 4, SOME),
                    sell(Items.BONE, 1, 3, SOME),
                    sell(Items.CARROT, 3, 1, PLENTY),
                    sell(Items.COD_BUCKET, 1, 6, FEW),
                    sell(Items.TROPICAL_FISH_BUCKET, 1, 8, FEW),
                    sell(Items.AXOLOTL_BUCKET, 1, 16, FEW));
            case OBSCURUS_BOOKS -> List.of(
                    sell(Items.BOOK, 3, 4, PLENTY),
                    sell(Items.WRITABLE_BOOK, 1, 4, SOME),
                    sell(Items.CHISELED_BOOKSHELF, 1, 5, FEW),
                    sell(Items.PAPER, 6, 2, PLENTY),
                    sell(Items.CANDLE, 3, 2, SOME));
            case OLLIVANDERS, GRINGOTTS_TOP, GRINGOTTS_MIDDLE, GRINGOTTS_BOTTOM -> List.of();
        };
    }

    private static Goods sell(Item item, int count, int price, int maxUses) {
        return new Goods(item, count, price, maxUses, null);
    }

    private static Goods dyed(Item item, DyeColor colour, int count, int price) {
        return new Goods(item, count, price, FEW, colour);
    }

    private static Goods rocket(DyeColor colour) {
        return new Goods(Items.FIREWORK_ROCKET, 3, 2, SOME, colour);
    }

    public record Goods(Item item, int count, int price, int maxUses, @Nullable DyeColor colour) {
        public String key() {
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            return colour == null ? id : id + "#" + colour.getName();
        }

        public ItemStack stack() {
            ItemStack stack = new ItemStack(item, count);
            if (colour != null) {
                if (item == Items.FIREWORK_ROCKET) {
                    stack.set(DataComponents.FIREWORKS, new Fireworks(1, List.of(new FireworkExplosion(
                            FireworkExplosion.Shape.SMALL_BALL, IntList.of(colour.getFireworkColor()), IntList.of(),
                            false, false))));
                } else {
                    stack.set(DataComponents.DYED_COLOR, new DyedItemColor(colour.getTextureDiffuseColor(), true));
                }
            }
            return stack;
        }

        public MerchantOffer offer() {
            return new MerchantOffer(new ItemCost(Items.EMERALD, price), stack(), maxUses, 1, 0.0F);
        }
    }
}
