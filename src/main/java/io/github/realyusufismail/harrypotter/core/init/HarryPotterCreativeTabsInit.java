package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;


public class HarryPotterCreativeTabsInit {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, HarryPotterMod.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> HARRY_POTTER_TAB = CREATIVE_MODE_TABS.register(
            "harry_potter_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.harrypottermod.harry_potter_tab"))
                    .icon(() -> new ItemStack(HarryPotterItemsInit.MASTER_WAND.get()))
                    .displayItems((parameters, output) -> {
                        // Wands
                        output.accept(HarryPotterItemsInit.BASIC_WAND.get());
                        output.accept(HarryPotterItemsInit.APPRENTICE_WAND.get());
                        output.accept(HarryPotterItemsInit.MASTER_WAND.get());

                        // Spell Books
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_ACCIO.get());
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_STUPEFY.get());
                    })
                    .build()
    );
}

