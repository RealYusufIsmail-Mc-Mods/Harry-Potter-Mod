package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.capabilities.WizardStatsHelper;
import io.github.realyusufismail.harrypotter.capabilities.WizardDataTypes;
import io.github.realyusufismail.harrypotter.capabilities.StarterKit;
import io.github.realyusufismail.harrypotter.alley.DiagonAlley;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;
import net.minecraft.world.item.Item;
import java.util.List;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.KarmaHelper;
import io.github.realyusufismail.harrypotter.capabilities.SelectedSpellHelper;
import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeHelper;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class PlayerJoinHandler {
    public static final RegistryObject<Item> STARTER_WAND = HarryPotterItemsInit.BASIC_WAND;
    public static final RegistryObject<Item> STARTER_HANDBOOK = HarryPotterItemsInit.WIZARDS_HANDBOOK;
    public static final List<String> STARTER_SPELLS = List.of("lumos", "nox");
    public static final String STARTER_SELECTED_SPELL = "lumos";

    public static void onPlayerLogin(ServerPlayer player) {
        WizardStatsHelper.endDuel(player);
        DiagonAlley.comeBack(player);
        LumosSpell.syncLumosStateFromData(player);
        HarryPotterMod.LOGGER.debug("Synced Lumos state for joining player: {}", player.getName().getString());
        giveStarterKit(player);
        giveHandbook(player);
    }

    private static void giveStarterKit(ServerPlayer player) {
        KarmaHelper.applyHealthPenalty(player);

        StarterKit kit = WizardDataTypes.STARTER_KIT.get(player);
        if (kit.firstJoinDone()) {
            return;
        }

        WizardDataTypes.STARTER_KIT.set(player, new StarterKit(true, kit.handbookReceived()));

        player.getInventory().add(new ItemStack(STARTER_WAND.get()));

        for (String spell : STARTER_SPELLS) {
            SpellKnowledgeHelper.learnSpell(player, spell);
        }

        SelectedSpellHelper.setSelectedSpell(player, STARTER_SELECTED_SPELL);

        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        player.sendSystemMessage(Component.literal("§5§l    Welcome to the Harry Potter Mod!"));
        player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7You've received:"));
        player.sendSystemMessage(Component.literal("  §e• Basic Wand"));
        player.sendSystemMessage(Component.literal("  §e• Lumos spell (light your wand tip)"));
        player.sendSystemMessage(Component.literal("  §e• Nox spell (turn Lumos off)"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6How to use:"));
        player.sendSystemMessage(Component.literal("  §7• §eRight-Click§7 wand to cast selected spell"));
        player.sendSystemMessage(Component.literal("  §7• §eShift+Right-Click§7 to open spell selector"));
        player.sendSystemMessage(Component.literal("  §7• Select §eNox§7 to turn off Lumos"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7Spell books teach you more spells."));
        player.sendSystemMessage(Component.literal("§7Use §e/handbook§7 to open the guide."));
        player.sendSystemMessage(Component.literal(""));
    }

    private static void giveHandbook(ServerPlayer player) {
        StarterKit kit = WizardDataTypes.STARTER_KIT.get(player);
        if (kit.handbookReceived()) {
            return;
        }

        ItemStack handbook = new ItemStack(STARTER_HANDBOOK.get());
        player.addItem(handbook);

        // Mark as received
        WizardDataTypes.STARTER_KIT.set(player, new StarterKit(kit.firstJoinDone(), true));

        // Welcome message
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        player.sendSystemMessage(Component.literal("§5§l    Welcome to the Harry Potter Mod!"));
        player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7You've received a §eWizard's Handbook§7!"));
        player.sendSystemMessage(Component.literal("§7Right-click it to learn about magic."));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7Or use §e/handbook§7 to open it anytime!"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§aGood luck on your magical journey! ✦"));
        player.sendSystemMessage(Component.literal(""));
    }
}
