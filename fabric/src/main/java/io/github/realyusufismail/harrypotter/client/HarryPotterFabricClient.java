package io.github.realyusufismail.harrypotter.client;

import io.github.realyusufismail.harrypotter.client.renderer.AvadaKedavraRenderer;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import io.github.realyusufismail.harrypotter.events.LevelUnloadHandler;
import io.github.realyusufismail.harrypotter.network.SyncSpellKnowledgePacket;
import io.github.realyusufismail.harrypotter.platform.FabricPlatformHelper;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class HarryPotterFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HarryPotterClient.init();
        EntityRendererRegistry.register(HarryPotterEntities.AVADA_KEDAVRA.get(), AvadaKedavraRenderer::new);
        FabricPlatformHelper.setServerSender(ClientPlayNetworking::send);
        ClientPlayNetworking.registerGlobalReceiver(SyncSpellKnowledgePacket.TYPE,
                (packet, context) -> SyncSpellKnowledgePacket.handle(packet, context.player()));
        ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register(
                (client, level) -> LevelUnloadHandler.onLevelUnload(level));
        ClientPlayConnectionEvents.DISCONNECT.register(
                (handler, client) -> client.execute(() -> LevelUnloadHandler.onLevelUnload(handler.getLevel())));
    }
}
