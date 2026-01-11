package io.github.realyusufismail.harrypotter.client;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.client.renderer.AvadaKedavraRenderer;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Registers entity renderers on the client side
 */
@EventBusSubscriber(modid = HarryPotterMod.MODID, value = Dist.CLIENT)
public class EntityRendererRegistry {

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(HarryPotterEntities.AVADA_KEDAVRA.get(), AvadaKedavraRenderer::new);
    }
}

