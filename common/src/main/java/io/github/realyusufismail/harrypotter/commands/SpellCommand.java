package io.github.realyusufismail.harrypotter.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeHelper;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Set;

/**
 * Commands for managing player spells.
 * /spell list - List known spells
 * /spell learn <spell> - Learn a spell
 * /spell forget <spell> - Forget a spell
 * /spell clear - Clear all spells
 */
public class SpellCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("spell")
                        .then(Commands.literal("list")
                                .executes(context -> listSpells(context)))
                        .then(Commands.literal("learn")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("spell", StringArgumentType.string())
                                        .executes(context -> learnSpell(context, StringArgumentType.getString(context, "spell")))))
                        .then(Commands.literal("forget")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("spell", StringArgumentType.string())
                                        .executes(context -> forgetSpell(context, StringArgumentType.getString(context, "spell")))))
                        .then(Commands.literal("clear")
                                .requires(source -> source.hasPermission(2))
                                .executes(context -> clearSpells(context)))
                        .then(Commands.literal("give")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("spell", StringArgumentType.string())
                                                .executes(context -> giveSpell(context,
                                                        EntityArgument.getPlayer(context, "player"),
                                                        StringArgumentType.getString(context, "spell"))))))
        );
    }

    private static int listSpells(CommandContext<CommandSourceStack> context) {
        if (!(context.getSource().getEntity() instanceof ServerPlayer player)) {
            return 0;
        }

        Set<String> knownSpells = SpellKnowledgeHelper.getSpellKnowledge(player).getKnownSpells();

        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        player.sendSystemMessage(Component.literal("§5§l         ✦ YOUR KNOWN SPELLS ✦"));
        player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        player.sendSystemMessage(Component.literal(""));

        if (knownSpells.isEmpty()) {
            player.sendSystemMessage(Component.literal("§7You don't know any spells yet!"));
            player.sendSystemMessage(Component.literal("§7Find spell books to learn spells."));
        } else {
            player.sendSystemMessage(Component.literal("§7You know §e" + knownSpells.size() + "§7 spell(s):"));
            player.sendSystemMessage(Component.literal(""));
            for (String spell : knownSpells) {
                player.sendSystemMessage(Component.literal("  §e• §b" + spell.toUpperCase()));
            }
        }

        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        player.sendSystemMessage(Component.literal(""));

        return 1;
    }

    private static int learnSpell(CommandContext<CommandSourceStack> context, String spellId) {
        if (!(context.getSource().getEntity() instanceof ServerPlayer player)) {
            return 0;
        }

        boolean learned = SpellKnowledgeHelper.learnSpell(player, spellId, spellId.toUpperCase());

        if (learned) {
            player.sendSystemMessage(Component.literal("§aSuccessfully learned " + spellId + "!"));
        }

        return 1;
    }

    private static int forgetSpell(CommandContext<CommandSourceStack> context, String spellId) {
        if (!(context.getSource().getEntity() instanceof ServerPlayer player)) {
            return 0;
        }

        SpellKnowledgeHelper.forgetSpell(player, spellId);
        player.sendSystemMessage(Component.literal("§cForgotten " + spellId + "!"));

        return 1;
    }

    private static int clearSpells(CommandContext<CommandSourceStack> context) {
        if (!(context.getSource().getEntity() instanceof ServerPlayer player)) {
            return 0;
        }

        SpellKnowledgeHelper.clearAllSpells(player);
        return 1;
    }

    private static int giveSpell(CommandContext<CommandSourceStack> context, ServerPlayer target, String spellId) {
        boolean learned = SpellKnowledgeHelper.learnSpell(target, spellId, spellId.toUpperCase());

        if (learned) {
            context.getSource().sendSuccess(
                    () -> Component.literal("§aGave " + target.getName().getString() + " the spell: " + spellId),
                    true
            );
        } else {
            context.getSource().sendSuccess(
                    () -> Component.literal("§7" + target.getName().getString() + " already knows " + spellId),
                    true
            );
        }

        return 1;
    }
}

