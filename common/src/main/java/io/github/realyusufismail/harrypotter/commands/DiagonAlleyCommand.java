package io.github.realyusufismail.harrypotter.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import io.github.realyusufismail.harrypotter.alley.DiagonAlley;
import io.github.realyusufismail.harrypotter.alley.WayBack;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class DiagonAlleyCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("diagonalley")
                .requires(source -> source.hasPermission(0))
                .executes(DiagonAlleyCommand::goToDiagonAlley)
        );
    }

    private static int goToDiagonAlley(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();

        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.translatable("command.harrypottermod.diagonalley.players_only"));
            return 0;
        }

        if (DiagonAlley.isInside(player)) {
            source.sendFailure(Component.translatable("command.harrypottermod.diagonalley.already"));
            return 0;
        }

        if (!DiagonAlley.enter(player, WayBack.of(player))) {
            source.sendFailure(Component.translatable("command.harrypottermod.diagonalley.missing"));
            return 0;
        }

        source.sendSuccess(() -> Component.translatable("command.harrypottermod.diagonalley.welcome")
                .withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return 1;
    }
}
