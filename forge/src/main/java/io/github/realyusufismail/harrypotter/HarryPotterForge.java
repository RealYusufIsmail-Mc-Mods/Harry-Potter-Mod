package io.github.realyusufismail.harrypotter;

import io.github.realyusufismail.harrypotter.network.ForgePackets;
import io.github.realyusufismail.harrypotter.platform.ForgeRegistrationFactory;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(HarryPotterMod.MODID)
public class HarryPotterForge {
    public HarryPotterForge(FMLJavaModLoadingContext context) {
        HarryPotterMod.init();
        ForgeRegistrationFactory.register(context.getModEventBus());
        ForgePackets.register();
    }
}
