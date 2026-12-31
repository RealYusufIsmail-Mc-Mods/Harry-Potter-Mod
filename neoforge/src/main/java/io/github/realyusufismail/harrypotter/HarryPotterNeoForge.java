package io.github.realyusufismail.harrypotter;

import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import io.github.realyusufismail.harrypotter.datagen.DataGenerators;
import io.github.realyusufismail.harrypotter.entities.Tom;
import io.github.realyusufismail.harrypotter.entities.Wizard;
import io.github.realyusufismail.harrypotter.network.NeoForgePackets;
import io.github.realyusufismail.harrypotter.platform.NeoForgeRegistrationFactory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

@Mod(HarryPotterMod.MODID)
public class HarryPotterNeoForge {
    public HarryPotterNeoForge(IEventBus modBus) {
        HarryPotterMod.init();
        NeoForgeRegistrationFactory.register(modBus);
        modBus.addListener(NeoForgePackets::register);
        modBus.addListener((EntityAttributeCreationEvent event) -> {
            event.put(HarryPotterEntities.TOM.get(), Tom.createAttributes().build());
            event.put(HarryPotterEntities.WIZARD.get(), Wizard.createAttributes().build());
        });
        modBus.addListener(DataGenerators::gatherData);
    }
}
