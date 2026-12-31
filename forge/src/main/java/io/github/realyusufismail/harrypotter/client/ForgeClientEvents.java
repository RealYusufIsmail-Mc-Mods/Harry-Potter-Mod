package io.github.realyusufismail.harrypotter.client;

import io.github.realyusufismail.harrypotter.client.effect.SpellParticles;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterParticles;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.client.gui.HudOverlays;
import io.github.realyusufismail.harrypotter.client.renderer.LightOrbRenderer;
import io.github.realyusufismail.harrypotter.client.renderer.TomRenderer;
import io.github.realyusufismail.harrypotter.client.renderer.WizardRenderer;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import io.github.realyusufismail.harrypotter.light.LitPlayers;
import io.github.realyusufismail.harrypotter.light.SpellLights;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = HarryPotterMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ForgeClientEvents {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        HarryPotterClient.init();
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut left) -> LitPlayers.clear());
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
    public static void addGuiLayers(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().addAbove(ForgeLayeredDraw.PRE_SLEEP_STACK,
                ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "mana"), ForgeLayeredDraw.HOTBAR,
                (graphics, delta) -> HudOverlays.render(graphics));
    }
}
