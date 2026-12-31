package io.github.realyusufismail.harrypotter.util;

import io.github.realyusufismail.harrypotter.network.SpellEffectPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

public final class ClientAccess {
    public static Consumer<Player> openSpellSelector = player -> {
    };
    public static IntConsumer openHandbook = page -> {
    };
    public static Supplier<Player> localPlayer = () -> null;
    public static BooleanSupplier firstPerson = () -> true;
    public static Consumer<SpellEffectPacket> showSpellEffect = packet -> {
    };
    public static Consumer<Entity> showSpellTrail = projectile -> {
    };

    private ClientAccess() {
    }
}
