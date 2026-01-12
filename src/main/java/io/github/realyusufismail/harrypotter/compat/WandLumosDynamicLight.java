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
        this.boundingBox = createBoundingBox(lastPlayerPos);
    }

    /**
     * Create a bounding box around a position.
     */
    private BoundingBox createBoundingBox(BlockPos pos) {
        return new BoundingBox(
                pos.getX() - 15, pos.getX() + 15,
                pos.getY() - 15, pos.getY() + 15,
                pos.getZ() - 15, pos.getZ() + 15
        );
    }

    /**
     * Update the bounding box to follow the player.
     * Only marks as changed if the player has actually moved to a different block.
     */
    private void updateBoundingBox() {
        BlockPos playerPos = player.blockPosition();

        // Only update if player has moved to a different block position
        if (!playerPos.equals(lastPlayerPos)) {
            lastPlayerPos = playerPos;
            boundingBox = createBoundingBox(playerPos);
            positionChanged = true;
        }
    }

    /**
     * Called every tick to update the light.
     */
    public void tick() {
        updateBoundingBox();

        // Check if player has Lumos active
        boolean hasLumos = LumosSpell.hasActiveLumos(player);
        currentLuminance = hasLumos ? 14 : 0; // Level 14 = torch brightness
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
        // Only report change if luminance actually changed
        // Do NOT report position changes to avoid triggering spatial lookup resize
        boolean luminanceChanged = (currentLuminance != lastLuminance);
        if (luminanceChanged) {
            lastLuminance = currentLuminance;
        }

        // Always reset position changed flag without reporting it
        if (positionChanged) {
            positionChanged = false;
        }

        // ONLY report luminance changes (turning light on/off)
        // Position updates will be handled by lightAtPos() calculations
        return luminanceChanged;
    }

    @Override
    public boolean isRemoved() {
        // Remove this light source if player is no longer valid
        return player.isRemoved() || !player.isAlive();
    }
}

