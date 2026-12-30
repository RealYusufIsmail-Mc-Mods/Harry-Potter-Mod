package io.github.realyusufismail.harrypotter.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.github.realyusufismail.harrypotter.capabilities.ManaHelper;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * Commands for managing player mana.
 * /mana check - Check current mana
 * /mana set <amount> - Set mana (admin only)
 * /mana add <amount> - Add mana (admin only)
 * /mana restore - Restore to full mana (admin only)
 */
public class ManaCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("mana")
                        .then(Commands.literal("check")
                                .executes(ManaCommand::checkMana))
                        .then(Commands.literal("set")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                        .executes(ManaCommand::setMana)))
                        .then(Commands.literal("add")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                        .executes(ManaCommand::addMana)))
                        .then(Commands.literal("restore")
                                .requires(source -> source.hasPermission(2))
                                .executes(ManaCommand::restoreMana))
        );
    }

    private static int checkMana(CommandContext<CommandSourceStack> context) {
        if (context.getSource().getEntity() instanceof Player player) {
            int currentMana = ManaHelper.getMana(player);
            int maxMana = ManaHelper.getMaxMana(player);
            float percentage = ManaHelper.getManaPercentage(player) * 100;

            player.sendSystemMessage(Component.literal(
                    String.format("§bMana: §e%d§7/§e%d §7(§a%.1f%%§7)",
                            currentMana, maxMana, percentage)
            ));
            return currentMana;
        }
        return 0;
    }

    private static int setMana(CommandContext<CommandSourceStack> context) {
        if (context.getSource().getEntity() instanceof Player player) {
            int amount = IntegerArgumentType.getInteger(context, "amount");
            ManaHelper.setMana(player, amount);

            player.sendSystemMessage(Component.literal(
                    String.format("§aMana set to: §e%d", amount)
            ));
            return amount;
        }
        return 0;
    }

    private static int addMana(CommandContext<CommandSourceStack> context) {
        if (context.getSource().getEntity() instanceof Player player) {
            int amount = IntegerArgumentType.getInteger(context, "amount");
            int before = ManaHelper.getMana(player);
            ManaHelper.addMana(player, amount);
            int after = ManaHelper.getMana(player);

            player.sendSystemMessage(Component.literal(
                    String.format("§aAdded §e%d§a mana (§e%d §7→ §e%d§7)",
                            amount, before, after)
            ));
            return after;
        }
        return 0;
    }

    private static int restoreMana(CommandContext<CommandSourceStack> context) {
        if (context.getSource().getEntity() instanceof Player player) {
            int before = ManaHelper.getMana(player);
            int maxMana = ManaHelper.getMaxMana(player);
            ManaHelper.setMana(player, maxMana);

            player.sendSystemMessage(Component.literal(
                    "§a✦ Mana fully restored! §7(§e" + before + " §7→ §e" + maxMana + "§7)"
            ));

            // Visual feedback particles
            if (player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                for (int i = 0; i < 30; i++) {
                    double angle = (2 * Math.PI * i) / 30;
                    double radius = 1.0;
                    double offsetX = Math.cos(angle) * radius;
                    double offsetZ = Math.sin(angle) * radius;

                    serverLevel.sendParticles(
                            net.minecraft.core.particles.ParticleTypes.ENCHANT,
                            player.getX() + offsetX,
                            player.getY() + 1.0,
                            player.getZ() + offsetZ,
                            1,
                            0, 0.5, 0,
                            0.1
                    );
                }
            }

            return maxMana;
        }
        return 0;
    }
}

