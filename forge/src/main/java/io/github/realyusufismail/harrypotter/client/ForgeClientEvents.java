package io.github.realyusufismail.harrypotter.client;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.client.gui.ManaHudOverlay;
import io.github.realyusufismail.harrypotter.client.renderer.LightOrbRenderer;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import io.github.realyusufismail.harrypotter.light.LightStyle;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = HarryPotterMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ForgeClientEvents {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        HarryPotterClient.init();
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(HarryPotterEntities.AVADA_KEDAVRA.get(),
                context -> new LightOrbRenderer<>(context, LightStyle.KILLING_CURSE, 0.8f));
        event.registerEntityRenderer(HarryPotterEntities.LUMOS_MAXIMA.get(),
                context -> new LightOrbRenderer<>(context, LightStyle.MAXIMA, 1.6f));
    }

    @SubscribeEvent
    public static void addGuiLayers(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().addAbove(ForgeLayeredDraw.PRE_SLEEP_STACK,
                ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "mana"), ForgeLayeredDraw.HOTBAR,
                (graphics, delta) -> ManaHudOverlay.render(graphics));
    }
}
