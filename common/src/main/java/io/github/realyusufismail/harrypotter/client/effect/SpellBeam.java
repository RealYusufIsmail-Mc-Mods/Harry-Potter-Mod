package io.github.realyusufismail.harrypotter.client.effect;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class SpellBeam extends TextureSheetParticle {
    private static final float CORE_WIDTH = 0.4f;
    private static final float TAPER = 0.6f;
    private Vec3 from;
    private Vec3 to;
    private Vec3 lastFrom;
    private Vec3 lastTo;
    private SpellParticle.Path fromPath;
    private SpellParticle.Path toPath;
    private float fromWidth = 0.1f;
    private float toWidth = 0.1f;
    private float fromOld;
    private float toOld;
    private float revealFrom;
    private float revealTo;
    private float opacity = 1;
    private float coreRed = 1;
    private float coreGreen = 1;
    private float coreBlue = 1;

    public SpellBeam(ClientLevel level, Vec3 from, Vec3 to, SpriteSet sprites) {
        super(level, (from.x + to.x) / 2, (from.y + to.y) / 2, (from.z + to.z) / 2);
        this.from = from;
        this.to = to;
        lastFrom = from;
        lastTo = to;
        lifetime = 8;
        hasPhysics = false;
        pickSprite(sprites);
        setBoundingBox(new AABB(from, to));
    }

    public SpellBeam colour(int edge, int core) {
        setColor((edge >> 16 & 0xFF) / 255f, (edge >> 8 & 0xFF) / 255f, (edge & 0xFF) / 255f);
        coreRed = (core >> 16 & 0xFF) / 255f;
        coreGreen = (core >> 8 & 0xFF) / 255f;
        coreBlue = (core & 0xFF) / 255f;
        return this;
    }

    public SpellBeam width(float atFrom, float atTo) {
        fromWidth = atFrom;
        toWidth = atTo;
        return this;
    }

    public SpellBeam life(int ticks) {
        lifetime = Math.max(1, ticks);
        return this;
    }

    public SpellBeam opacity(float value) {
        opacity = value;
        return this;
    }

    public SpellBeam old(float atFrom, float atTo) {
        fromOld = atFrom;
        toOld = atTo;
        return this;
    }

    public SpellBeam reveal(float start, float end) {
        revealFrom = start;
        revealTo = end;
        return this;
    }

    public SpellBeam path(SpellParticle.Path first, SpellParticle.Path second) {
        fromPath = first;
        toPath = second;
        return this;
    }

    @Override
    public void tick() {
        lastFrom = from;
        lastTo = to;
        if (++age + Math.min(fromOld, toOld) >= lifetime) {
            remove();
            return;
        }
        if (fromPath != null) {
            Vec3 first = fromPath.at(age);
            Vec3 second = toPath.at(age);
            if (first == null || second == null) {
                remove();
                return;
            }
            from = first;
            to = second;
            setPos((from.x + to.x) / 2, (from.y + to.y) / 2, (from.z + to.z) / 2);
            setBoundingBox(new AABB(from, to));
        }
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        float grown = 1;
        if (age == 0 && revealTo > revealFrom) {
            grown = Mth.clamp((partialTicks - revealFrom) / (revealTo - revealFrom), 0, 1);
            if (grown == 0) {
                return;
            }
        }
        Vec3 eye = camera.getPosition();
        double ax = Mth.lerp(partialTicks, lastFrom.x, from.x) - eye.x;
        double ay = Mth.lerp(partialTicks, lastFrom.y, from.y) - eye.y;
        double az = Mth.lerp(partialTicks, lastFrom.z, from.z) - eye.z;
        double ux = (Mth.lerp(partialTicks, lastTo.x, to.x) - eye.x - ax) * grown;
        double uy = (Mth.lerp(partialTicks, lastTo.y, to.y) - eye.y - ay) * grown;
        double uz = (Mth.lerp(partialTicks, lastTo.z, to.z) - eye.z - az) * grown;
        double bx = ax + ux;
        double by = ay + uy;
        double bz = az + uz;

        double mx = -(ax + bx) / 2;
        double my = -(ay + by) / 2;
        double mz = -(az + bz) / 2;
        double sx = my * uz - mz * uy;
        double sy = mz * ux - mx * uz;
        double sz = mx * uy - my * ux;
        double length = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (length < 1.0E-7) {
            Vector3f up = camera.getUpVector();
            sx = up.x;
            sy = up.y;
            sz = up.z;
            length = 1;
        }

        float fromAge = age + partialTicks + fromOld;
        float toAge = age + partialTicks + toOld;
        float fromAlpha = alphaAt(fromAge);
        float toAlpha = alphaAt(toAge);
        if (fromAlpha <= 0 && toAlpha <= 0) {
            return;
        }
        double first = fromWidth * scale(fromAge, ax, ay, az) / length;
        double second = toWidth * scale(toAge, bx, by, bz) / length;

        quad(buffer, ax, ay, az, bx, by, bz, sx, sy, sz, first, second, rCol, gCol, bCol, fromAlpha, toAlpha);
        double near = 0.997;
        quad(buffer, ax * near, ay * near, az * near, bx * near, by * near, bz * near, sx, sy, sz,
                first * CORE_WIDTH * near, second * CORE_WIDTH * near, coreRed, coreGreen, coreBlue, fromAlpha,
                toAlpha);
    }

    private void quad(VertexConsumer buffer, double ax, double ay, double az, double bx, double by, double bz,
                      double sx, double sy, double sz, double first, double second,
                      float red, float green, float blue, float fromAlpha, float toAlpha) {
        vertex(buffer, ax - sx * first, ay - sy * first, az - sz * first, getU0(), getV1(), red, green, blue,
                fromAlpha);
        vertex(buffer, bx - sx * second, by - sy * second, bz - sz * second, getU1(), getV1(), red, green, blue,
                toAlpha);
        vertex(buffer, bx + sx * second, by + sy * second, bz + sz * second, getU1(), getV0(), red, green, blue,
                toAlpha);
        vertex(buffer, ax + sx * first, ay + sy * first, az + sz * first, getU0(), getV0(), red, green, blue,
                fromAlpha);
    }

    private static void vertex(VertexConsumer buffer, double x, double y, double z, float u, float v,
                               float red, float green, float blue, float alpha) {
        buffer.addVertex((float) x, (float) y, (float) z)
                .setUv(u, v)
                .setColor(red, green, blue, alpha)
                .setLight(LightTexture.FULL_BRIGHT);
    }

    private float alphaAt(float lived) {
        return opacity * Mth.clamp((lifetime - lived) / (lifetime * 0.5f), 0, 1);
    }

    private double scale(float lived, double x, double y, double z) {
        double near = Mth.clamp(Math.sqrt(x * x + y * y + z * z) / 3, 0.12, 1);
        return near * (1 - TAPER * Mth.clamp(lived / lifetime, 0, 1));
    }

    @Override
    public float getQuadSize(float partialTick) {
        return (float) from.distanceTo(to) / 2 + Math.max(fromWidth, toWidth);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
