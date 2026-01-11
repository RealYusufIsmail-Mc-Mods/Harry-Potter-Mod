package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers custom structures for the Harry Potter mod.
 */
public class HarryPotterStructures {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, HarryPotterMod.MODID);

    // Register the wand shop structure type
    public static final DeferredHolder<StructureType<?>, StructureType<WandShopStructure>> WAND_SHOP =
            STRUCTURE_TYPES.register("wand_shop", () -> () -> WandShopStructure.CODEC);
}

