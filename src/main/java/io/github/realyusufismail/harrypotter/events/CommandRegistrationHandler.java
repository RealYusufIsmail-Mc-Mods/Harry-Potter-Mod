package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.commands.DiagonAlleyCommand;
import io.github.realyusufismail.harrypotter.commands.GenerateWandShopNBTCommand;
import io.github.realyusufismail.harrypotter.commands.HandbookCommand;
import io.github.realyusufismail.harrypotter.commands.KarmaCommand;
import io.github.realyusufismail.harrypotter.commands.LocateWandShopCommand;
import io.github.realyusufismail.harrypotter.commands.ManaCommand;
import io.github.realyusufismail.harrypotter.commands.SpellCommand;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Registers mod commands.
 */
@EventBusSubscriber
public class CommandRegistrationHandler {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        ManaCommand.register(event.getDispatcher());
        HandbookCommand.register(event.getDispatcher());
        SpellCommand.register(event.getDispatcher());
        KarmaCommand.register(event.getDispatcher());
        DiagonAlleyCommand.register(event.getDispatcher()); // NEW: Diagon Alley teleport
        LocateWandShopCommand.register(event.getDispatcher());
        GenerateWandShopNBTCommand.register(event.getDispatcher());
    }
}

