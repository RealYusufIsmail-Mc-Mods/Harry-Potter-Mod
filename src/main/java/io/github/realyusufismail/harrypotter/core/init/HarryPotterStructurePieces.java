package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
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

    public static final DeferredHolder<StructurePieceType, StructurePieceType> WAND_SHOP_PIECE =
            STRUCTURE_PIECE_TYPES.register("wand_shop_piece",
                    () -> (StructurePieceType.ContextlessType) WandShopPiece::new);
}

