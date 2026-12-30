package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.platform.registry.RegistrationProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import io.github.realyusufismail.harrypotter.HarryPotterMod;

public class HarryPotterBlocksInit {
    public static final RegistrationProvider<Block> BLOCKS =
            RegistrationProvider.get(Registries.BLOCK, HarryPotterMod.MODID);

    public static void init() {
    }
}
