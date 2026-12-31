package io.github.realyusufismail.harrypotter.handbook;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.handbook.HandbookEntry.Block;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

final class HandbookText {
    private static final String PREFIX = "handbook." + HarryPotterMod.MODID + ".";

    private HandbookText() {
    }

    static MutableComponent of(String key, Object... args) {
        return Component.translatable(PREFIX + key, args);
    }

    static Block text(String key, Object... args) {
        return new Block.Text(of(key, args));
    }

    static Block fact(String label, Component value) {
        return new Block.Fact(of("fact." + label), value, null);
    }

    static Block fact(String label, Component value, String target) {
        return new Block.Fact(of("fact." + label), value, target);
    }
}
