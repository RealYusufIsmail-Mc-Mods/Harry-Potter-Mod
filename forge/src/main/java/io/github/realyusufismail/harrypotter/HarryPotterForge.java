package io.github.realyusufismail.harrypotter;

import io.github.realyusufismail.yusufcore.registry.ForgeRegistration;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import io.github.realyusufismail.harrypotter.entities.Tom;
import io.github.realyusufismail.harrypotter.entities.Wizard;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(HarryPotterMod.MODID)
public class HarryPotterForge {
    public HarryPotterForge(FMLJavaModLoadingContext context) {
        HarryPotterMod.init();
        ForgeRegistration.register(HarryPotterMod.MODID, context.getModEventBus());
        context.getModEventBus().addListener((EntityAttributeCreationEvent event) -> {
            event.put(HarryPotterEntities.TOM.get(), Tom.createAttributes().build());
            event.put(HarryPotterEntities.WIZARD.get(), Wizard.createAttributes().build());
        });
    }
}
