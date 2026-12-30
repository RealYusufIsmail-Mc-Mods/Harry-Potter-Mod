package io.github.realyusufismail.harrypotter;

import io.github.realyusufismail.harrypotter.datagen.DataGenerators;
import io.github.realyusufismail.harrypotter.network.NeoForgePackets;
import io.github.realyusufismail.harrypotter.platform.NeoForgeRegistrationFactory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(HarryPotterMod.MODID)
public class HarryPotterNeoForge {
    public HarryPotterNeoForge(IEventBus modBus) {
        HarryPotterMod.init();
        NeoForgeRegistrationFactory.register(modBus);
        modBus.addListener(NeoForgePackets::register);
        modBus.addListener(DataGenerators::gatherData);
    }
}
