package io.github.realyusufismail.harrypotter.spells;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.yusufcore.cooldown.Cooldowns;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class SpellCooldowns {
    // A held right click uses the wand every 4 ticks
    private static final int HOLD_TICKS = 6;
    private static final Cooldowns CASTS = new Cooldowns();
    private static final Map<UUID, Long> LAST_USES = new HashMap<>();

    private SpellCooldowns() {
    }

    public static boolean isReady(UUID player, Spell spell, long gameTime) {
        return CASTS.isReady(player, id(spell), gameTime);
    }

    public static void start(UUID player, Spell spell, long gameTime) {
        CASTS.start(player, id(spell), gameTime, spell.getCooldownTicks());
    }

    public static boolean isHeld(UUID player, long gameTime) {
        Long lastUse = LAST_USES.put(player, gameTime);
        return lastUse != null && gameTime >= lastUse && gameTime - lastUse < HOLD_TICKS;
    }

    public static void clear(UUID player) {
        CASTS.clear(player);
        LAST_USES.remove(player);
    }

    private static ResourceLocation id(Spell spell) {
        return ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, spell.getName());
    }
}
