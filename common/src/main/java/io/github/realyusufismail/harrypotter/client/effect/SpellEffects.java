package io.github.realyusufismail.harrypotter.client.effect;

import io.github.realyusufismail.harrypotter.client.WandLight;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterParticles;
import io.github.realyusufismail.harrypotter.entities.AvadaKedavraEntity;
import io.github.realyusufismail.harrypotter.entities.LumosMaximaEntity;
import io.github.realyusufismail.harrypotter.light.SpellLights;
import io.github.realyusufismail.harrypotter.network.SpellEffectPacket;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;
import io.github.realyusufismail.harrypotter.spells.SpellLook;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.DoubleFunction;

public final class SpellEffects {
    private static final int MOST_PARTICLES = 240;
    private static final int MOST_TRAIL_PARTICLES = 16;
    private static final double SEEN_FROM = 64;
    private static final double BOLT_SPEED = 2;
    private static final int WHITE = 0xFFFFFF;
    private static final int STONE = 0xB4B2BA;
    private static final int NOX_SMOKE = 0x3A3450;
    private static final int MANA_BLUE = 0x3A82E8;

    private static final double CLEAR_OF_EYES = 2.5;

    private static final Map<Player, Integer> DOMES = new WeakHashMap<>();
    private static int domes;

    private SpellEffects() {
    }

    public static void show(SpellEffectPacket packet) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        Entity source = level.getEntity(packet.source());
        if (!packet.canBeDrawnFrom(source) || isFar(source.position())) {
            return;
        }
        switch (packet.kind()) {
            case CAST -> SpellLook.of(packet.id())
                    .ifPresent(look -> cast(level, (Player) source, look, packet));
            case IMPACT -> killingImpact(level, (AvadaKedavraEntity) source, packet.end().orElseThrow());
            case LEARN -> swirl(level, (Player) source, SpellLights.colourOf(packet.id()), HarryPotterParticles.RUNE);
            case MANA -> swirl(level, (Player) source, MANA_BLUE, HarryPotterParticles.DROP);
        }
    }

    public static void trail(Entity projectile) {
        if (!(projectile.level() instanceof ClientLevel level) || isFar(projectile.position())) {
            return;
        }
        if (projectile instanceof AvadaKedavraEntity ball) {
            killingTrail(level, ball);
        } else if (projectile instanceof LumosMaximaEntity) {
            maximaTrail(level, projectile);
        }
    }

    private static void cast(ClientLevel level, Player caster, SpellLook look, SpellEffectPacket packet) {
        int colour = SpellLights.colourOf(look.spellId());
        Brush brush = new Brush(level, colour, MOST_PARTICLES);
        Vec3 end = packet.end().orElse(null);
        Vec3 tip = wandTip(level, caster, end);
        Entity target = packet.target() == SpellEffectPacket.NO_TARGET ? null : level.getEntity(packet.target());

        flourish(brush, tip, look == SpellLook.NOX ? NOX_SMOKE : colour);
        Runnable draw = switch (look) {
            case LUMOS -> () -> lumos(brush, tip);
            case NOX -> () -> nox(brush, tip);
            case LUMOS_MAXIMA -> () -> brush.main(HarryPotterParticles.GLOW, tip).size(0.55f, 0.1f).life(9);
            case LUMOS_SOLEM -> () -> solem(brush, tip);
            case ACCIO -> () -> accio(brush, tip, packet.points());
            case WINGARDIUM_LEVIOSA -> aimed(end, () -> leviosa(brush, tip, end, target));
            case ALOHOMORA -> aimed(end, () -> alohomora(brush, tip, end));
            case REPARO -> () -> reparo(brush, tip, end);
            case AGUAMENTI -> aimed(end, () -> aguamenti(brush, tip, end));
            case APARECIUM -> () -> aparecium(brush, caster);
            case STUPEFY -> aimed(end, () -> stupefy(brush, tip, end, target));
            case EXPELLIARMUS -> aimed(end, () -> expelliarmus(brush, tip, end, target,
                    isOwnView(caster) ? 0.5 : 1));
            case PETRIFICUS_TOTALUS -> aimed(end, () -> petrificus(brush, tip, end, target));
            case INCENDIO -> aimed(end, () -> incendio(brush, tip, end, target));
            case OBLIVIATE -> aimed(end, () -> obliviate(brush, tip, end, target));
            case PROTEGO -> () -> protego(brush, caster, packet.ticks());
            case EPISKEY -> () -> episkey(brush, caster);
            case REDUCTO -> aimed(end, () -> reducto(brush, tip, end, target));
            case SECTUMSEMPRA -> aimed(end, () -> sectumsempra(brush, tip, end, target));
            case AVADA_KEDAVRA -> () -> killingCast(brush, caster, tip);
        };
        draw.run();
    }

    private static Runnable aimed(Vec3 end, Runnable draw) {
        return end == null ? () -> {
        } : draw;
    }

    private static boolean isOwnView(Player caster) {
        Minecraft client = Minecraft.getInstance();
        return caster == client.player && client.options.getCameraType().isFirstPerson();
    }

    private static void flourish(Brush brush, Vec3 tip, int colour) {
        brush.more(HarryPotterParticles.GLOW, tip).colour(colour).size(0.16f, 0.04f).life(4);
        for (int i = 0; i < 6; i++) {
            brush.more(HarryPotterParticles.SPARK, tip).colour(mix(colour, WHITE, 0.4f))
                    .velocity(brush.scatter(0.07)).size(0.07f, 0.02f).life(6);
        }
    }

    private static void stupefy(Brush brush, Vec3 from, Vec3 to, Entity target) {
        Vec3 front = front(from, to, target);
        bolt(brush, from, front, (line, was, now) -> {
            ray(brush, line::at, was, now, 0.5, 0.12f, 10);
            sparks(brush, line, was, now);
            head(brush, line.at(now), 0.28f);
        }, () -> {
            flash(brush, front, 0.8f);
            for (int i = 0; i < 18; i++) {
                brush.more(HarryPotterParticles.SPARK, front).velocity(brush.scatter(0.22))
                        .size(0.13f, 0.03f).life(9);
            }
        });
    }

    private static void expelliarmus(Brush brush, Vec3 from, Vec3 to, Entity target, double wide) {
        Vec3 front = front(from, to, target);
        int orange = mix(brush.colour, 0xFFB040, 0.6f);
        bolt(brush, from, front, (line, was, now) -> {
            for (int strand = 0; strand < 2; strand++) {
                double turned = strand * Math.PI;
                DoubleFunction<Vec3> curve = d -> line.around(d, d * 2.6 + turned,
                        wide * (0.05 + Math.min(0.2, d * 0.05)) * Math.min(1, (line.length - d) / 0.7));
                int edge = strand == 0 ? brush.colour : orange;
                ray(brush, curve, was, now, 0.15, strand == 0 ? 0.075f : 0.055f, 11,
                        edge, mix(edge, WHITE, 0.6f));
            }
            head(brush, line.at(now), 0.24f);
        }, () -> {
            flash(brush, front, 0.65f);
            for (int i = 0; i < 16; i++) {
                double angle = i * Math.PI / 8;
                brush.more(HarryPotterParticles.SPARK, front)
                        .velocity(Math.cos(angle) * 0.13, 0.2 + 0.1 * brush.random.nextDouble(),
                                Math.sin(angle) * 0.13)
                        .gravity(0.7f).size(0.12f, 0.03f).life(12);
            }
        });
    }

    private static void petrificus(Brush brush, Vec3 from, Vec3 to, Entity target) {
        Vec3 front = front(from, to, target);
        bolt(brush, from, front, (line, was, now) -> {
            ray(brush, line::at, was, now, 0.5, 0.09f, 10);
            for (double d = was; d < now; d += 0.55) {
                brush.more(HarryPotterParticles.SMOKE, line.at(d)).colour(STONE).size(0.1f, 0.2f)
                        .opacity(0.6f).animate().life(12);
            }
            head(brush, line.at(now), 0.22f);
        }, () -> {
            double width = target == null ? 0.6 : Math.max(0.6, target.getBbWidth());
            double height = target == null ? 1.8 : target.getBbHeight();
            Vec3 feet = target == null ? to.add(0, -height / 2, 0) : target.position();
            int sides = brush.isFull() ? 20 : 10;
            for (double part : new double[]{0.35, 0.72}) {
                Vec3 middle = feet.add(0, height * part, 0);
                for (int i = 0; i < sides; i++) {
                    SpellParticle.Path first = closing(middle, i * Math.PI * 2 / sides, width);
                    SpellParticle.Path second = closing(middle, (i + 1) * Math.PI * 2 / sides, width);
                    brush.beam(first.at(0), second.at(0)).path(first, second).width(0.07f, 0.07f).life(24);
                }
            }
        });
    }

    private static SpellParticle.Path closing(Vec3 middle, double angle, double width) {
        return age -> {
            double shut = Math.min(1, age / 5.0);
            double radius = Mth.lerp(shut * shut, width * 2.2, width * 0.78);
            return middle.add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius);
        };
    }

    private static void reducto(Brush brush, Vec3 from, Vec3 to, Entity target) {
        Vec3 front = front(from, to, target);
        bolt(brush, from, front, (line, was, now) -> {
            ray(brush, line::at, was, now, 0.5, 0.15f, 9);
            sparks(brush, line, was, now);
            head(brush, line.at(now), 0.32f);
        }, () -> {
            flash(brush, front, 1.1f);
            for (int i = 0; i < 28; i++) {
                Vec3 away = brush.scatter(0.24);
                brush.main(HarryPotterParticles.CHIP, front)
                        .colour(i % 3 == 0 ? mix(brush.colour, STONE, 0.4f) : STONE)
                        .velocity(away.x, Math.abs(away.y) + 0.08, away.z)
                        .gravity(0.9f).solid().roll(brush.random.nextFloat() * Mth.TWO_PI, 0.3f)
                        .size(0.11f, 0.08f).life(18);
            }
            for (int i = 0; i < 6; i++) {
                brush.more(HarryPotterParticles.SMOKE, front.add(brush.scatter(0.3))).colour(STONE)
                        .velocity(brush.scatter(0.04)).size(0.2f, 0.45f).opacity(0.6f).worldLit().life(16);
            }
        });
    }

    private static void sectumsempra(Brush brush, Vec3 from, Vec3 to, Entity target) {
        double width = target == null ? 0.6 : target.getBbWidth();
        double height = target == null ? 1.8 : target.getBbHeight();
        Vec3 torso = target == null ? to : target.position().add(0, height * 0.62, 0);
        Vec3 body = isClear(brush.level, from, torso) ? torso : to;
        Vec3 chest = front(from, body, width * 0.6 + 0.2);
        Vec3 out = from.subtract(body).multiply(1, 0, 1).normalize();
        Vec3 right = new Vec3(out.z, 0, -out.x);
        bolt(brush, from, chest, (line, was, now) -> ray(brush, line::at, was, now, 0.5, 0.035f, 7),
                () -> SpellEmitter.start(brush.level, chest, 7, age -> {
                    if (age % 3 == 0) {
                        int cut = age / 3;
                        Vec3 middle = chest.add(0, new double[]{0.2, -0.05, -0.35}[cut], 0);
                        slash(brush, middle, right, new double[]{0.75, -0.6, 0.2}[cut], height * 0.95);
                    }
                    return true;
                }));
    }

    private static void slash(Brush brush, Vec3 middle, Vec3 right, double angle, double length) {
        Vec3 along = right.scale(Math.cos(angle)).add(0, Math.sin(angle), 0);
        Vec3 bow = right.scale(-Math.sin(angle)).add(0, Math.cos(angle), 0);
        int pieces = brush.isFull() ? 8 : 4;
        DoubleFunction<Vec3> curve = t -> middle.add(along.scale((t - 0.5) * length))
                .add(bow.scale(Math.sin(Math.PI * t) * 0.16));
        for (int i = 0; i < pieces; i++) {
            float start = i / (float) pieces;
            float end = (i + 1) / (float) pieces;
            brush.beam(curve.apply(start), curve.apply(end))
                    .colour(mix(brush.colour, WHITE, 0.5f), WHITE)
                    .width(0.015f + 0.13f * Mth.sin(Mth.PI * start), 0.015f + 0.13f * Mth.sin(Mth.PI * end))
                    .reveal(start, end).life(12);
        }
        for (int i = 0; i < 5; i++) {
            brush.more(HarryPotterParticles.SPARK, curve.apply(brush.random.nextDouble())).colour(WHITE)
                    .velocity(brush.scatter(0.14)).size(0.08f, 0.02f).life(8);
        }
    }

    private static void killingCast(Brush brush, Player caster, Vec3 tip) {
        flash(brush, tip, isOwnView(caster) ? 0.55f : 1.0f);
        Vec3 look = caster.getViewVector(1);
        Vec3 to = blocked(brush.level, tip, tip.add(look.scale(2.5)));
        jagged(brush, tip, to, 0.28, 6, 0.11f, 7);
        Vec3 fork = tip.lerp(to, 0.4);
        jagged(brush, fork, blocked(brush.level, fork, fork.add(look.scale(0.7)).add(brush.scatter(0.6))),
                0.15, 3, 0.05f, 6);
    }

    private static void killingTrail(ClientLevel level, AvadaKedavraEntity ball) {
        Brush brush = new Brush(level, SpellLights.colourOf(SpellLook.AVADA_KEDAVRA.spellId()), MOST_TRAIL_PARTICLES);
        Vec3 now = ball.struckAt().orElseGet(() -> ball.position().add(0, ball.getBbHeight() / 2, 0));
        Vec3 was = new Vec3(ball.xo, ball.yo + ball.getBbHeight() / 2, ball.zo);
        Vec3 seen = clearOfEyes(was, now);
        if (seen != null) {
            jagged(brush, seen, now, 0.24, 3, 0.14f, 8);
        }
        brush.main(HarryPotterParticles.GLOW, now).size(0.36f, 0.2f).life(2);
        if (seen != null) {
            brush.more(HarryPotterParticles.SMOKE, seen.add(brush.scatter(0.12)))
                    .colour(mix(brush.colour, 0x103018, 0.45f)).velocity(brush.scatter(0.02)).size(0.14f, 0.34f)
                    .opacity(0.75f).animate().life(16);
        }
    }

    private static void killingImpact(ClientLevel level, AvadaKedavraEntity ball, Vec3 point) {
        Brush brush = new Brush(level, SpellLights.colourOf(SpellLook.AVADA_KEDAVRA.spellId()), MOST_PARTICLES);
        Vec3 motion = ball.getDeltaMovement();
        Vec3 front = motion.lengthSqr() == 0 ? point : point.subtract(motion.normalize().scale(0.6));
        if (ball.struckAt().isEmpty()) {
            Vec3 seen = clearOfEyes(ball.position().add(0, ball.getBbHeight() / 2, 0), front);
            if (seen != null) {
                jagged(brush, seen, front, 0.24, 3, 0.14f, 8);
            }
        }
        flash(brush, front, 1.5f);
        for (int i = 0; i < 5; i++) {
            jagged(brush, front, front.add(brush.scatter(1).normalize().scale(1.1)), 0.18, 3, 0.06f, 8);
        }
        brush.shape(HarryPotterParticles.SKULL, front.add(0, 0.3, 0)).colour(mix(brush.colour, WHITE, 0.55f))
                .velocity(0, 0.035, 0).friction(1).size(0.55f, 0.75f).animate().life(30);
        for (int i = 0; i < 12; i++) {
            brush.more(HarryPotterParticles.SMOKE, front).velocity(brush.scatter(0.12)).friction(0.85f)
                    .size(0.18f, 0.42f).opacity(0.75f).animate().life(18);
        }
    }

    private static void jagged(Brush brush, Vec3 from, Vec3 to, double wide, int corners, float width, int life) {
        Vec3 last = from;
        for (int i = 1; i <= corners; i++) {
            Vec3 next = from.lerp(to, i / (double) corners);
            if (i < corners) {
                double near = Mth.clamp(next.distanceTo(eyes()) / 4, 0.1, 1);
                next = next.add(brush.scatter(wide * near));
            }
            brush.beam(last, next).colour(brush.colour, mix(brush.colour, WHITE, 0.8f)).width(width, width)
                    .life(life);
            last = next;
        }
    }

    private static void maximaTrail(ClientLevel level, Entity ball) {
        Brush brush = new Brush(level, SpellLights.colourOf(SpellLook.LUMOS_MAXIMA.spellId()), MOST_TRAIL_PARTICLES);
        Vec3 now = ball.position().add(0, ball.getBbHeight() / 2, 0);
        if (ball.getDeltaMovement().lengthSqr() > 0.001) {
            Vec3 was = clearOfEyes(new Vec3(ball.xo, ball.yo + ball.getBbHeight() / 2, ball.zo), now);
            if (was != null) {
                brush.beam(was, now).width(0.2f, 0.2f).old(1, 0).opacity(0.8f).life(13);
            }
            brush.main(HarryPotterParticles.GLOW, now).size(0.3f, 0.2f).life(2);
            brush.more(HarryPotterParticles.SPARK, now.add(brush.scatter(0.3))).velocity(brush.scatter(0.02))
                    .size(0.09f, 0.02f).life(16);
        } else if (ball.tickCount % 4 == 0) {
            brush.more(HarryPotterParticles.SPARK, now.add(brush.scatter(0.6))).velocity(brush.scatter(0.02))
                    .size(0.08f, 0.02f).animate().life(14);
        }
    }

    private static void obliviate(Brush brush, Vec3 from, Vec3 to, Entity target) {
        Vec3 head = target == null ? to : target.getEyePosition();
        Vec3 seen = isClear(brush.level, from, head) ? head : to;
        double around = target == null ? 0.65 : Math.max(0.65, target.getBbWidth() * 1.05);
        bolt(brush, from, front(from, seen, target),
                (line, was, now) -> ray(brush, d -> line.around(d, d * 2, 0.07), was, now, 0.33, 0.045f, 9),
                () -> swirlOfMemory(brush, head, around));
    }

    private static void swirlOfMemory(Brush brush, Vec3 head, double around) {
        int pieces = brush.isFull() ? 9 : 5;
        for (int arm = 0; arm < 3; arm++) {
            double start = arm * Math.PI * 2 / 3;
            double up = arm * 0.24 - 0.2;
            int edge = arm == 0 ? mix(brush.colour, WHITE, 0.35f) : brush.colour;
            SpellParticle.Path[] points = new SpellParticle.Path[pieces + 1];
            for (int i = 0; i <= pieces; i++) {
                double part = i / (double) pieces;
                points[i] = age -> {
                    double angle = start + age * 0.3 + part * 2.2;
                    double radius = around * (1.1 - age * 0.012);
                    return head.add(Math.cos(angle) * radius, up + part * 0.28 + age * 0.012,
                            Math.sin(angle) * radius);
                };
            }
            for (int i = 0; i < pieces; i++) {
                brush.beam(points[i].at(0), points[i + 1].at(0)).colour(edge, mix(edge, WHITE, 0.7f))
                        .path(points[i], points[i + 1])
                        .width(0.02f + 0.11f * i / pieces, 0.02f + 0.11f * (i + 1) / pieces).life(30);
            }
            brush.main(HarryPotterParticles.SPARK, points[pieces].at(0)).path(points[pieces])
                    .colour(mix(brush.colour, WHITE, 0.6f)).size(0.2f, 0.09f).life(26);
        }
    }

    private static void incendio(Brush brush, Vec3 from, Vec3 to, Entity target) {
        Vec3 front = front(from, to, target);
        Line line = Line.between(from, front);
        double speed = 0.6;
        int flight = Math.max(1, (int) (line.length / speed));
        SpellEmitter.start(brush.level, from, flight + 9, age -> {
            if (age < 9) {
                for (int i = 0; i < 6; i++) {
                    double angle = brush.random.nextDouble() * Math.PI * 2;
                    double wide = brush.random.nextDouble() * 0.7 / flight;
                    Vec3 velocity = line.ahead.scale(line.length / flight)
                            .add(line.side.scale(Math.cos(angle) * wide)).add(line.up.scale(Math.sin(angle) * wide));
                    brush.main(HarryPotterParticles.FLAME, from).colour(WHITE).velocity(velocity).friction(1)
                            .size(0.07f, 0.3f).animate().life(flight);
                }
                brush.more(HarryPotterParticles.SPARK, from).colour(0xFFB040)
                        .velocity(line.ahead.scale(speed).add(brush.scatter(0.12))).size(0.07f, 0.02f).life(flight);
            }
            if (age == flight) {
                for (int i = 0; i < 14; i++) {
                    brush.more(HarryPotterParticles.FLAME, front.add(brush.scatter(0.3))).colour(WHITE)
                            .velocity(brush.random.nextGaussian() * 0.02, 0.05, brush.random.nextGaussian() * 0.02)
                            .size(0.24f, 0.05f).animate().life(14);
                }
            }
            return true;
        });
    }

    private static void aguamenti(Brush brush, Vec3 from, Vec3 to) {
        int flight = 8;
        double rise = 0.5 + from.distanceTo(to) * 0.08;
        Vec3 top = from.lerp(to, 0.5).add(0, rise, 0);
        double high = isClear(brush.level, from, top) && isClear(brush.level, top, to) ? rise : 0;
        int light = mix(brush.colour, WHITE, 0.45f);
        SpellEmitter.start(brush.level, from, 12 + flight, age -> {
            if (age < 12) {
                for (int i = 0; i < 4; i++) {
                    double late = i / 4.0;
                    Vec3 jitter = brush.scatter(0.07);
                    SpellParticle.Path arc = old -> {
                        double t = Math.min(1, Math.max(0, old - late) / flight);
                        return from.lerp(to, t).add(jitter.x * t, 4 * high * t * (1 - t) + jitter.y * t, jitter.z * t);
                    };
                    brush.main(HarryPotterParticles.DROP, arc.at(0)).path(arc)
                            .colour(i % 2 == 0 ? brush.colour : light).size(0.11f).life(flight);
                }
            }
            if (age >= flight) {
                for (int i = 0; i < 3; i++) {
                    Vec3 away = brush.scatter(0.14);
                    brush.more(HarryPotterParticles.DROP, to).colour(light)
                            .velocity(away.x, Math.abs(away.y) + 0.08, away.z).gravity(1).size(0.07f).life(9);
                }
            }
            return true;
        });
    }

    private static void accio(Brush brush, Vec3 tip, List<Vec3> items) {
        for (Vec3 item : items) {
            for (int i = 0; i < 8; i++) {
                double angle = i * Math.PI / 4;
                Vec3 out = item.add(Math.cos(angle) * 0.6, 0.1, Math.sin(angle) * 0.6);
                brush.more(HarryPotterParticles.SPARK, out).velocity(item.subtract(out).scale(0.18))
                        .size(0.09f, 0.04f).life(7);
            }
            Line line = Line.between(item, tip);
            int flight = Math.max(6, (int) (line.length / 0.8));
            DoubleFunction<Vec3> arc = d -> line.at(d).add(0, Math.sin(Math.PI * d / line.length) * 0.4, 0);
            SpellEmitter.start(brush.level, item, flight, age -> {
                ray(brush, arc, line.length * age / flight, line.length * (age + 1) / flight, 0.4, 0.065f, 9);
                head(brush, arc.apply(line.length * (age + 1) / flight), 0.14f);
                return true;
            });
        }
    }

    private static void leviosa(Brush brush, Vec3 from, Vec3 to, Entity target) {
        bolt(brush, from, front(from, to, target),
                (line, was, now) -> ray(brush, d -> line.around(d, d * 3, 0.1), was, now, 0.25, 0.045f, 9),
                () -> {
                });
        double width = target == null ? 0.6 : Math.max(0.5, target.getBbWidth());
        double height = target == null ? 1.2 : target.getBbHeight();
        Vec3 feet = target == null ? to : target.position();
        SpellEmitter.start(brush.level, feet, 40, age -> {
            if (age % 2 == 0) {
                Vec3 under = target == null || target.isRemoved() ? feet : target.position();
                for (int i = 0; i < 3; i++) {
                    double angle = age * 0.9 + i * Math.PI * 2 / 3;
                    double radius = width * (0.8 + 0.7 * brush.random.nextDouble());
                    Vec3 start = under.add(Math.cos(angle) * radius,
                            brush.random.nextDouble() * height * 0.8 - 0.1, Math.sin(angle) * radius);
                    float phase = brush.random.nextFloat() * Mth.TWO_PI;
                    SpellParticle.Path drift = old -> start.add(Math.sin(old * 0.22 + phase) * 0.18, old * 0.04,
                            Math.cos(old * 0.17 + phase) * 0.1);
                    brush.main(HarryPotterParticles.FEATHER, drift.at(0)).path(drift)
                            .colour(mix(brush.colour, WHITE, 0.6f)).roll((float) Math.sin(phase) * 0.8f, 0.02f)
                            .size(0.25f).fadeIn(3).life(28);
                }
            }
            return true;
        });
    }

    private static void alohomora(Brush brush, Vec3 from, Vec3 to) {
        Vec3 middle = front(from, to, 0.3);
        Vec3 out = from.subtract(to).multiply(1, 0, 1).normalize();
        Vec3 right = new Vec3(out.z, 0, -out.x);
        bolt(brush, from, middle, (line, was, now) -> {
            for (double d = was; d < now; d += 0.28) {
                brush.main(HarryPotterParticles.GLOW, line.at(d)).size(0.08f, 0.02f).life(6);
            }
        }, () -> {
            List<double[]> key = new ArrayList<>();
            for (int i = 0; i < 14; i++) {
                double angle = i * Math.PI / 7;
                key.add(new double[]{Math.cos(angle) * 0.17, 0.25 + Math.sin(angle) * 0.17});
            }
            for (double v = 0.02; v > -0.42; v -= 0.07) {
                key.add(new double[]{0, v});
            }
            for (double v : new double[]{-0.26, -0.4}) {
                key.add(new double[]{0.07, v});
                key.add(new double[]{0.14, v});
            }
            for (double[] dot : key) {
                SpellParticle.Path turning = age -> {
                    double angle = -Math.PI / 2 * Mth.clamp((age - 7) / 7.0, 0, 1);
                    double u = dot[0] * Math.cos(angle) - dot[1] * Math.sin(angle);
                    double v = dot[0] * Math.sin(angle) + dot[1] * Math.cos(angle);
                    return middle.add(right.scale(u * 1.2)).add(0, v * 1.2, 0);
                };
                brush.main(HarryPotterParticles.GLOW, turning.at(0)).path(turning).size(0.075f).life(26);
            }
            for (int i = 0; i < 6; i++) {
                brush.more(HarryPotterParticles.SPARK, middle.add(brush.scatter(0.4))).fadeIn(8)
                        .size(0.1f).animate().life(24);
            }
        });
    }

    private static void reparo(Brush brush, Vec3 tip, Vec3 point) {
        Vec3 middle = point == null ? tip : front(tip, point, 0.35);
        for (int i = 0; i < 30; i++) {
            Vec3 start = middle.add(brush.scatter(1).normalize().scale(0.8 + brush.random.nextDouble() * 0.5));
            Vec3 stop = middle.add(brush.scatter(0.1));
            SpellParticle.Path together = age -> {
                double t = Math.min(1, age / 11.0);
                return start.lerp(stop, t * t);
            };
            brush.main(HarryPotterParticles.CHIP, start).path(together)
                    .colour(i % 3 == 0 ? brush.colour : mix(STONE, WHITE, 0.3f))
                    .roll(brush.random.nextFloat() * Mth.TWO_PI, 0.25f).size(0.09f).life(13);
        }
        SpellEmitter.start(brush.level, middle, 12, age -> {
            if (age == 11) {
                flash(brush, middle, 0.7f);
                for (int i = 0; i < 10; i++) {
                    brush.more(HarryPotterParticles.SPARK, middle).velocity(brush.scatter(0.1))
                            .size(0.1f, 0.02f).life(10);
                }
            }
            return true;
        });
    }

    private static void aparecium(Brush brush, Player caster) {
        Vec3 feet = caster.position();
        for (int i = 0; i < 22; i++) {
            double angle = i * 2.4;
            double radius = 1.3 + brush.random.nextDouble() * 1.1;
            Vec3 at = feet.add(Math.cos(angle) * radius, 0.3 + (i % 7) * 0.3, Math.sin(angle) * radius);
            brush.main(HarryPotterParticles.RUNE, at).velocity(0, 0.006, 0).friction(1).size(0.15f)
                    .fadeIn(14).life(44 + brush.random.nextInt(12));
        }
        for (int i = 0; i < 24; i++) {
            double angle = i * Math.PI / 12;
            brush.more(HarryPotterParticles.SPARK, feet.add(0, 0.15, 0))
                    .velocity(Math.cos(angle) * 0.2, 0, Math.sin(angle) * 0.2).friction(0.9f).size(0.08f).life(20);
        }
    }

    private static void episkey(Brush brush, Player caster) {
        int pale = mix(brush.colour, WHITE, 0.6f);
        brush.more(HarryPotterParticles.GLOW, caster.position().add(0, 0.15, 0)).size(0.9f, 0.3f)
                .opacity(0.5f).life(16);
        SpellEmitter.start(brush.level, caster.position(), 18, age -> {
            for (int i = 0; i < 3; i++) {
                double start = age * 0.45 + i * Math.PI * 2 / 3;
                float phase = brush.random.nextFloat() * Mth.TWO_PI;
                SpellParticle.Path rise = old -> {
                    double radius = 1.15 - old * 0.012;
                    double angle = start + old * 0.18;
                    return caster.position().add(Math.cos(angle) * radius, 0.05 + old * 0.09,
                            Math.sin(angle) * radius);
                };
                brush.main(HarryPotterParticles.PETAL, rise.at(0)).path(rise)
                        .colour(i == 0 ? pale : brush.colour).roll(phase, 0.12f).size(0.11f, 0.08f).life(22);
            }
            if (age % 3 == 0) {
                brush.more(HarryPotterParticles.SPARK, caster.position().add(brush.scatter(0.6)).add(0, 1, 0))
                        .colour(pale).velocity(0, 0.04, 0).size(0.1f, 0.02f).animate().life(14);
            }
            return true;
        });
    }

    private static void protego(Brush brush, Player caster, int ticks) {
        int dome = ++domes;
        DOMES.remove(caster);
        DOMES.put(caster, dome);
        boolean own = caster == Minecraft.getInstance().player;
        double radius = 1.35;
        double[][] rows = {{-24, 12}, {6, 12}, {36, 10}, {64, 6}, {90, 1}};
        for (int row = 0; row < rows.length; row++) {
            double pitch = Math.toRadians(rows[row][0]);
            int count = (int) rows[row][1];
            for (int i = 0; i < count; i++) {
                if (!brush.isFull() && (row + i) % 2 != 0) {
                    continue;
                }
                double yaw = (i + row * 0.5) * Math.PI * 2 / count;
                Vec3 out = new Vec3(Math.sin(yaw) * Math.cos(pitch), Math.sin(pitch),
                        Math.cos(yaw) * Math.cos(pitch)).scale(radius);
                Shield shield = new Shield(caster, out, dome, own);
                SpellParticle tile = brush.shape(HarryPotterParticles.TILE, shield.at(0));
                int ripple = row * 7 + i * 2;
                tile.path(age -> {
                    boolean inside = isOwnView(caster);
                    float wave = 0.82f + 0.18f * Mth.sin((age + ripple) * 0.25f);
                    tile.opacity((inside ? 0.22f : 0.42f) * wave);
                    return shield.at(age);
                }).facing(new Quaternionf().rotationYXZ((float) yaw, (float) -pitch, 0))
                        .colour(brush.colour).size(row == 4 ? 0.34f : 0.37f).opacity(0.42f).fadeIn(4).life(ticks);
            }
        }
        for (int i = 0; i < 24; i++) {
            double angle = i * Math.PI / 12;
            brush.more(HarryPotterParticles.SPARK, caster.position().add(0, 0.1, 0))
                    .velocity(Math.cos(angle) * 0.18, 0, Math.sin(angle) * 0.18).friction(0.88f)
                    .size(0.1f, 0.02f).life(14);
        }
    }

    private static void lumos(Brush brush, Vec3 tip) {
        brush.main(HarryPotterParticles.GLOW, tip).size(0.4f, 0.12f).life(10);
        for (int i = 0; i < 16; i++) {
            brush.main(HarryPotterParticles.SPARK, tip).velocity(brush.scatter(0.11)).friction(0.85f)
                    .size(0.09f, 0.02f).animate().life(14);
        }
    }

    private static void nox(Brush brush, Vec3 tip) {
        for (int i = 0; i < 14; i++) {
            Vec3 drift = brush.scatter(0.035);
            brush.main(HarryPotterParticles.SMOKE, tip.add(brush.scatter(0.08)))
                    .colour(i % 2 == 0 ? NOX_SMOKE : 0x6A6480)
                    .velocity(drift.x, Math.abs(drift.y) + 0.02, drift.z).size(0.09f, 0.24f).animate()
                    .life(18 + brush.random.nextInt(8));
        }
        for (int i = 0; i < 6; i++) {
            brush.more(HarryPotterParticles.SPARK, tip).colour(mix(brush.colour, NOX_SMOKE, 0.3f))
                    .velocity(brush.scatter(0.05)).gravity(0.3f).size(0.07f, 0.01f).life(12);
        }
    }

    private static void solem(Brush brush, Vec3 tip) {
        brush.main(HarryPotterParticles.BURST, tip).size(2.2f, 3.0f).opacity(0.8f).animate().life(11);
        brush.main(HarryPotterParticles.GLOW, tip).colour(WHITE).size(0.8f, 0.3f).life(7);
        for (int i = 0; i < 110; i++) {
            double y = 1 - (i + 0.5) / 55.0;
            double flat = Math.sqrt(Math.max(0, 1 - y * y));
            double angle = i * 2.39996;
            brush.main(HarryPotterParticles.SPARK, tip)
                    .velocity(Math.cos(angle) * flat * 0.85, y * 0.85, Math.sin(angle) * flat * 0.85)
                    .friction(0.91f).solid().size(0.26f, 0.06f).life(16);
        }
    }

    private static void swirl(ClientLevel level, Player player, int colour, RegistryObject<SimpleParticleType> extra) {
        Brush brush = new Brush(level, colour, MOST_PARTICLES);
        SpellEmitter.start(level, player.position(), 12, age -> {
            for (int arm = 0; arm < 2; arm++) {
                double start = age * 0.5 + arm * Math.PI;
                SpellParticle.Path rise = old -> player.position().add(Math.cos(start + old * 0.2) * 0.7,
                        0.2 + (age * 0.09) + old * 0.035, Math.sin(start + old * 0.2) * 0.7);
                brush.main(HarryPotterParticles.GLOW, rise.at(0)).path(rise).size(0.12f, 0.02f).life(11);
                if (age % 3 == 0) {
                    brush.more(extra, rise.at(0)).path(rise).colour(mix(colour, WHITE, 0.4f)).size(0.11f).life(14);
                }
            }
            return true;
        });
    }

    private static void head(Brush brush, Vec3 at, float size) {
        brush.main(HarryPotterParticles.GLOW, at).size(size).life(1);
        brush.main(HarryPotterParticles.SPARK, at).colour(mix(brush.colour, WHITE, 0.7f)).size(size * 0.6f).life(2);
    }

    private static void flash(Brush brush, Vec3 at, float size) {
        brush.main(HarryPotterParticles.BURST, at).size(size, size * 1.35f).animate().life(8);
        brush.more(HarryPotterParticles.GLOW, at).colour(mix(brush.colour, WHITE, 0.6f))
                .size(size * 0.45f, 0.05f).life(4);
    }

    private static void sparks(Brush brush, Line line, double was, double now) {
        for (double d = was; d < now; d += 0.7) {
            brush.more(HarryPotterParticles.SPARK, line.at(d).add(brush.scatter(0.12)))
                    .colour(mix(brush.colour, WHITE, 0.4f)).velocity(brush.scatter(0.03))
                    .size(0.07f, 0.02f).life(9);
        }
    }

    private static void ray(Brush brush, DoubleFunction<Vec3> curve, double was, double now, double piece,
                            float width, int life) {
        ray(brush, curve, was, now, piece, width, life, brush.colour, mix(brush.colour, WHITE, 0.75f));
    }

    private static void ray(Brush brush, DoubleFunction<Vec3> curve, double was, double now, double piece,
                            float width, int life, int edge, int core) {
        int pieces = Math.max(1, Mth.ceil((now - was) / (brush.isFull() ? piece : piece * 2)));
        Vec3 last = curve.apply(was);
        for (int i = 0; i < pieces; i++) {
            float start = i / (float) pieces;
            float end = (i + 1) / (float) pieces;
            Vec3 next = curve.apply(Mth.lerp(end, was, now));
            brush.beam(last, next).colour(edge, core).width(width, width).old(1 - start, 1 - end)
                    .reveal(start, end).life(life);
            last = next;
        }
    }

    private static void bolt(Brush brush, Vec3 from, Vec3 to, Stretch stretch, Runnable arrive) {
        Line line = Line.between(from, to);
        int ticks = Math.max(2, Mth.ceil(line.length / BOLT_SPEED));
        SpellEmitter.start(brush.level, from, ticks, age -> {
            stretch.draw(line, line.length * age / ticks, line.length * (age + 1) / ticks);
            if (age + 1 >= ticks) {
                arrive.run();
            }
            return true;
        });
    }

    private static Vec3 wandTip(ClientLevel level, Player caster, Vec3 end) {
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 tip = WandLight.tip(caster, camera, WandLight.wandArmIsLeft(caster), 1);
        Vec3 eyes = caster.getEyePosition();
        if (isClear(level, eyes, tip) && (end == null || isClear(level, tip, end))) {
            return tip;
        }
        return eyes.add(caster.getViewVector(1).scale(0.3)).add(0, -0.15, 0);
    }

    private static boolean isClear(ClientLevel level, Vec3 from, Vec3 to) {
        return blocked(level, from, to).distanceToSqr(to) < 0.1;
    }

    private static Vec3 blocked(ClientLevel level, Vec3 from, Vec3 to) {
        HitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
                CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS ? to : hit.getLocation();
    }

    private static Vec3 front(Vec3 from, Vec3 to, Entity target) {
        return target == null ? front(from, to, 0.12) : front(from, to, target.getBbWidth() * 0.6 + 0.1);
    }

    private static Vec3 front(Vec3 from, Vec3 to, double by) {
        Vec3 back = from.subtract(to);
        double length = back.length();
        return length <= by ? to : to.add(back.scale(by / length));
    }

    private static Vec3 clearOfEyes(Vec3 from, Vec3 to) {
        Vec3 eyes = eyes();
        for (int i = 0; i < 8; i++) {
            Vec3 point = from.lerp(to, i / 8.0);
            if (point.distanceToSqr(eyes) >= CLEAR_OF_EYES * CLEAR_OF_EYES) {
                return point;
            }
        }
        return null;
    }

    private static Vec3 eyes() {
        return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
    }

    private static boolean isFar(Vec3 position) {
        return eyes().distanceToSqr(position) > SEEN_FROM * SEEN_FROM;
    }

    private static int mix(int a, int b, float t) {
        int red = (int) Mth.lerp(t, a >> 16 & 0xFF, b >> 16 & 0xFF);
        int green = (int) Mth.lerp(t, a >> 8 & 0xFF, b >> 8 & 0xFF);
        int blue = (int) Mth.lerp(t, a & 0xFF, b & 0xFF);
        return red << 16 | green << 8 | blue;
    }

    @FunctionalInterface
    private interface Stretch {
        void draw(Line line, double was, double now);
    }

    private record Line(Vec3 from, Vec3 ahead, Vec3 side, Vec3 up, double length) {
        private static Line between(Vec3 from, Vec3 to) {
            Vec3 way = to.subtract(from);
            Vec3 ahead = way.lengthSqr() == 0 ? new Vec3(0, 0, 1) : way.normalize();
            Vec3 across = ahead.cross(new Vec3(0, 1, 0));
            Vec3 side = across.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : across.normalize();
            return new Line(from, ahead, side, side.cross(ahead), way.length());
        }

        private Vec3 at(double along) {
            return from.add(ahead.scale(along));
        }

        private Vec3 around(double along, double angle, double radius) {
            return at(along).add(side.scale(Math.cos(angle) * radius)).add(up.scale(Math.sin(angle) * radius));
        }
    }

    private record Shield(Player caster, Vec3 out, int dome, boolean own) {
        private Vec3 at(int age) {
            if (caster.isRemoved() || !caster.isAlive() || DOMES.getOrDefault(caster, 0) != dome
                    || own && age > 10 && !caster.hasEffect(MobEffects.DAMAGE_RESISTANCE)) {
                return null;
            }
            return caster.position().add(0, 0.95, 0).add(out);
        }
    }

    private static final class Brush {
        private final ClientLevel level;
        private final int colour;
        private final ParticleStatus setting = Minecraft.getInstance().options.particles().get();
        private final RandomSource random = RandomSource.create();
        private int left;
        private int mains;

        private Brush(ClientLevel level, int colour, int cap) {
            this.level = level;
            this.colour = colour;
            left = cap;
        }

        private SpellParticle main(RegistryObject<SimpleParticleType> type, Vec3 at) {
            return spawn(type, at, mains++ % 2 == 0 || isFull());
        }

        private SpellParticle more(RegistryObject<SimpleParticleType> type, Vec3 at) {
            return spawn(type, at, setting == ParticleStatus.ALL
                    || setting == ParticleStatus.DECREASED && random.nextBoolean());
        }

        private SpellParticle shape(RegistryObject<SimpleParticleType> type, Vec3 at) {
            return spawn(type, at, true);
        }

        private SpellBeam beam(Vec3 from, Vec3 to) {
            SpellBeam beam = new SpellBeam(level, from, to,
                    SpellParticles.sprites(HarryPotterParticles.STREAK.get()))
                    .colour(colour, mix(colour, WHITE, 0.75f));
            if (left > 0) {
                left--;
                Minecraft.getInstance().particleEngine.add(beam);
            }
            return beam;
        }

        private boolean isFull() {
            return setting == ParticleStatus.ALL;
        }

        private SpellParticle spawn(RegistryObject<SimpleParticleType> type, Vec3 at, boolean wanted) {
            Vec3 start = at == null ? Vec3.ZERO : at;
            Minecraft client = Minecraft.getInstance();
            SpellParticle particle = new SpellParticle(level, start, SpellParticles.sprites(type.get()))
                    .colour(colour)
                    .near((float) Mth.clamp(
                            client.gameRenderer.getMainCamera().getPosition().distanceTo(start) / 3, 0.15, 1));
            if (wanted && left > 0 && at != null) {
                left--;
                client.particleEngine.add(particle);
            }
            return particle;
        }

        private Vec3 scatter(double most) {
            return new Vec3(random.nextDouble() - 0.5, random.nextDouble() - 0.5, random.nextDouble() - 0.5)
                    .scale(2 * most);
        }
    }
}
