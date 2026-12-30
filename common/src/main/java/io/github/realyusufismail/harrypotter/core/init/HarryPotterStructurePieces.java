package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.platform.registry.RegistrationProvider;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;
import io.github.realyusufismail.harrypotter.worldgen.structures.DiagonAlleyStructure;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

/**
 * Registers structure piece types for the Harry Potter mod.
 */
public class HarryPotterStructurePieces {
    public static final RegistrationProvider<StructurePieceType> STRUCTURE_PIECE_TYPES =
            RegistrationProvider.get(Registries.STRUCTURE_PIECE, HarryPotterMod.MODID);


    // Diagon Alley Structure Piece Type
    public static final RegistryObject<StructurePieceType> DIAGON_ALLEY_PIECE =
            STRUCTURE_PIECE_TYPES.register("diagon_alley_piece",
                    () -> (StructurePieceType.ContextlessType) DiagonAlleyStructure.DiagonAlleyPiece::new);

    public static void init() {
    }
}
