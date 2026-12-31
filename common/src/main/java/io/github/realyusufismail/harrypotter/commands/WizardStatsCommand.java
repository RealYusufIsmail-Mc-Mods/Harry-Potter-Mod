package io.github.realyusufismail.harrypotter.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import io.github.realyusufismail.harrypotter.capabilities.WizardStatsHelper;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Command to view wizard statistics and title.
 * Usage: /wizardstats
 */
public class WizardStatsCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("wizardstats")
            .executes(WizardStatsCommand::showStats));
    }

    private static int showStats(CommandContext<CommandSourceStack> context) {
        if (!(context.getSource().getEntity() instanceof ServerPlayer player)) {
            context.getSource().sendFailure(Component.literal("This command can only be used by players"));
            return 0;
        }

        // Get stats
        String title = WizardStatsHelper.getTitle(player);
        int spellsCast = WizardStatsHelper.getSpellsCast(player);
        int duelsWon = WizardStatsHelper.getDuelsWon(player);
        int duelsLost = WizardStatsHelper.getDuelsLost(player);

        // Build stats display
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§5═══════ §d✦ Wizard Stats ✦ §5═══════"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7Title: §e" + title));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7Spells Cast: §b" + spellsCast));
        player.sendSystemMessage(Component.literal("§7Magic Kills: §4"
                + WizardStatsHelper.getStats(player).getKillsWithMagic()));
        player.sendSystemMessage(Component.literal("§7Duels Won: §a" + duelsWon));
        player.sendSystemMessage(Component.literal("§7Duels Lost: §c" + duelsLost));

        int totalDuels = duelsWon + duelsLost;
        if (totalDuels > 0) {
            int winRate = (duelsWon * 100) / totalDuels;
            player.sendSystemMessage(Component.literal("§7Win Rate: §6" + winRate + "%"));
        }

        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§5═══════════════════════════"));

        return 1;
    }
}
