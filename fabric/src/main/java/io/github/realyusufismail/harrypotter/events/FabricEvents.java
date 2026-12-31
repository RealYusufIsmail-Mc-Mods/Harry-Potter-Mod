package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterVillagers;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;

import java.util.ArrayList;
import java.util.List;

public class FabricEvents {
    // Only 0.2.0 and older still listen for this. They would join, and then show the wrong mana and spells.
    private static final ResourceLocation SENT_TO_OLD_CLIENTS_ONLY =
            ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "sync_mana");
    // The old client has no translation for the key, so it shows this.
    private static final String OLD_CLIENT =
            "Your Harry Potter Mod is too old for this server. Update it to 0.3.0 or newer";

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (ServerPlayNetworking.getSendable(handler).contains(SENT_TO_OLD_CLIENTS_ONLY)) {
                handler.disconnect(Component.translatableWithFallback("message.harrypottermod.old_client",
                        OLD_CLIENT));
                return;
            }
            PlayerJoinHandler.onPlayerLogin(handler.player);
        });
        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) -> server.execute(() -> PlayerLogoutHandler.onPlayerLogout(handler.player)));
        ServerPlayerEvents.AFTER_RESPAWN.register(
                (oldPlayer, newPlayer, alive) -> PlayerRespawnHandler.onPlayerRespawn(newPlayer));
        ServerTickEvents.END_SERVER_TICK.register(
                server -> server.getPlayerList().getPlayers().forEach(PlayerTickHandler::onPlayerTick));
        ServerLifecycleEvents.SERVER_STARTING.register(ServerStartingHandler::onServerStarting);
        ServerLifecycleEvents.SERVER_STARTED.register(ServerStartedHandler::onServerStarted);
        ServerTickEvents.END_SERVER_TICK.register(ServerTickHandler::onServerTick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ServerStopHandler.onServerStopped());
        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (hitResult == null && !player.isSpectator()) {
                VillagerInteractionHandler.onEntityInteract(player, level, entity);
            }
            return InteractionResult.PASS;
        });
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> CommandRegistrationHandler.register(dispatcher));
        registerTrades();
    }

    private static void registerTrades() {
        VillagerProfession wandmaker = HarryPotterVillagers.WANDMAKER.get();
        Int2ObjectMap<List<VillagerTrades.ItemListing>> trades = new Int2ObjectOpenHashMap<>();
        for (int level = 1; level <= 5; level++) {
            trades.put(level, new ArrayList<>());
        }
        VillagerTradeHandler.addTrades(wandmaker, trades);
        for (int level = 1; level <= 5; level++) {
            List<VillagerTrades.ItemListing> listings = trades.get(level);
            TradeOfferHelper.registerVillagerOffers(wandmaker, level, offers -> offers.addAll(listings));
        }
    }
}
