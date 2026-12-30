package io.github.realyusufismail.harrypotter.client.effect;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public final class SpellParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    private float startSize = 0.1f;
    private float endSize = 0.1f;
    private float near = 1;
    private float opacity = 1;
    private float spin;
    private int fadeIn;
    private boolean animated;
    private boolean glows = true;
    private Path path;
    private Quaternionf facing;
    private Quaternionf back;

    public SpellParticle(ClientLevel level, Vec3 at, SpriteSet sprites) {
        super(level, at.x, at.y, at.z);
        this.sprites = sprites;
        lifetime = 10;
        friction = 0.96f;
        hasPhysics = false;
        pickSprite(sprites);
    }

    public SpellParticle life(int ticks) {
        lifetime = Math.max(1, ticks);
        return fade();
    }

    public SpellParticle size(float size) {
        return size(size, size);
    }

    public SpellParticle size(float from, float to) {
        startSize = from;
        endSize = to;
        if (!hasPhysics) {
            float widest = 2 * Math.max(from, to);
            setSize(widest, widest);
            setPos(x, y, z);
        }
        return this;
    }

    public SpellParticle near(float factor) {
        near = factor;
        return this;
    }

    public SpellParticle colour(int rgb) {
        setColor((rgb >> 16 & 0xFF) / 255f, (rgb >> 8 & 0xFF) / 255f, (rgb & 0xFF) / 255f);
        return this;
    }

    public SpellParticle opacity(float value) {
        opacity = value;
        return fade();
    }

    public SpellParticle fadeIn(int ticks) {
        fadeIn = ticks;
        return fade();
    }

    public SpellParticle velocity(Vec3 velocity) {
        return velocity(velocity.x, velocity.y, velocity.z);
    }

    public SpellParticle velocity(double x, double y, double z) {
        xd = x;
        yd = y;
        zd = z;
        return this;
    }

    public SpellParticle gravity(float value) {
        gravity = value;
        return this;
    }

    public SpellParticle friction(float value) {
        friction = value;
        return this;
    }

    public SpellParticle solid() {
        hasPhysics = true;
        setSize(0.05f, 0.05f);
        setPos(x, y, z);
        return this;
    }

    public SpellParticle worldLit() {
        glows = false;
        return this;
    }

    public SpellParticle animate() {
        animated = true;
        setSpriteFromAge(sprites);
        return this;
    }

    public SpellParticle roll(float angle, float each) {
        roll = angle;
        oRoll = angle;
        spin = each;
        return this;
    }

    public SpellParticle path(Path value) {
        path = value;
        return this;
    }

    public SpellParticle facing(Quaternionf value) {
        facing = value;
        back = new Quaternionf(value).rotateY(Mth.PI);
        return this;
    }

    private SpellParticle fade() {
        float out = Math.min(1, (lifetime - age) / Math.max(1f, lifetime * 0.4f));
        float in = fadeIn == 0 ? 1 : Math.min(1, (age + 1f) / fadeIn);
        alpha = opacity * out * in;
        return this;
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        oRoll = roll;
        if (age++ >= lifetime) {
            remove();
            return;
        }
        if (path != null) {
            Vec3 to = path.at(age);
            if (to == null) {
                remove();
                return;
            }
            setPos(to.x, to.y, to.z);
        } else {
            yd -= 0.04 * gravity;
            move(xd, yd, zd);
            xd *= friction;
            yd *= friction;
            zd *= friction;
        }
        roll += spin;
        if (animated) {
            setSpriteFromAge(sprites);
        }
        fade();
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        if (facing == null) {
            super.render(buffer, camera, partialTicks);
            return;
        }
        renderRotatedQuad(buffer, camera, facing, partialTicks);
        renderRotatedQuad(buffer, camera, back, partialTicks);
    }

    @Override
    public float getQuadSize(float partialTick) {
        return near * Mth.lerp(Math.min(1, (age + partialTick) / lifetime), startSize, endSize);
    }

    @Override
    protected int getLightColor(float partialTick) {
        return glows ? LightTexture.FULL_BRIGHT : super.getLightColor(partialTick);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @FunctionalInterface
    public interface Path {
        Vec3 at(int age);
    }
}
