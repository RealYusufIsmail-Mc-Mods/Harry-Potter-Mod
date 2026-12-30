package io.github.realyusufismail.harrypotter.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.github.realyusufismail.harrypotter.capabilities.KarmaHelper;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * Commands for managing player karma.
 */
public class KarmaCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("karma")
                .then(Commands.literal("get")
                        .executes(KarmaCommand::getKarma)
                        .then(Commands.argument("player", EntityArgument.player())
                                .requires(source -> source.hasPermission(2))
                                .executes(context -> getKarmaOther(context, EntityArgument.getPlayer(context, "player")))))
                .then(Commands.literal("set")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("amount", IntegerArgumentType.integer(-100, 100))
                                        .executes(context -> setKarma(context,
                                                EntityArgument.getPlayer(context, "player"),
                                                IntegerArgumentType.getInteger(context, "amount"))))))
                .then(Commands.literal("add")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("amount", IntegerArgumentType.integer())
                                        .executes(context -> addKarma(context,
                                                EntityArgument.getPlayer(context, "player"),
                                                IntegerArgumentType.getInteger(context, "amount"))))))
        );
    }

    private static int getKarma(CommandContext<CommandSourceStack> context) {
        if (!(context.getSource().getEntity() instanceof Player player)) {
            context.getSource().sendFailure(Component.literal("Only players can use this command!"));
            return 0;
        }

        int karma = KarmaHelper.getKarma(player);
        int unforgivableCount = KarmaHelper.getUnforgivableCount(player);
        float maxHealth = player.getMaxHealth();
        String alignment = getAlignment(player);

        player.sendSystemMessage(Component.literal("§6━━━━━━━━ Karma Status ━━━━━━━━"));
        player.sendSystemMessage(Component.literal("§7Karma: §f" + karma + " §8(" + alignment + "§8)"));
        player.sendSystemMessage(Component.literal("§7Unforgivable Curses Used: §c" + unforgivableCount));
        player.sendSystemMessage(Component.literal("§7Max Health: §a" + (maxHealth / 2.0f) + " ❤"));
        player.sendSystemMessage(Component.literal("§7Health Penalty: §c-" + KarmaHelper.getHealthPenalty(player) + " HP"));
        player.sendSystemMessage(Component.literal("§6━━━━━━━━━━━━━━━━━━━━━━━━━━"));

        return 1;
    }

    private static int getKarmaOther(CommandContext<CommandSourceStack> context, Player target) {
        int karma = KarmaHelper.getKarma(target);
        int unforgivableCount = KarmaHelper.getUnforgivableCount(target);
        float maxHealth = target.getMaxHealth();
        String alignment = getAlignment(target);

        context.getSource().sendSuccess(() -> Component.literal("§6━━━━━━━━ " + target.getName().getString() + "'s Karma ━━━━━━━━"), false);
        context.getSource().sendSuccess(() -> Component.literal("§7Karma: §f" + karma + " §8(" + alignment + "§8)"), false);
        context.getSource().sendSuccess(() -> Component.literal("§7Unforgivable Curses: §c" + unforgivableCount), false);
        context.getSource().sendSuccess(() -> Component.literal("§7Max Health: §a" + (maxHealth / 2.0f) + " ❤"), false);

        return 1;
    }

    private static int setKarma(CommandContext<CommandSourceStack> context, Player target, int amount) {
        KarmaHelper.setKarma(target, amount);
        context.getSource().sendSuccess(() ->
            Component.literal("§aSet " + target.getName().getString() + "'s karma to " + amount), true);
        return 1;
    }

    private static int addKarma(CommandContext<CommandSourceStack> context, Player target, int amount) {
        KarmaHelper.addKarma(target, amount);
        int newKarma = KarmaHelper.getKarma(target);
        context.getSource().sendSuccess(() ->
            Component.literal("§aAdded " + amount + " karma to " + target.getName().getString() + " (now " + newKarma + ")"), true);
        return 1;
    }

    private static String getAlignment(Player player) {
        if (KarmaHelper.isDarkWizard(player)) {
            return "§4Dark Wizard";
        } else if (KarmaHelper.isLightWizard(player)) {
            return "§eLight Wizard";
        } else {
            return "§7Neutral";
        }
    }
}

