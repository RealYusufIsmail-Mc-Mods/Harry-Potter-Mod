package io.github.realyusufismail.harrypotter;

import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import io.github.realyusufismail.harrypotter.entities.Tom;
import io.github.realyusufismail.harrypotter.entities.Wizard;
import io.github.realyusufismail.harrypotter.events.FabricEvents;
import io.github.realyusufismail.harrypotter.network.FabricPackets;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

public class HarryPotterFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        HarryPotterMod.init();
        FabricDefaultAttributeRegistry.register(HarryPotterEntities.TOM.get(), Tom.createAttributes());
        FabricDefaultAttributeRegistry.register(HarryPotterEntities.WIZARD.get(), Wizard.createAttributes());
        FabricPackets.register();
        FabricEvents.register();
    }
}
