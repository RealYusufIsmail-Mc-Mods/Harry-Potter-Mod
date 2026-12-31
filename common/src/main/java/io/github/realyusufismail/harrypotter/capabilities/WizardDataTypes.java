package io.github.realyusufismail.harrypotter.capabilities;

import com.mojang.serialization.Codec;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.yusufcore.player.PlayerDataType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public final class WizardDataTypes {
    public static final String STARTING_SPELL = "lumos";

    public static final PlayerDataType<Mana> MANA = builder("mana", Mana.CODEC, () -> Mana.DEFAULT)
            .keepOnDeath()
            .syncToOwner(Mana.STREAM_CODEC)
            .register();

    public static final PlayerDataType<Float> MANA_REGEN = builder("mana_regen", Codec.FLOAT, () -> 0f)
            .keepOnDeath()
            .register();

    public static final PlayerDataType<Boolean> LUMOS = builder("lumos", Codec.BOOL, () -> false)
            .register();

    public static final PlayerDataType<Set<String>> KNOWN_SPELLS = builder("known_spells",
            Codec.STRING.listOf().xmap(WizardDataTypes::spells, List::copyOf), () -> spells(List.of()))
            .keepOnDeath()
            .syncToOwner(ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list())
                    .map(WizardDataTypes::spells, ArrayList::new))
            .register();

    public static final PlayerDataType<String> SELECTED_SPELL =
            builder("selected_spell", Codec.STRING, () -> STARTING_SPELL)
                    .keepOnDeath()
                    .syncToOwner(ByteBufCodecs.STRING_UTF8)
                    .register();

    public static final PlayerDataType<Karma> KARMA = builder("karma", Karma.CODEC, () -> Karma.NEUTRAL)
            .keepOnDeath()
            .register();

    public static final PlayerDataType<WizardStats> STATS = builder("stats", WizardStats.CODEC, () -> WizardStats.NEW)
            .keepOnDeath()
            .register();

    public static final PlayerDataType<Duel> DUEL = builder("duel", Duel.CODEC, () -> Duel.NONE)
            .register();

    public static final PlayerDataType<StarterKit> STARTER_KIT =
            builder("starter_kit", StarterKit.CODEC, () -> StarterKit.NOT_GIVEN)
                    .keepOnDeath()
                    .register();

    public static final PlayerDataType<AlleyVisit> ALLEY = builder("alley", AlleyVisit.CODEC, () -> AlleyVisit.NEVER)
            .keepOnDeath()
            .register();

    private WizardDataTypes() {
    }

    public static void init() {
    }

    static Set<String> spells(Collection<String> names) {
        return Collections.unmodifiableSet(new HashSet<>(names));
    }

    private static <T> PlayerDataType.Builder<T> builder(String name, Codec<T> codec, Supplier<T> defaultValue) {
        return PlayerDataType.builder(ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, name),
                codec, defaultValue);
    }
}
