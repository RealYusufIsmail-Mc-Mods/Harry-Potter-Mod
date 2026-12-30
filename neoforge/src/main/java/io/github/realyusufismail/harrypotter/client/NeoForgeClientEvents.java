package io.github.realyusufismail.harrypotter.client;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.client.gui.ManaHudOverlay;
import io.github.realyusufismail.harrypotter.client.renderer.AvadaKedavraRenderer;
import io.github.realyusufismail.harrypotter.client.renderer.LumosMaximaRenderer;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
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
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(HarryPotterEntities.AVADA_KEDAVRA.get(), AvadaKedavraRenderer::new);
        event.registerEntityRenderer(HarryPotterEntities.LUMOS_MAXIMA.get(), LumosMaximaRenderer::new);
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiLayerEvent.Post event) {
        if (event.getName().equals(VanillaGuiLayers.HOTBAR)) {
            ManaHudOverlay.render(event.getGuiGraphics());
        }
    }
}
