package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.blocks.ArchBricksBlock;
import io.github.realyusufismail.harrypotter.platform.registry.RegistrationProvider;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import io.github.realyusufismail.harrypotter.HarryPotterMod;

public class HarryPotterBlocksInit {
    public static final RegistrationProvider<Block> BLOCKS =
            RegistrationProvider.get(Registries.BLOCK, HarryPotterMod.MODID);

    public static final RegistryObject<ArchBricksBlock> ARCH_BRICKS =
            BLOCKS.register("arch_bricks", ArchBricksBlock::new);

    public static void init() {
    }
}
