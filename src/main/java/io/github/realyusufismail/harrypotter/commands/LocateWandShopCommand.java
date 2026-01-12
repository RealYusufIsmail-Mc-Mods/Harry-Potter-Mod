package io.github.realyusufismail.harrypotter.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterVillagers;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Command to locate the nearest wand shop with Mr. Ollivander.
 * Usage: /locatewandshop
 */
public class LocateWandShopCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("locatewandshop")
                        .requires(source -> source.hasPermission(2))
                        .executes(LocateWandShopCommand::execute)
        );
    }

    private static int execute(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();

        if (!(source.getLevel() instanceof ServerLevel level)) {
            source.sendFailure(Component.literal("This command can only be used in a world!"));
            return 0;
        }

        BlockPos playerPos = BlockPos.containing(source.getPosition());

        // Search for wandmaker villagers within a large radius
        int searchRadius = 5000; // 5000 blocks
        AABB searchBox = new AABB(playerPos).inflate(searchRadius);

        source.sendSuccess(() -> Component.literal("§6Searching for wand shops within " + searchRadius + " blocks..."), false);

        // Find all Wandmaker villagers (Mr. Ollivander)
        List<Villager> wandmakers = level.getEntitiesOfClass(
                Villager.class,
                searchBox,
                villager -> villager.getVillagerData().getProfession() == HarryPotterVillagers.WANDMAKER.get()
        );

        if (wandmakers.isEmpty()) {
            source.sendFailure(Component.literal("§cNo wand shops found within " + searchRadius + " blocks."));
            source.sendSuccess(() -> Component.literal("§eTry exploring more villages or use: §b/locate structure minecraft:village_plains"), false);
            return 0;
        }

        // Find the closest wandmaker
        Villager closest = null;
        double closestDistance = Double.MAX_VALUE;

        for (Villager wandmaker : wandmakers) {
            double distance = playerPos.distSqr(wandmaker.blockPosition());
            if (distance < closestDistance) {
                closestDistance = distance;
                closest = wandmaker;
            }
        }

        if (closest != null) {
            BlockPos shopPos = closest.blockPosition();
            int distance = (int) Math.sqrt(closestDistance);

            // Create clickable teleport command
            String teleportCommand = String.format("/tp @s %d %d %d",
                    shopPos.getX(), shopPos.getY(), shopPos.getZ());

            Component message = Component.literal("§a✨ Found Mr. Ollivander's Wand Shop! ✨\n")
                    .append(Component.literal("§7Location: §f[" + shopPos.getX() + ", " + shopPos.getY() + ", " + shopPos.getZ() + "]\n"))
                    .append(Component.literal("§7Distance: §f" + distance + " blocks\n"))
                    .append(Component.literal("§e[Click to Teleport]")
                            .setStyle(Style.EMPTY
                                    .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, teleportCommand))
                                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                                            Component.literal("§7Click to teleport to the wand shop!")))
                                    .withUnderlined(true)));

            source.sendSuccess(() -> message, false);

            HarryPotterMod.LOGGER.info("Found wand shop at {} (distance: {} blocks)", shopPos, distance);
            return 1;
        }

        source.sendFailure(Component.literal("§cFailed to locate wand shop."));
        return 0;
    }
}

