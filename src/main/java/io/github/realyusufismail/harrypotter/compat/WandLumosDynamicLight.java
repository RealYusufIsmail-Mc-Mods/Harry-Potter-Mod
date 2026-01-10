package io.github.realyusufismail.harrypotter.compat;

import dev.lambdaurora.lambdynlights.api.behavior.DynamicLightBehavior;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;


/**
 * Dynamic light behavior that follows a player holding a wand with Lumos active.
 * Emits light at level 15 around the player when Lumos is active, 0 otherwise.
 */
public class WandLumosDynamicLight implements DynamicLightBehavior {
    private final Player player;
    private int lastLuminance = 0;
    private int currentLuminance = 0;
    private BoundingBox boundingBox;
    private BlockPos lastPlayerPos;
    private boolean positionChanged = false;

    public WandLumosDynamicLight(Player player) {
        this.player = player;
        this.lastPlayerPos = player.blockPosition();
        updateBoundingBox();
    }

    /**
     * Update the bounding box to follow the player.
     */
    private void updateBoundingBox() {
        BlockPos playerPos = player.blockPosition();

        // Check if player has moved
        if (!playerPos.equals(lastPlayerPos)) {
            positionChanged = true;
            lastPlayerPos = playerPos;
        }

        // Create bounding box around player (15 block radius for max light)
        this.boundingBox = new BoundingBox(
                playerPos.getX() - 15, playerPos.getX() + 15,
                playerPos.getY() - 15, playerPos.getY() + 15,
                playerPos.getZ() - 15, playerPos.getZ() + 15
        );
    }

    /**
     * Called every tick to update the light.
     */
    public void tick() {
        updateBoundingBox();

        // Check if player has Lumos active
        boolean hasLumos = LumosSpell.hasActiveLumos(player);
        currentLuminance = hasLumos ? 15 : 0;
    }

    @Override
    public @Range(from = 0, to = 15) double lightAtPos(BlockPos pos, double falloffRatio) {
        if (currentLuminance == 0) {
            return 0.0;
        }

        // Calculate light level based on distance from player
        double dx = pos.getX() - player.getX() + 0.5;
        double dy = pos.getY() - player.getY() + 0.5;
        double dz = pos.getZ() - player.getZ() + 0.5;

        double distanceSquared = dx * dx + dy * dy + dz * dz;
        return Math.max(
                currentLuminance - Math.sqrt(distanceSquared) * falloffRatio,
                0.0
        );
    }

    @Override
    public @NotNull BoundingBox getBoundingBox() {
        return boundingBox;
    }

    @Override
    public boolean hasChanged() {
        boolean luminanceChanged = (currentLuminance != lastLuminance);
        if (luminanceChanged) {
            lastLuminance = currentLuminance;
        }

        boolean changed = luminanceChanged || positionChanged;
        if (positionChanged) {
            positionChanged = false; // Reset flag after reporting
        }

        return changed;
    }

    @Override
    public boolean isRemoved() {
        // Remove this light source if player is no longer valid
        return player.isRemoved() || !player.isAlive();
    }
}

