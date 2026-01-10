package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.capabilities.ManaHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Handles mana regeneration for players.
 *
 * Regeneration rates:
 * - Standing still: 0.15 mana/tick (3/second) - FAST
 * - Walking/moving: 0.1 mana/tick (2/second) - NORMAL
 * - Sprinting/fighting: 0.05 mana/tick (1/second) - SLOW
 * - Regeneration potion: +0.1 mana/tick bonus
 * - Well-fed (high hunger): +0.05 mana/tick bonus
 */
@EventBusSubscriber
public class ManaRegenHandler {

    private static final float BASE_REGEN_RATE = 0.1f; // Normal rate
    private static final float STANDING_BONUS = 0.05f; // Bonus when still
    private static final float SPRINTING_PENALTY = -0.05f; // Penalty when sprinting
    private static final float REGEN_POTION_BONUS = 0.1f; // Bonus from regeneration effect
    private static final float WELL_FED_BONUS = 0.05f; // Bonus when hunger > 15

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();

        // Only regenerate on server side
        if (player.level().isClientSide()) {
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

        // Regenerate mana every tick
        ManaHelper.regenerateMana(player);
    }
}

