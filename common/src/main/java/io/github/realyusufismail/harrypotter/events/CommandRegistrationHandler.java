package io.github.realyusufismail.harrypotter.events;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import io.github.realyusufismail.harrypotter.commands.DiagonAlleyCommand;
import io.github.realyusufismail.harrypotter.commands.DuelCommand;
import io.github.realyusufismail.harrypotter.commands.HandbookCommand;
import io.github.realyusufismail.harrypotter.commands.KarmaCommand;
import io.github.realyusufismail.harrypotter.commands.ManaCommand;
import io.github.realyusufismail.harrypotter.commands.SpellCommand;
import io.github.realyusufismail.harrypotter.commands.WizardStatsCommand;

/**
 * Registers mod commands.
 */
public class CommandRegistrationHandler {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        ManaCommand.register(dispatcher);
        HandbookCommand.register(dispatcher);
        SpellCommand.register(dispatcher);
        KarmaCommand.register(dispatcher);
        DiagonAlleyCommand.register(dispatcher);
        WizardStatsCommand.register(dispatcher);
        DuelCommand.register(dispatcher);
    }
}

