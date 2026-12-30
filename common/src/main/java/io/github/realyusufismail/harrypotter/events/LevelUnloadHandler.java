package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;
import net.minecraft.world.level.LevelAccessor;

public class LevelUnloadHandler {
    public static void onLevelUnload(LevelAccessor level) {
        LumosSpell.clearAllLumos();
        HarryPotterMod.LOGGER.debug("Cleared all Lumos states on world unload ({})",
                level.isClientSide() ? "client" : "server");
    }
}
