package io.github.realyusufismail.harrypotter.client.effect;

import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

public final class SpellParticles {
    private static final Map<SimpleParticleType, SpriteSet> SPRITES = new HashMap<>();

    private SpellParticles() {
    }

    public static ParticleProvider<SimpleParticleType> provider(SimpleParticleType type, SpriteSet sprites) {
        SPRITES.put(type, sprites);
        return (options, level, x, y, z, xd, yd, zd) -> new SpellParticle(level, new Vec3(x, y, z), sprites)
                .velocity(xd, yd, zd)
                .life(20)
                .size(0.08f);
    }

    static SpriteSet sprites(SimpleParticleType type) {
        return SPRITES.get(type);
    }
}
