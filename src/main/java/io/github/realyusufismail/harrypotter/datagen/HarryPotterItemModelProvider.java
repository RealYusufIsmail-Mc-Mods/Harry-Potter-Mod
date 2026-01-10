package io.github.realyusufismail.harrypotter.datagen;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class HarryPotterItemModelProvider extends ItemModelProvider {
    public HarryPotterItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, HarryPotterMod.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        handheldModItem(HarryPotterItemsInit.BASIC_WAND.get());
        handheldModItem(HarryPotterItemsInit.APPRENTICE_WAND.get());
        handheldModItem(HarryPotterItemsInit.MASTER_WAND.get());
        basicItem(HarryPotterItemsInit.SPELL_BOOK_ACCIO.get());
        basicItem(HarryPotterItemsInit.SPELL_BOOK_STUPEFY.get());
    }

    private void handheldModItem(Item item) {
        String name = item.builtInRegistryHolder().key().location().getPath();
        withExistingParent(name, "item/handheld")
                .texture("layer0", ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "item/" + name));
    }
}

