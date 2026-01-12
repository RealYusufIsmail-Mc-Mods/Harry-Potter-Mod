package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.worldgen.structures.DiagonAlleyStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers custom structures for the Harry Potter mod
 */
public class HarryPotterStructures {

    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
        DeferredRegister.create(Registries.STRUCTURE_TYPE, HarryPotterMod.MODID);

    // Diagon Alley Structure Type
    public static final DeferredHolder<StructureType<?>, StructureType<DiagonAlleyStructure>> DIAGON_ALLEY_TYPE =
        STRUCTURE_TYPES.register("diagon_alley",
            () -> explicitStructureTypeTyping(DiagonAlleyStructure.CODEC));


    /**
     * Helper method for structure type creation
     */
    private static <S extends net.minecraft.world.level.levelgen.structure.Structure> StructureType<S> explicitStructureTypeTyping(
            com.mojang.serialization.MapCodec<S> codec) {
        return () -> codec;
    }
}

