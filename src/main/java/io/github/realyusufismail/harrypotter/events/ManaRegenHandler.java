package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.capabilities.ManaHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles mana regeneration for players.
 *
 * Regeneration rates (per tick when regeneration runs):
 * - Standing still: 0.75 mana (3/second) - FAST
 * - Walking/moving: 0.5 mana (2/second) - NORMAL
 * - Sprinting/fighting: 0.25 mana (1/second) - SLOW
 * - Regeneration potion: +0.5 mana bonus
 * - Well-fed (high hunger): +0.25 mana bonus
 *
 * Performance: Runs every 5 ticks instead of every tick (80% CPU reduction)
 */
@EventBusSubscriber
public class ManaRegenHandler {

    // Tick counter for each player
    private static final Map<UUID, Integer> tickCounters = new ConcurrentHashMap<>();
    private static final int REGEN_FREQUENCY = 5; // Run every 5 ticks (0.25 seconds)

    // Multiplied by 5 since we run every 5 ticks instead of every tick
    private static final float BASE_REGEN_RATE = 0.5f; // Normal rate (2/second)
    private static final float STANDING_BONUS = 0.25f; // Bonus when still
    private static final float SPRINTING_PENALTY = -0.25f; // Penalty when sprinting
    private static final float REGEN_POTION_BONUS = 0.5f; // Bonus from regeneration effect
    private static final float WELL_FED_BONUS = 0.25f; // Bonus when hunger > 15

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();

        // Only regenerate on server side
        if (player.level().isClientSide()) {
            return;
        }

        UUID playerId = player.getUUID();

        // Throttle regeneration to every 5 ticks for performance
        int tickCount = tickCounters.getOrDefault(playerId, 0);
        tickCount++;
        tickCounters.put(playerId, tickCount);

        if (tickCount % REGEN_FREQUENCY != 0) {
            return;
        }

        // Calculate dynamic regen rate
        float regenRate = BASE_REGEN_RATE;

        // Bonus for standing still (check if player's movement is near zero)
        boolean isStanding = player.getDeltaMovement().horizontalDistanceSqr() < 0.001;
        if (isStanding) {
            regenRate += STANDING_BONUS;
        }

        // Penalty for sprinting
        if (player.isSprinting()) {
            regenRate += SPRINTING_PENALTY;
        }

        // Bonus from Regeneration potion effect
        if (player.hasEffect(MobEffects.REGENERATION)) {
            regenRate += REGEN_POTION_BONUS;
        }

        // Bonus when well-fed (hunger > 15)
        if (player.getFoodData().getFoodLevel() > 15) {
            regenRate += WELL_FED_BONUS;
        }

        // Apply custom regen rate
        io.github.realyusufismail.harrypotter.capabilities.ManaCapability manaData =
            player.getData(io.github.realyusufismail.harrypotter.core.init.HarryPotterAttachments.MANA);
        manaData.setRegenRate(regenRate);

        // Regenerate mana
        ManaHelper.regenerateMana(player);
    }

    /**
     * Clean up tick counter for disconnecting players
     */
    public static void cleanupPlayer(UUID playerId) {
        tickCounters.remove(playerId);
    }
}

