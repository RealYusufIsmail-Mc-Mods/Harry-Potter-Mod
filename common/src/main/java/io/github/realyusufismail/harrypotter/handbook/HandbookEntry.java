package io.github.realyusufismail.harrypotter.handbook;

import io.github.realyusufismail.harrypotter.advancements.WizardAdvancement;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public record HandbookEntry(HandbookTab tab, String id, Component title, ItemStack icon, @Nullable String spell,
                            List<Block> blocks) {
    public sealed interface Block {
        record Text(Component text) implements Block {
        }

        record Fact(Component label, Component value, @Nullable String target) implements Block {
        }

        record Link(Component name, String target) implements Block {
        }

        record Known(String spell) implements Block {
        }

        record Showcase(ItemStack stack) implements Block {
        }

        record Pictures(Component label, List<Picture> pictures) implements Block {
        }

        record Goods(ItemStack stack, Component name, Component price, @Nullable String target) implements Block {
        }

        record Step(WizardAdvancement advancement, @Nullable String target) implements Block {
        }
    }

    public record Picture(ItemStack stack, @Nullable String target) {
    }
}
