package io.github.realyusufismail.harrypotter.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.github.realyusufismail.harrypotter.handbook.HandbookContent;
import io.github.realyusufismail.harrypotter.network.OpenHandbookPacket;
import io.github.realyusufismail.harrypotter.network.PacketHandler;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

/**
 * Command to open the Wizard's Handbook.
 * /handbook - Open it where it was left
 * /handbook <page> - Open an entry
 */
public class HandbookCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("handbook")
                        .executes(context -> open(context, OpenHandbookPacket.LAST_PLACE))
                        .then(Commands.argument("page", IntegerArgumentType.integer(0, HandbookContent.entries().size() - 1))
                                .executes(context -> open(context, IntegerArgumentType.getInteger(context, "page"))))
        );
    }

    private static int open(CommandContext<CommandSourceStack> context, int page) {
        if (!(context.getSource().getEntity() instanceof ServerPlayer player)) {
            return 0;
        }

        return PacketHandler.sendToPlayer(new OpenHandbookPacket(page), player) ? 1 : 0;
    }
}
