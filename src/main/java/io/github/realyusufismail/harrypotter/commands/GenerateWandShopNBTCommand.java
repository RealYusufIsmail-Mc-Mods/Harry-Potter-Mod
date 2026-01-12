package io.github.realyusufismail.harrypotter.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import io.github.realyusufismail.harrypotter.core.init.WandShopPiece;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Path;

/**
 * DEBUG COMMAND: Generates and saves the wand shop as an NBT structure file.
 * Usage: /generatewandshopnbt
 */
public class GenerateWandShopNBTCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("generatewandshopnbt")
                        .requires(source -> source.hasPermission(4))
                        .executes(GenerateWandShopNBTCommand::execute)
        );
    }

    private static int execute(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();

        if (!(source.getLevel() instanceof ServerLevel level)) {
            source.sendFailure(Component.literal("This command can only be used in a world!"));
            return 0;
        }

        BlockPos playerPos = BlockPos.containing(source.getPosition());
        BlockPos buildPos = playerPos.offset(10, 0, 10);

        source.sendSuccess(() -> Component.literal("§6Generating wand shop structure..."), false);

        try {
            // Clear the area first - remove any existing entities/items
            BlockPos.MutableBlockPos clearPos = new BlockPos.MutableBlockPos();
            for (int x = -5; x <= 15; x++) {
                for (int y = -1; y <= 10; y++) {
                    for (int z = -5; z <= 15; z++) {
                        clearPos.set(buildPos.getX() + x, buildPos.getY() + y, buildPos.getZ() + z);
                        // Remove all non-player entities in the area
                        level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class,
                                new net.minecraft.world.phys.AABB(clearPos),
                                entity -> !(entity instanceof net.minecraft.world.entity.player.Player))
                                .forEach(net.minecraft.world.entity.Entity::discard);
                    }
                }
            }

            // Generate the wand shop structure
            WandShopPiece piece = new WandShopPiece(buildPos);
            BoundingBox box = piece.getBoundingBox();

            piece.postProcess(
                    level,
                    level.structureManager(),
                    level.getChunkSource().getGenerator(),
                    level.getRandom(),
                    box,
                    level.getChunk(buildPos).getPos(),
                    buildPos
            );

            source.sendSuccess(() -> Component.literal("§aWand shop built at " + buildPos), false);

            // Wait for entities to settle (tick a few times)
            source.sendSuccess(() -> Component.literal("§eWaiting for entities to settle..."), false);

            // Give Mr. Ollivander time to settle
            try {
                Thread.sleep(500); // Wait half a second
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            // Now save it as a structure template including entities (Mr. Ollivander)
            StructureTemplate template = new StructureTemplate();
            BlockPos size = new BlockPos(
                    box.getXSpan(),
                    box.getYSpan(),
                    box.getZSpan()
            );

            // Fill from world with entities included
            BlockPos structureStart = new BlockPos(box.minX(), box.minY(), box.minZ());
            template.fillFromWorld(
                    level,
                    structureStart,
                    size,
                    true, // Include entities (Mr. Ollivander!)
                    Blocks.STRUCTURE_VOID
            );

            source.sendSuccess(() -> Component.literal("§aStructure captured with entities (Mr. Ollivander)"), false);

            // Save to file
            Path structuresPath = level.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
                    .resolve("generated/data/harrypottermod/structure/village/plains");

            structuresPath.toFile().mkdirs();
            File nbtFile = structuresPath.resolve("wand_shop.nbt").toFile();

            CompoundTag nbt = template.save(new CompoundTag());

            try (FileOutputStream fos = new FileOutputStream(nbtFile)) {
                NbtIo.writeCompressed(nbt, fos);
            }

            source.sendSuccess(() -> Component.literal("§a✓ Structure saved to: §f" + nbtFile.getAbsolutePath()), false);
            source.sendSuccess(() -> Component.literal("§eCopy this file to: §fsrc/main/resources/data/harrypottermod/structure/village/plains/wand_shop.nbt"), false);

            return 1;

        } catch (Exception e) {
            source.sendFailure(Component.literal("§cFailed to generate structure: " + e.getMessage()));
            e.printStackTrace();
            return 0;
        }
    }
}

