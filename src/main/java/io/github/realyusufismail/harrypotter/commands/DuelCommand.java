package io.github.realyusufismail.harrypotter.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.github.realyusufismail.harrypotter.capabilities.WizardStatsHelper;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Command to challenge other players to wizard duels.
 * Usage: /duel <player> - Challenge a player
 * Usage: /duel accept - Accept a pending duel request
 * Usage: /duel decline - Decline a pending duel request
 * Usage: /duel forfeit - Forfeit the current duel
 */
public class DuelCommand {

    // Track pending duel requests: challenged player UUID -> challenger UUID
    private static final Map<UUID, UUID> pendingDuels = new HashMap<>();

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("duel")
            .then(Commands.argument("player", EntityArgument.player())
                .executes(ctx -> challengePlayer(ctx, EntityArgument.getPlayer(ctx, "player"))))
            .then(Commands.literal("accept")
                .executes(DuelCommand::acceptDuel))
            .then(Commands.literal("decline")
                .executes(DuelCommand::declineDuel))
            .then(Commands.literal("forfeit")
                .executes(DuelCommand::forfeitDuel)));
    }

    private static int challengePlayer(CommandContext<CommandSourceStack> context, ServerPlayer target) {
        if (!(context.getSource().getEntity() instanceof ServerPlayer challenger)) {
            context.getSource().sendFailure(Component.literal("This command can only be used by players"));
            return 0;
        }

        // Can't duel yourself
        if (challenger.getUUID().equals(target.getUUID())) {
            challenger.sendSystemMessage(Component.literal("§cYou cannot duel yourself!"));
            return 0;
        }

        // Check if either player is already in a duel
        if (WizardStatsHelper.isInDuel(challenger)) {
            challenger.sendSystemMessage(Component.literal("§cYou are already in a duel!"));
            return 0;
        }
        if (WizardStatsHelper.isInDuel(target)) {
            challenger.sendSystemMessage(Component.literal("§c" + target.getName().getString() + " is already in a duel!"));
            return 0;
        }

        // Check for existing pending request
        if (pendingDuels.containsKey(target.getUUID())) {
            challenger.sendSystemMessage(Component.literal("§c" + target.getName().getString() + " already has a pending duel request!"));
            return 0;
        }

        // Send duel request
        pendingDuels.put(target.getUUID(), challenger.getUUID());

        challenger.sendSystemMessage(Component.literal("§d⚔ §5Duel request sent to §e" + target.getName().getString() + "§5!"));
        challenger.sendSystemMessage(Component.literal("§7Waiting for response..."));

        target.sendSystemMessage(Component.literal(""));
        target.sendSystemMessage(Component.literal("§d⚔ §5" + challenger.getName().getString() + " §dchallenges you to a wizard duel!"));
        target.sendSystemMessage(Component.literal("§7Type §a/duel accept §7or §c/duel decline"));
        target.sendSystemMessage(Component.literal(""));

        return 1;
    }

    private static int acceptDuel(CommandContext<CommandSourceStack> context) {
        if (!(context.getSource().getEntity() instanceof ServerPlayer accepter)) {
            context.getSource().sendFailure(Component.literal("This command can only be used by players"));
            return 0;
        }

        UUID challengerUUID = pendingDuels.remove(accepter.getUUID());
        if (challengerUUID == null) {
            accepter.sendSystemMessage(Component.literal("§cYou don't have any pending duel requests!"));
            return 0;
        }

        ServerPlayer challenger = accepter.getServer().getPlayerList().getPlayer(challengerUUID);
        if (challenger == null) {
            accepter.sendSystemMessage(Component.literal("§cThe challenger is no longer online!"));
            return 0;
        }

        // Start the duel!
        WizardStatsHelper.startDuel(challenger, accepter);

        // Announce duel start
        String startMessage = "§d⚔ §5WIZARD DUEL STARTED! §d⚔";
        String participants = "§e" + challenger.getName().getString() + " §7vs §e" + accepter.getName().getString();

        challenger.sendSystemMessage(Component.literal(""));
        challenger.sendSystemMessage(Component.literal(startMessage));
        challenger.sendSystemMessage(Component.literal(participants));
        challenger.sendSystemMessage(Component.literal("§7First to defeat the other wins!"));
        challenger.sendSystemMessage(Component.literal("§7Use §c/duel forfeit §7to surrender."));
        challenger.sendSystemMessage(Component.literal(""));

        accepter.sendSystemMessage(Component.literal(""));
        accepter.sendSystemMessage(Component.literal(startMessage));
        accepter.sendSystemMessage(Component.literal(participants));
        accepter.sendSystemMessage(Component.literal("§7First to defeat the other wins!"));
        accepter.sendSystemMessage(Component.literal("§7Use §c/duel forfeit §7to surrender."));
        accepter.sendSystemMessage(Component.literal(""));

        return 1;
    }

    private static int declineDuel(CommandContext<CommandSourceStack> context) {
        if (!(context.getSource().getEntity() instanceof ServerPlayer decliner)) {
            context.getSource().sendFailure(Component.literal("This command can only be used by players"));
            return 0;
        }

        UUID challengerUUID = pendingDuels.remove(decliner.getUUID());
        if (challengerUUID == null) {
            decliner.sendSystemMessage(Component.literal("§cYou don't have any pending duel requests!"));
            return 0;
        }

        ServerPlayer challenger = decliner.getServer().getPlayerList().getPlayer(challengerUUID);

        decliner.sendSystemMessage(Component.literal("§7Duel request declined."));

        if (challenger != null) {
            challenger.sendSystemMessage(Component.literal("§c" + decliner.getName().getString() + " declined your duel request."));
        }

        return 1;
    }

    private static int forfeitDuel(CommandContext<CommandSourceStack> context) {
        if (!(context.getSource().getEntity() instanceof ServerPlayer forfeiter)) {
            context.getSource().sendFailure(Component.literal("This command can only be used by players"));
            return 0;
        }

        if (!WizardStatsHelper.isInDuel(forfeiter)) {
            forfeiter.sendSystemMessage(Component.literal("§cYou are not in a duel!"));
            return 0;
        }

        UUID opponentUUID = WizardStatsHelper.getStats(forfeiter).getDuelOpponent();
        ServerPlayer opponent = forfeiter.getServer().getPlayerList().getPlayer(opponentUUID);

        // Record loss for forfeiter
        WizardStatsHelper.recordDuelLoss(forfeiter);
        WizardStatsHelper.endDuel(forfeiter);

        forfeiter.sendSystemMessage(Component.literal("§c⚔ You forfeited the duel! ⚔"));

        // Record win for opponent if online
        if (opponent != null) {
            WizardStatsHelper.recordDuelWin(opponent);
            WizardStatsHelper.endDuel(opponent);
            opponent.sendSystemMessage(Component.literal("§a⚔ " + forfeiter.getName().getString() + " forfeited! You win! ⚔"));
        }

        return 1;
    }

    /**
     * Called when a player defeats another player during a duel.
     * Should be called from combat event handlers.
     */
    public static void onPlayerDefeated(ServerPlayer winner, ServerPlayer loser) {
        if (!WizardStatsHelper.isInDuel(winner) || !WizardStatsHelper.isInDuel(loser)) {
            return;
        }

        // Verify they were dueling each other
        if (!WizardStatsHelper.getStats(winner).getDuelOpponent().equals(loser.getUUID())) {
            return;
        }

        // Record results
        WizardStatsHelper.recordDuelWin(winner);
        WizardStatsHelper.recordDuelLoss(loser);
        WizardStatsHelper.endDuel(winner);
        WizardStatsHelper.endDuel(loser);

        // Announce
        winner.sendSystemMessage(Component.literal("§a⚔ §2VICTORY! §aYou defeated " + loser.getName().getString() + "! ⚔"));
        loser.sendSystemMessage(Component.literal("§c⚔ §4DEFEAT! §cYou were defeated by " + winner.getName().getString() + "! ⚔"));
    }

    /**
     * Clean up pending duels for disconnected players
     */
    public static void onPlayerDisconnect(UUID playerUUID) {
        pendingDuels.remove(playerUUID);
        pendingDuels.values().removeIf(uuid -> uuid.equals(playerUUID));
    }
}
