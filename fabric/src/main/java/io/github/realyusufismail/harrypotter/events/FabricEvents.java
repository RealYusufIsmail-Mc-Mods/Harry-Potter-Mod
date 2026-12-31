package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.core.init.HarryPotterVillagers;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;

import java.util.ArrayList;
import java.util.List;

public class FabricEvents {
    public static void register() {
        ServerPlayConnectionEvents.JOIN.register(
                (handler, sender, server) -> PlayerJoinHandler.onPlayerLogin(handler.player));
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
