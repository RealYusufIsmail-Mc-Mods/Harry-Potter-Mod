package io.github.realyusufismail.harrypotter.advancements;

import com.google.common.collect.Iterables;
import io.github.realyusufismail.harrypotter.alley.Shopkeepers;
import io.github.realyusufismail.harrypotter.blocks.ShopName;
import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeHelper;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterTriggers;
import io.github.realyusufismail.harrypotter.villager.ShopTrades;
import io.github.realyusufismail.harrypotter.worldgen.VillagePubs;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.Arrays;
import java.util.List;

public final class WizardProgress {
    public static final String LEARNED_FROM_BOOK = "learned_from_book";
    public static final String BURNED_UNDEAD = "burned_undead";
    public static final String WON_DUEL = "won_duel";
    public static final String IN_LEAKY_CAULDRON = "in_leaky_cauldron";
    public static final String MET_TOM = "met_tom";
    public static final String OPENED_WALL = "opened_wall";
    public static final String SHOPPING_SPREE = "shopping_spree";
    public static final int SPELLS_TO_KNOW = 5;
    public static final int SHOPS_IN_A_SPREE = 5;
    public static final float STRONG_WAND_POWER = 2.0F;

    private WizardProgress() {
    }

    public static void spellCast(Player player, String spell) {
        if (player instanceof ServerPlayer serverPlayer) {
            HarryPotterTriggers.SPELL_CAST.get().trigger(serverPlayer, spell);
        }
    }

    public static void spellsKnown(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            HarryPotterTriggers.SPELLS_KNOWN.get()
                    .trigger(serverPlayer, SpellKnowledgeHelper.getKnownSpellCount(player));
        }
    }

    public static void moment(Player player, String moment) {
        if (player instanceof ServerPlayer serverPlayer) {
            HarryPotterTriggers.MOMENT.get().trigger(serverPlayer, moment);
        }
    }

    public static void lookAround(ServerPlayer player) {
        if (player.isSpectator()) {
            return;
        }
        spellsKnown(player);
        if (!hasEarned(player, WizardAdvancement.LEAKY_CAULDRON)
                && VillagePubs.isInside(player.serverLevel(), player.blockPosition())) {
            moment(player, IN_LEAKY_CAULDRON);
        }
    }

    private static boolean hasEarned(ServerPlayer player, WizardAdvancement advancement) {
        AdvancementHolder holder = player.server.getAdvancements().get(advancement.id());
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    public static List<ShopName> shops() {
        return Arrays.stream(ShopName.values())
                .filter(shop -> shop == ShopName.OLLIVANDERS || !ShopTrades.of(shop).isEmpty())
                .toList();
    }

    public static String boughtIn(ShopName shop) {
        return "bought_in_" + shop.getSerializedName();
    }

    public static void boughtFrom(ServerPlayer player, Entity seller) {
        ShopName shop = Shopkeepers.shopSelling(seller);
        if (shop == null) {
            return;
        }
        moment(player, boughtIn(shop));
        AdvancementHolder everyShop = player.server.getAdvancements().get(WizardAdvancement.EVERY_SHOP.id());
        if (everyShop != null && Iterables.size(player.getAdvancements().getOrStartProgress(everyShop)
                .getCompletedCriteria()) >= SHOPS_IN_A_SPREE) {
            moment(player, SHOPPING_SPREE);
        }
    }
}
