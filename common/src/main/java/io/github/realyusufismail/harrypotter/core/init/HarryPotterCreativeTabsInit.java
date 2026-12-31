package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.platform.Services;
import io.github.realyusufismail.harrypotter.platform.registry.RegistrationProvider;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;


public class HarryPotterCreativeTabsInit {
    public static final RegistrationProvider<CreativeModeTab> CREATIVE_MODE_TABS =
            RegistrationProvider.get(Registries.CREATIVE_MODE_TAB, HarryPotterMod.MODID);

    public static final RegistryObject<CreativeModeTab> HARRY_POTTER_TAB = CREATIVE_MODE_TABS.register(
            "harry_potter_tab",
            () -> Services.PLATFORM.creativeTabBuilder()
                    .title(Component.translatable("itemGroup.harrypottermod.harry_potter_tab"))
                    .icon(() -> new ItemStack(HarryPotterItemsInit.MASTER_WAND.get()))
                    .displayItems((parameters, output) -> {
                        // Guide Book
                        output.accept(HarryPotterItemsInit.WIZARDS_HANDBOOK.get());

                        // Wands
                        output.accept(HarryPotterItemsInit.BASIC_WAND.get());
                        output.accept(HarryPotterItemsInit.APPRENTICE_WAND.get());
                        output.accept(HarryPotterItemsInit.MASTER_WAND.get());
                        output.accept(HarryPotterItemsInit.PHOENIX_WAND.get());
                        output.accept(HarryPotterItemsInit.DRAGON_WAND.get());
                        output.accept(HarryPotterItemsInit.UNICORN_WAND.get());
                        output.accept(HarryPotterItemsInit.ELDER_WAND.get());

                        // Spell Books - Utility/Charm
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_ACCIO.get());
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_ALOHOMORA.get());
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_REPARO.get());
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_AGUAMENTI.get());
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_APARECIUM.get());
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_WINGARDIUM_LEVIOSA.get());
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_LUMOS_MAXIMA.get());
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_LUMOS_SOLEM.get());

                        // Spell Books - Combat
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_STUPEFY.get());
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_EXPELLIARMUS.get());
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_PETRIFICUS_TOTALUS.get());
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_INCENDIO.get());
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_OBLIVIATE.get());

                        // Spell Books - Defensive
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_PROTEGO.get());

                        // Spell Books - Healing
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_EPISKEY.get());

                        // Spell Books - Dark Curses (Rare)
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_REDUCTO.get());
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_SECTUMSEMPRA.get());

                        // Spell Books - Unforgivable (Epic)
                        output.accept(HarryPotterItemsInit.SPELL_BOOK_AVADA_KEDAVRA.get());

                        // Mana Potions
                        output.accept(HarryPotterItemsInit.MINOR_MANA_POTION.get());
                        output.accept(HarryPotterItemsInit.MANA_POTION.get());
                        output.accept(HarryPotterItemsInit.GREATER_MANA_POTION.get());
                    })
                    .build()
    );

    public static void init() {
    }
}
