package io.github.realyusufismail.harrypotter.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.github.realyusufismail.harrypotter.items.HandbookPages;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

/**
 * Command to view the Wizard's Handbook pages.
 * /handbook - Show table of contents
 * /handbook <page> - Show specific page
 */
public class HandbookCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("handbook")
                        .executes(context -> showPage(context, 0))
                        .then(Commands.argument("page", IntegerArgumentType.integer(0, HandbookPages.LAST_PAGE))
                                .executes(context -> showPage(context, IntegerArgumentType.getInteger(context, "page"))))
        );
    }

    private static int showPage(CommandContext<CommandSourceStack> context, int page) {
        if (!(context.getSource().getEntity() instanceof ServerPlayer player)) {
            return 0;
        }

        HandbookPages.page(page).forEach(player::sendSystemMessage);

        return 1;
    }
}
