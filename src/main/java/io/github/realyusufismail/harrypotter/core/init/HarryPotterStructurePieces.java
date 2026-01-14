package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.worldgen.structures.DiagonAlleyStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers structure piece types for the Harry Potter mod.
 */
public class HarryPotterStructurePieces {
    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, HarryPotterMod.MODID);


    // Diagon Alley Structure Piece Type
    public static final DeferredHolder<StructurePieceType, StructurePieceType> DIAGON_ALLEY_PIECE =
            STRUCTURE_PIECE_TYPES.register("diagon_alley_piece",
                    () -> (StructurePieceType.ContextlessType) DiagonAlleyStructure.DiagonAlleyPiece::new);
}

