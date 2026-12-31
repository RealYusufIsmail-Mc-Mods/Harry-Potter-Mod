package io.github.realyusufismail.harrypotter.capabilities;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.alley.WayBack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

public final class OldSaves {
    private static final String OLD = "harrypottermod";
    private static final String LEGACY_KEPT = "harrypottermod:legacy";
    private static final String PREFIX = "harrypottermod:";
    private static final String CORE = "yusufcore";
    private static final String ATTACHMENTS = "neoforge:attachments";
    private static final String PERSISTENT = "NeoForgeData";

    private final Player player;
    private final List<String> broken = new ArrayList<>();

    private OldSaves(Player player) {
        this.player = player;
    }

    // Returns what must still be written to the player's file, because it has not all been converted.
    public static CompoundTag convert(CompoundTag playerTag, Player player) {
        CompoundTag keep = new CompoundTag();
        keep(keep, playerTag, LEGACY_KEPT);
        boolean converted = playerTag.getCompound(CORE).getAllKeys().stream().anyMatch(key -> key.startsWith(PREFIX));
        if (converted) {
            if (playerTag.contains(OLD)) {
                keep(keep, playerTag, OLD);
                HarryPotterMod.LOGGER.warn("{} ({}) has data in the new layout and in the old {} tag. The old tag is "
                        + "ignored and left in the player file", player.getGameProfile().getName(), player.getUUID(), OLD);
            }
            return keep;
        }

        OldSaves old = new OldSaves(player);
        Tag saved = playerTag.get(OLD);
        if (saved != null) {
            if (saved instanceof CompoundTag data) {
                old.fromModTag(data);
            } else {
                old.broken.add(OLD);
            }
            old.report(keep, saved);
        } else {
            CompoundTag legacy = legacy(playerTag);
            if (!legacy.isEmpty()) {
                old.fromNeoForge(legacy);
                old.report(keep, legacy);
            }
        }
        return keep;
    }

    private static void keep(CompoundTag keep, CompoundTag playerTag, String key) {
        Tag tag = playerTag.get(key);
        if (tag != null) {
            keep.put(key, tag.copy());
        }
    }

    private void report(CompoundTag keep, Tag saved) {
        if (broken.isEmpty()) {
            return;
        }
        keep.put(LEGACY_KEPT, saved.copy());
        HarryPotterMod.LOGGER.error("Could not convert {} in the old save of {} ({}). The rest was converted, and "
                        + "the old data stays in the player file under {}", String.join(", ", broken),
                player.getGameProfile().getName(), player.getUUID(), LEGACY_KEPT);
    }

    private static CompoundTag legacy(CompoundTag playerTag) {
        CompoundTag legacy = new CompoundTag();
        copyOurs(legacy, playerTag.getCompound(ATTACHMENTS));
        copyOurs(legacy, playerTag.getCompound(PERSISTENT));
        return legacy;
    }

    private static void copyOurs(CompoundTag into, CompoundTag from) {
        from.getAllKeys().stream()
                .filter(key -> key.startsWith(PREFIX))
                .forEach(key -> into.put(key, from.get(key).copy()));
    }

    private void fromModTag(CompoundTag data) {
        sharedParts(data, "");
        starterKit(data, "first_join", "received_handbook");

        Optional<WayBack> wayBack = part(data, "way_back").flatMap(tag -> {
            Stream.of("x", "y", "z", "yaw")
                    .filter(key -> tag.contains(key) && !tag.contains(key, Tag.TAG_ANY_NUMERIC))
                    .forEach(key -> broken.add("way_back." + key));
            Optional<WayBack> read = WayBack.CODEC.parse(NbtOps.INSTANCE, tag).result();
            if (read.isEmpty()) {
                broken.add("way_back");
            }
            return read;
        });
        WizardDataTypes.ALLEY.set(player, new AlleyVisit(wayBack, number(data, "street_version", 1).intValue()));
    }

    private void fromNeoForge(CompoundTag legacy) {
        sharedParts(legacy, PREFIX);
        starterKit(legacy, PREFIX + "first_join", PREFIX + "received_handbook");
    }

    private void starterKit(CompoundTag tag, String firstJoin, String handbook) {
        WizardDataTypes.STARTER_KIT.set(player, new StarterKit(flag(tag, firstJoin), flag(tag, handbook)));
    }

    private void sharedParts(CompoundTag data, String prefix) {
        part(data, prefix + "mana").ifPresent(tag -> {
            WizardDataTypes.MANA.set(player, new Mana(number(tag, "mana", Mana.DEFAULT_MAX).intValue(),
                    number(tag, "maxMana", Mana.DEFAULT_MAX).intValue()));
            WizardDataTypes.MANA_REGEN.set(player, number(tag, "regenAccumulator", 0).floatValue());
            WizardDataTypes.LUMOS.set(player, flag(tag, "hasLumosActive"));
        });
        part(data, prefix + "karma").ifPresent(tag -> WizardDataTypes.KARMA.set(player,
                new Karma(number(tag, "karma", 0).intValue(), number(tag, "unforgivableCount", 0).intValue())));
        part(data, prefix + "spell_knowledge").ifPresent(tag -> {
            List<String> spells = new ArrayList<>();
            int count = number(tag, "count", 0).intValue();
            for (int i = 0; i < count; i++) {
                String spell = text(tag, "spell_" + i, "");
                if (!spell.isEmpty()) {
                    spells.add(spell);
                }
            }
            WizardDataTypes.KNOWN_SPELLS.set(player, WizardDataTypes.spells(spells));
        });
        part(data, prefix + "selected_spell").ifPresent(tag -> WizardDataTypes.SELECTED_SPELL.set(player,
                text(tag, "selected_spell", WizardDataTypes.STARTING_SPELL)));
        part(data, prefix + "wizard_stats").ifPresent(this::stats);
    }

    private void stats(CompoundTag tag) {
        String title = text(tag, "currentTitle", "");
        WizardDataTypes.STATS.set(player, new WizardStats(
                number(tag, "duelsWon", 0).intValue(),
                number(tag, "duelsLost", 0).intValue(),
                number(tag, "spellsCast", 0).intValue(),
                number(tag, "killsWithMagic", 0).intValue(),
                number(tag, "lumosUses", 0).intValue(),
                number(tag, "stupefyUses", 0).intValue(),
                number(tag, "protegoUses", 0).intValue(),
                number(tag, "expelliarmusUses", 0).intValue(),
                number(tag, "accioUses", 0).intValue(),
                title.isEmpty() ? WizardStats.FIRST_TITLE : title));

        Optional<UUID> opponent = Optional.empty();
        Tag id = tag.get("duelOpponent");
        if (id != null) {
            try {
                opponent = Optional.of(NbtUtils.loadUUID(id));
            } catch (IllegalArgumentException e) {
                broken.add("duelOpponent");
            }
        }
        WizardDataTypes.DUEL.set(player, new Duel(flag(tag, "inDuel") ? opponent : Optional.empty(),
                number(tag, "duelStartTime", 0).longValue()));
    }

    private Optional<CompoundTag> part(CompoundTag data, String name) {
        Tag tag = data.get(name);
        if (tag instanceof CompoundTag compound) {
            return Optional.of(compound);
        }
        if (tag != null) {
            broken.add(name);
        }
        return Optional.empty();
    }

    private Number number(CompoundTag tag, String key, Number fallback) {
        Tag value = tag.get(key);
        if (value instanceof NumericTag number) {
            return number.getAsNumber();
        }
        if (value != null) {
            broken.add(key);
        }
        return fallback;
    }

    private boolean flag(CompoundTag tag, String key) {
        return number(tag, key, 0).byteValue() != 0;
    }

    private String text(CompoundTag tag, String key, String fallback) {
        Tag value = tag.get(key);
        if (value instanceof StringTag) {
            return value.getAsString();
        }
        if (value != null) {
            broken.add(key);
        }
        return fallback;
    }
}
