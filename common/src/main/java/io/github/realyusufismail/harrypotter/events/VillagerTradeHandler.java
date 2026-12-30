package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.core.init.HarryPotterTrades;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterVillagers;
import io.github.realyusufismail.harrypotter.villager.GregorovitchTrades;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;

import java.util.List;

public class VillagerTradeHandler {
    public static void addTrades(VillagerProfession profession,
                                 Int2ObjectMap<List<VillagerTrades.ItemListing>> trades) {
        if (profession != HarryPotterVillagers.WANDMAKER.get()) {
            return;
        }
        HarryPotterTrades.addTrades(trades);
        WandmakerTradesHandler.addTrades(trades);
        GregorovitchTrades.addTrades(trades);
    }
}
