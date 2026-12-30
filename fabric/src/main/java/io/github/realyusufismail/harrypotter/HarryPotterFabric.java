package io.github.realyusufismail.harrypotter;

import io.github.realyusufismail.harrypotter.events.FabricEvents;
import io.github.realyusufismail.harrypotter.network.FabricPackets;
import net.fabricmc.api.ModInitializer;

public class HarryPotterFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        HarryPotterMod.init();
        FabricPackets.register();
        FabricEvents.register();
    }
}
