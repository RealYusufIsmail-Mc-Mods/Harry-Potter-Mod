package io.github.realyusufismail.harrypotter.client;

import io.github.realyusufismail.harrypotter.client.effect.SpellParticles;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterParticles;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.core.particles.SimpleParticleType;
import io.github.realyusufismail.harrypotter.client.renderer.LightOrbRenderer;
import io.github.realyusufismail.harrypotter.client.renderer.TomRenderer;
import io.github.realyusufismail.harrypotter.client.renderer.WizardRenderer;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import io.github.realyusufismail.harrypotter.light.LitPlayers;
import io.github.realyusufismail.harrypotter.light.SpellLights;
import io.github.realyusufismail.harrypotter.network.LumosPacket;
import io.github.realyusufismail.harrypotter.network.OpenHandbookPacket;
import io.github.realyusufismail.harrypotter.network.SpellEffectPacket;
import io.github.realyusufismail.harrypotter.network.SyncManaPacket;
import io.github.realyusufismail.harrypotter.network.SyncSelectedSpellPacket;
import io.github.realyusufismail.harrypotter.network.SyncSpellKnowledgePacket;
import io.github.realyusufismail.harrypotter.platform.FabricPlatformHelper;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class HarryPotterFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HarryPotterClient.init();
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> LitPlayers.clear());
        for (RegistryObject<SimpleParticleType> type : HarryPotterParticles.ALL) {
            ParticleFactoryRegistry.getInstance().register(type.get(),
                    sprites -> SpellParticles.provider(type.get(), sprites));
        }
        EntityRendererRegistry.register(HarryPotterEntities.TOM.get(), TomRenderer::new);
        EntityRendererRegistry.register(HarryPotterEntities.WIZARD.get(), WizardRenderer::new);
        EntityRendererRegistry.register(HarryPotterEntities.AVADA_KEDAVRA.get(),
                context -> new LightOrbRenderer<>(context, SpellLights.KILLING_CURSE, 0.8f));
        EntityRendererRegistry.register(HarryPotterEntities.LUMOS_MAXIMA.get(),
                context -> new LightOrbRenderer<>(context, SpellLights.MAXIMA, 1.6f));
        FabricPlatformHelper.setServerSender(ClientPlayNetworking::send);
        ClientPlayNetworking.registerGlobalReceiver(SyncSpellKnowledgePacket.TYPE,
                (packet, context) -> SyncSpellKnowledgePacket.handle(packet, context.player()));
        ClientPlayNetworking.registerGlobalReceiver(SyncManaPacket.TYPE,
                (packet, context) -> SyncManaPacket.handle(packet, context.player()));
        ClientPlayNetworking.registerGlobalReceiver(SyncSelectedSpellPacket.TYPE,
                (packet, context) -> SyncSelectedSpellPacket.handle(packet, context.player()));
        ClientPlayNetworking.registerGlobalReceiver(LumosPacket.TYPE,
                (packet, context) -> LumosPacket.handle(packet));
        ClientPlayNetworking.registerGlobalReceiver(OpenHandbookPacket.TYPE,
                (packet, context) -> OpenHandbookPacket.handle(packet));
        ClientPlayNetworking.registerGlobalReceiver(SpellEffectPacket.TYPE,
                (packet, context) -> SpellEffectPacket.handle(packet));
    }
}
