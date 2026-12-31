package io.github.realyusufismail.harrypotter.commands;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.ChatFormatting;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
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
                player.sendSystemMessage(Component.literal("  §e• ")
                        .append(spellName(spell).withStyle(ChatFormatting.AQUA)));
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

        boolean learned = SpellKnowledgeHelper.learnSpell(player, spellId);

        if (learned) {
            player.sendSystemMessage(Component.literal("§aSuccessfully learned ")
                    .append(spellName(spellId).withStyle(ChatFormatting.GREEN))
                    .append(Component.literal("§a!")));
        }

        return 1;
    }

    private static int forgetSpell(CommandContext<CommandSourceStack> context, String spellId) {
        if (!(context.getSource().getEntity() instanceof ServerPlayer player)) {
            return 0;
        }

        SpellKnowledgeHelper.forgetSpell(player, spellId);
        player.sendSystemMessage(Component.literal("§cForgotten ")
                .append(spellName(spellId).withStyle(ChatFormatting.RED))
                .append(Component.literal("§c!")));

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
        boolean learned = SpellKnowledgeHelper.learnSpell(target, spellId);

        if (learned) {
            context.getSource().sendSuccess(
                    () -> Component.literal("§aGave " + target.getName().getString() + " the spell: ")
                            .append(spellName(spellId).withStyle(ChatFormatting.GREEN)),
                    true
            );
        } else {
            context.getSource().sendSuccess(
                    () -> Component.literal("§7" + target.getName().getString() + " already knows ")
                            .append(spellName(spellId).withStyle(ChatFormatting.GRAY)),
                    true
            );
        }

        return 1;
    }

    private static MutableComponent spellName(String spellId) {
        return SpellRegistry.getDisplayName(spellId).copy();
    }
}
