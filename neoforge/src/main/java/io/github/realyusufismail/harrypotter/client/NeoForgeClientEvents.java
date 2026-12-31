package io.github.realyusufismail.harrypotter.client;

import io.github.realyusufismail.harrypotter.client.effect.SpellParticles;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterParticles;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.client.gui.HudOverlays;
import io.github.realyusufismail.harrypotter.client.renderer.LightOrbRenderer;
import io.github.realyusufismail.harrypotter.client.renderer.TomRenderer;
import io.github.realyusufismail.harrypotter.client.renderer.WizardRenderer;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import io.github.realyusufismail.harrypotter.light.LitPlayers;
import io.github.realyusufismail.harrypotter.light.SpellLights;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = HarryPotterMod.MODID, value = Dist.CLIENT)
public class NeoForgeClientEvents {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        HarryPotterClient.init();
    }

    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        LitPlayers.clear();
    }

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        for (RegistryObject<SimpleParticleType> type : HarryPotterParticles.ALL) {
            event.registerSpriteSet(type.get(), sprites -> SpellParticles.provider(type.get(), sprites));
        }
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(HarryPotterEntities.TOM.get(), TomRenderer::new);
        event.registerEntityRenderer(HarryPotterEntities.WIZARD.get(), WizardRenderer::new);
        event.registerEntityRenderer(HarryPotterEntities.AVADA_KEDAVRA.get(),
                context -> new LightOrbRenderer<>(context, SpellLights.KILLING_CURSE, 0.8f));
        event.registerEntityRenderer(HarryPotterEntities.LUMOS_MAXIMA.get(),
                context -> new LightOrbRenderer<>(context, SpellLights.MAXIMA, 1.6f));
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiLayerEvent.Post event) {
        if (event.getName().equals(VanillaGuiLayers.HOTBAR)) {
            HudOverlays.render(event.getGuiGraphics());
        }
    }
}
