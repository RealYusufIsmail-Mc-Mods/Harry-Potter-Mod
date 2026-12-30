package io.github.realyusufismail.harrypotter.client.effect;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.world.phys.Vec3;

import java.util.function.IntPredicate;

public final class SpellEmitter extends NoRenderParticle {
    private final IntPredicate step;

    private SpellEmitter(ClientLevel level, Vec3 at, int ticks, IntPredicate step) {
        super(level, at.x, at.y, at.z);
        this.step = step;
        lifetime = ticks;
    }

    public static void start(ClientLevel level, Vec3 at, int ticks, IntPredicate step) {
        SpellEmitter emitter = new SpellEmitter(level, at, ticks, step);
        emitter.tick();
        if (emitter.isAlive()) {
            Minecraft.getInstance().particleEngine.add(emitter);
        }
    }

    @Override
    public void tick() {
        if (age >= lifetime || !step.test(age++)) {
            remove();
        }
    }
}
