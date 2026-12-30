package io.github.realyusufismail.harrypotter.client;

import io.github.realyusufismail.harrypotter.client.renderer.LightOrbRenderer;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import io.github.realyusufismail.harrypotter.light.LightStyle;
import io.github.realyusufismail.harrypotter.network.LumosPacket;
import io.github.realyusufismail.harrypotter.network.OpenHandbookPacket;
import io.github.realyusufismail.harrypotter.network.SpellCastPacket;
import io.github.realyusufismail.harrypotter.network.SpellLightPacket;
import io.github.realyusufismail.harrypotter.network.SyncManaPacket;
import io.github.realyusufismail.harrypotter.network.SyncSelectedSpellPacket;
import io.github.realyusufismail.harrypotter.network.SyncSpellKnowledgePacket;
import io.github.realyusufismail.harrypotter.platform.FabricPlatformHelper;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class HarryPotterFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HarryPotterClient.init();
        EntityRendererRegistry.register(HarryPotterEntities.AVADA_KEDAVRA.get(),
                context -> new LightOrbRenderer<>(context, LightStyle.KILLING_CURSE, 0.8f));
        EntityRendererRegistry.register(HarryPotterEntities.LUMOS_MAXIMA.get(),
                context -> new LightOrbRenderer<>(context, LightStyle.MAXIMA, 1.6f));
        FabricPlatformHelper.setServerSender(ClientPlayNetworking::send);
        ClientPlayNetworking.registerGlobalReceiver(SyncSpellKnowledgePacket.TYPE,
                (packet, context) -> SyncSpellKnowledgePacket.handle(packet, context.player()));
        ClientPlayNetworking.registerGlobalReceiver(SyncManaPacket.TYPE,
                (packet, context) -> SyncManaPacket.handle(packet, context.player()));
        ClientPlayNetworking.registerGlobalReceiver(SyncSelectedSpellPacket.TYPE,
                (packet, context) -> SyncSelectedSpellPacket.handle(packet, context.player()));
        ClientPlayNetworking.registerGlobalReceiver(SpellCastPacket.TYPE,
                (packet, context) -> SpellCastPacket.handle(packet, context.player()));
        ClientPlayNetworking.registerGlobalReceiver(LumosPacket.TYPE,
                (packet, context) -> LumosPacket.handle(packet));
        ClientPlayNetworking.registerGlobalReceiver(OpenHandbookPacket.TYPE,
                (packet, context) -> OpenHandbookPacket.handle(packet));
        ClientPlayNetworking.registerGlobalReceiver(SpellLightPacket.TYPE,
                (packet, context) -> SpellLightPacket.handle(packet));
    }
}
