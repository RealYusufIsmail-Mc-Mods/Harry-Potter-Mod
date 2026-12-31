package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.platform.registry.RegistrationProvider;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HarryPotterParticles {
    public static final RegistrationProvider<ParticleType<?>> PARTICLES =
            RegistrationProvider.get(Registries.PARTICLE_TYPE, HarryPotterMod.MODID);

    private static final List<RegistryObject<SimpleParticleType>> TYPES = new ArrayList<>();
    public static final List<RegistryObject<SimpleParticleType>> ALL = Collections.unmodifiableList(TYPES);

    public static final RegistryObject<SimpleParticleType> SPARK = register("spark");
    public static final RegistryObject<SimpleParticleType> GLOW = register("glow");
    public static final RegistryObject<SimpleParticleType> STREAK = register("streak");
    public static final RegistryObject<SimpleParticleType> BURST = register("burst");
    public static final RegistryObject<SimpleParticleType> SMOKE = register("smoke");
    public static final RegistryObject<SimpleParticleType> RUNE = register("rune");
    public static final RegistryObject<SimpleParticleType> DROP = register("drop");
    public static final RegistryObject<SimpleParticleType> FLAME = register("flame");
    public static final RegistryObject<SimpleParticleType> FEATHER = register("feather");
    public static final RegistryObject<SimpleParticleType> PETAL = register("petal");
    public static final RegistryObject<SimpleParticleType> CHIP = register("chip");
    public static final RegistryObject<SimpleParticleType> TILE = register("tile");
    public static final RegistryObject<SimpleParticleType> SKULL = register("skull");

    private static RegistryObject<SimpleParticleType> register(String name) {
        RegistryObject<SimpleParticleType> type = PARTICLES.register(name, () -> new SimpleParticleType(false) {
        });
        TYPES.add(type);
        return type;
    }

    public static void init() {
    }
}
